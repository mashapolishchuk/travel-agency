package com.epam.finaltask.service;

import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.model.User;


public interface UserService {

    void registerUser(RegisterRequestDto registerRequestDto);
    User getUserByEmail(String email);
//    Page<UserResponseDto> getAllUsers(User, Pageable pageable);
}
