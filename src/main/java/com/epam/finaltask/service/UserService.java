package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface UserService {
    UserDTO register(UserDTO userDTO);

    UserDTO updateUser(String username, UserDTO userDTO);

    UserDTO getUserByUsername(String username);
    UserDTO changeAccountStatus(UserDTO userDTO);
    UserDTO getUserById(UUID id);
}
