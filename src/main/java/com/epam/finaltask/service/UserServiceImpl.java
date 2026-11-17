package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.dto.UserProfileDto;
import com.epam.finaltask.dto.UserResponseDto;
import com.epam.finaltask.exception.EmailAlreadyExistsException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.specification.UserSpecification;
import com.epam.finaltask.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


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

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponseDto> findUsersBySearchAndRole(String search, UserRole role, Pageable pageable) {
        List<Sort.Order> orders = pageable.getSort().stream()
                .filter(order -> order.getProperty().equals("createdAt") || order.getProperty().equals("active"))
                .map(order -> order.getProperty().equals("active")
                        ? new Sort.Order(order.getDirection(), "isActive")
                        : order)
                .toList();
        Sort sort = orders.isEmpty() ? Sort.by(Sort.Direction.DESC, "createdAt") : Sort.by(orders);
        Pageable pageableSettings = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return userRepository.findAll(UserSpecification.withFilter(search, role), pageableSettings)
                .map(userMapper::toResponseDto);
    }

    @Override
    @Transactional
    public UserResponseDto changeUserStatus(UUID id, boolean active) {
        String currentUserEmail = SecurityUtil.getCurrentUserEmail();
        User userToChangeStatus = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("user not found"));
        if (userToChangeStatus.getEmail().equals(currentUserEmail)) {
            throw new RuntimeException("you cannot block yourself");
        }
        if (userToChangeStatus.getRole() == UserRole.ADMIN) {
            throw new RuntimeException("you cannot block admin");
        }
        userToChangeStatus.setActive(active);
        return userMapper.toResponseDto(userToChangeStatus);
    }


}
