package com.epam.finaltask.service.impl;

import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.exception.business.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.AuthProvider;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.security.JwtService;
import com.epam.finaltask.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;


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
        log.info("User logged in: userId={}, role={}", user.getId(), user.getRole());
        return jwtService.generateToken(user);
    }

    @Override
    @Transactional
    public User processOAuthPostLogin(String email, String givenName, String familyName) {
        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setFirstName(givenName != null && !givenName.isBlank() ? givenName : email.substring(0, email.indexOf("@")));
            newUser.setLastName(familyName);
            newUser.setPassword(null);
            newUser.setRole(UserRole.USER);
            newUser.setActive(true);
            newUser.setBalance(BigDecimal.ZERO);
            newUser.setProvider(AuthProvider.GOOGLE);
            newUser.setVouchers(new ArrayList<>());
            userRepository.save(newUser);
            return newUser;
        }
        if (!user.get().isActive()) {
            throw new DisabledException("The user is blocked!");
        }
        return user.get();
    }
}
