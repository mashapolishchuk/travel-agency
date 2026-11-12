package com.epam.finaltask.controller;


import com.epam.finaltask.dto.RegisterRequestDto;
import com.epam.finaltask.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthWebController {
    private final UserService userService;



    @GetMapping("/login")
    public String showLoginPage(){
        return "auth/login";
    }


    @GetMapping("/register")
    public String showRegisterPage(Model model){
        model.addAttribute("user", new RegisterRequestDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerNewUser(@Valid @ModelAttribute RegisterRequestDto registerRequestDto, BindingResult bindingResult,
                                  Model model){
        model.addAttribute("user", registerRequestDto);
        if (!registerRequestDto.getPassword().equals(registerRequestDto.getConfirmPassword())){
            bindingResult.rejectValue("confirmPassword", "error.user", "Паролі не збігаються");
        }
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try{
            userService.registerUser(registerRequestDto);
        }catch (RuntimeException exception){
            bindingResult.rejectValue("email", "error.user", exception.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered=true";
    }

}
