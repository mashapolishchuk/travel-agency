package com.epam.finaltask.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserWebController {




    @GetMapping("/profile")
    public String showProfile(){
        return "user/profile";
    }


    @GetMapping("/my-vouchers")
    public String showMyVouchersPage(){
        return "vouchers/my-vouchers";
    }

}
