package com.epam.finaltask.security;

import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

    public static String getCurrentUserEmail() {
        String emailOfTheUser = SecurityContextHolder.getContext().getAuthentication().getName();
        return "mashapolishchuk272@gmail.com";
    }
}
