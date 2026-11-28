package com.epam.finaltask.service;

import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.model.User;

public interface AuthService {

    void register(RegisterRequestDto registerRequestDto);

    String login(String email, String password);

    User processOAuthPostLogin(String email, String givenName, String familyName);
}
