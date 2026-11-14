package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.exception.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;



    @Transactional
    public void registerUser(RegisterRequestDto registerRequestDto){
        if (userRepository.existsByEmail(registerRequestDto.getEmail())){
            throw new EmailAlreadyExistsException("Email already exists");
        }
        User user = userMapper.toEntity(registerRequestDto);
        user.setPassword(passwordEncoder.encode(registerRequestDto.getPassword()));
        user.setActive(true);
        user.setBalance(BigDecimal.ZERO);
        user.setRole(UserRole.USER);
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
    }


}
