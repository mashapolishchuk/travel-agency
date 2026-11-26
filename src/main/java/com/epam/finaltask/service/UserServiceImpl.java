package com.epam.finaltask.service;

import com.epam.finaltask.dto.user.UserProfileDto;
import com.epam.finaltask.dto.user.UserResponseDto;
import com.epam.finaltask.exception.InvalidAmountException;
import com.epam.finaltask.exception.UserNotFoundException;
import com.epam.finaltask.exception.UserStatusChangeNotAllowedException;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.AuthProvider;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.specification.UserSpecification;
import com.epam.finaltask.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;



    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail() {
        String email = SecurityUtil.getCurrentUserEmail();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("error.business.user.notFound"));
    }


    @Override
    @Transactional(readOnly = true)
    public UserProfileDto getUserProfileByEmail() {
        String email = SecurityUtil.getCurrentUserEmail();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("error.business.user.notFound"));
        return userMapper.toProfileDto(user);
    }

    @Override
    @Transactional
    public BigDecimal topUpBalance(BigDecimal amount) {
        User user = userRepository.findByEmail(SecurityUtil.getCurrentUserEmail())
                .orElseThrow(() -> new UserNotFoundException("error.business.user.notFound"));
        if (amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidAmountException("error.business.user.invalidAmount");
        }

        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);
        log.info("Balance topped up: userId={}, amount={}, newBalance={}", user.getId(), amount, newBalance);
        return newBalance;
    }

    @Override
    public Boolean isBlocked(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("error.business.user.notFound"));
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
    @PreAuthorize("hasRole('ADMIN') and @userRepository.findById(#id).orElse(null)?.getRole()?.name() != 'ADMIN'")
    @Transactional
    public UserResponseDto changeUserStatus(UUID id, boolean active) {
        String currentUserEmail = SecurityUtil.getCurrentUserEmail();
        User userToChangeStatus = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("error.business.user.notFound"));
        if (userToChangeStatus.getEmail().equals(currentUserEmail)) {
            throw new UserStatusChangeNotAllowedException("error.business.user.cannotBlockSelf");
        }
        if (userToChangeStatus.getRole() == UserRole.ADMIN) {
            throw new UserStatusChangeNotAllowedException("error.business.user.cannotBlockAdmin");
        }
        userToChangeStatus.setActive(active);
        log.info("User status changed: userId={}, active={}", id, active);
        return userMapper.toResponseDto(userToChangeStatus);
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
