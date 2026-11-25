package com.epam.finaltask.service;

import com.epam.finaltask.dto.user.RegisterRequestDto;

public interface AuthService {

    void register(RegisterRequestDto registerRequestDto);

    String login(String email, String password);
}
