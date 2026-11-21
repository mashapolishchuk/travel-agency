package com.epam.finaltask.controller;


import com.epam.finaltask.dto.user.RegisterRequestDto;
import com.epam.finaltask.security.JwtService;
import com.epam.finaltask.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class AuthWebController {
    private final AuthService authService;
    private final JwtService jwtService;

    @Value("${application.security.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    @GetMapping("/login")
    public String showLoginPage(){
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email,
                        @RequestParam("password") String password,
                        HttpServletResponse response) {
        try {
            String token = authService.login(email, password);
            addAccessTokenCookie(response, token, Duration.ofMillis(jwtService.getExpirationMs()));
            return "redirect:/";
        } catch (DisabledException e) {
            return "redirect:/login?blocked";
        } catch (AuthenticationException e) {
            return "redirect:/login?error";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        addAccessTokenCookie(response, "", Duration.ZERO);
        return "redirect:/login?logout";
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
            authService.register(registerRequestDto);
        }catch (RuntimeException exception){
            bindingResult.rejectValue("email", "error.user", exception.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered=true";
    }

    private void addAccessTokenCookie(HttpServletResponse response, String value, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(JwtService.ACCESS_TOKEN_COOKIE, value)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
