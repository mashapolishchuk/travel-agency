package com.epam.finaltask.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.ToString;

@Data
public class LoginRequestDto {

    @NotBlank(message = "{validation.user.email.required}")
    @Email(message = "{validation.user.email.invalid}")
    private String email;

    @ToString.Exclude
    @NotBlank(message = "{validation.user.password.required}")
    private String password;
}
