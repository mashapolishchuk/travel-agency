package com.epam.finaltask.service;

import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.exception.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public void register(RegisterRequestDto registerRequestDto) {
        if (userRepository.existsByEmail(registerRequestDto.getEmail())) {
            throw new EmailAlreadyExistsException("error.business.email.exists");
        }
        User user = userMapper.toEntity(registerRequestDto);
        user.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        user.setActive(true);
        user.setBalance(BigDecimal.ZERO);
        user.setRole(UserRole.USER);
        User savedUser = userRepository.save(user);
        log.info("User registered: userId={}, role={}", savedUser.getId(), savedUser.getRole());
    }

    @Override
    public String login(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        if (!(authentication.getPrincipal() instanceof User user)) {
            throw new IllegalStateException("Unexpected principal type");
        }
        return jwtService.generateToken(user);
    }
}
