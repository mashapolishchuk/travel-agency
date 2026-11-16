package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.dto.UserProfileDto;
import com.epam.finaltask.exception.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.security.SecurityUtil;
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
    public User getUserByEmail() {
        String email = SecurityUtil.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
        return user;
    }


    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getUserProfileByEmail() {
        String email = SecurityUtil.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found: " + email));
        return userMapper.toProfileDto(user);
    }

    @Override
    @Transactional
    public BigDecimal topUpBalance(BigDecimal amount) {
        User user = userRepository.findByEmail(SecurityUtil.getCurrentUserEmail())
                .orElseThrow(() -> new RuntimeException("didnt find user in db"));
        if (amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new RuntimeException("not enough money to top up, must be > 0");
        }

        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);
        return newBalance;
    }

    @Override
    public Boolean isBlocked(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("dont have such user in db"));
        return !user.isActive();
    }


}
