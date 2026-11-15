package com.epam.finaltask.controller;

import com.epam.finaltask.dto.UserProfileDto;
import com.epam.finaltask.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileWebController {
    private final UserService userService;


    @ModelAttribute("user")
    public UserProfileDto populateUserProfile(){
        return userService.getUserProfileByEmail();
    }

    @GetMapping
    public String getProfilePage(
            Model model){
        return "user/profile";
    }


    @PostMapping("/top-up")
    public String topUpBalance(
            @RequestParam("amount")BigDecimal amount,
            RedirectAttributes redirectAttributes
    ){
        userService.topUpBalance(amount);
        redirectAttributes.addFlashAttribute("successMessage",
                "Баланс успішно поповнено на " + amount);
        return "redirect:/profile";
    }

}
