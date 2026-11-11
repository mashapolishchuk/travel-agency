package com.epam.finaltask.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthWebController {



    @GetMapping("/login")
    public String showLoginPage(){
        return "auth/login";
    }


    @GetMapping("/register")
    public String showRegisterPage(){
        return "auth/register";
    }

}
