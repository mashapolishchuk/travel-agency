package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.dto.UserProfileDto;
import com.epam.finaltask.dto.UserResponseDto;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.UUID;


public interface UserService {

    void registerUser(RegisterRequestDto registerRequestDto);
    User getUserByEmail();
    UserProfileDto getUserProfileByEmail();

    BigDecimal topUpBalance(BigDecimal amount);
    Boolean isBlocked(String email);


    Page<UserResponseDto> findUsersBySearchAndRole(String keyword, UserRole role, Pageable pageable);


    UserResponseDto changeUserStatus(UUID id, boolean active);

//    Page<UserResponseDto> getAllUsers(User, Pageable pageable);
}
