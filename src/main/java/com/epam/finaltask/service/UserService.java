package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.dto.UserProfileDto;
import com.epam.finaltask.model.User;

import java.math.BigDecimal;


public interface UserService {

    void registerUser(RegisterRequestDto registerRequestDto);
    User getUserByEmail();
    UserProfileDto getUserProfileByEmail();

    BigDecimal topUpBalance(BigDecimal amount);
    Boolean isBlocked(String email);


//    Page<UserResponseDto> getAllUsers(User, Pageable pageable);
}
