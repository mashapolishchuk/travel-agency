package com.epam.finaltask.mapper;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.model.Role;
import com.epam.finaltask.model.User;

import java.math.BigDecimal;
import java.util.UUID;

public class UserMapperImpl implements UserMapper{
    @Override
    public User toUser(UserDTO userDTO) {
        User user = new User();
        if (userDTO == null) {
            return null;
        }

        if (userDTO.getId() != null && !userDTO.getId().isBlank()) {
            user.setId(UUID.fromString(userDTO.getId()));
        } else {
            user.setId(UUID.randomUUID());
        }

        user.setUsername(userDTO.getUsername());
        user.setPassword(userDTO.getPassword());
        user.setVouchers(userDTO.getVouchers());
        user.setPhoneNumber(userDTO.getPhoneNumber());
        user.setBalance(BigDecimal.valueOf(userDTO.getBalance()));
        user.setActive(userDTO.isActive());

        if (userDTO.getRole() != null) {
            user.setRole(Role.valueOf(userDTO.getRole())); // Or Role.valueOf(userDTO.getRole()) if Role is an Enum in entity
        }
        return user;
    }

    @Override
    public UserDTO toUserDTO(User user) {
        if (user == null) {
            return null;
        }
        UserDTO userDTO = new UserDTO();
        if (user.getId() != null) {
            userDTO.setId(user.getId().toString());
        }
        userDTO.setUsername(user.getUsername());
        userDTO.setPassword(null);
        if (user.getRole() != null) {
            userDTO.setRole(user.getRole().name());
        }
        userDTO.setVouchers(user.getVouchers());
        userDTO.setPhoneNumber(user.getPhoneNumber());
        if (user.getBalance() != null) {
            userDTO.setBalance(user.getBalance().doubleValue());
        }
        userDTO.setActive(user.isActive());

        return userDTO;
    }
}
