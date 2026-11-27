package com.epam.finaltask.dto.user;


import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Objects;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "{validation.user.firstName.required}")
    @Size(min = 3, max = 100, message = "{validation.user.firstName.size}")
    private String firstName;

    @NotBlank(message = "{validation.user.lastName.required}")
    @Size(min = 3, max = 100, message = "{validation.user.lastName.size}")
    private String lastName;


    @NotBlank(message = "{validation.user.email.required}")
    @Email(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            message = "{validation.user.email.invalid}")
    private String email;


    @ToString.Exclude
    @NotBlank(message = "{validation.user.password.required}")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,64}$",
            message = "{validation.user.password.pattern}"
    )
    private String password;

    @NotBlank(message = "{validation.user.phone.required}")
    @Size(min = 3, max = 35, message = "{validation.user.phone.size}")
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "{validation.user.phone.pattern}")
    private String phoneNumber;

    @ToString.Exclude
    @NotBlank(message = "{validation.user.confirmPassword.required}")
    private String confirmPassword;

    @AssertTrue(message = "{validation.user.passwords.mismatch}")
    public boolean isPasswordsMatch() {
        return Objects.equals(password, confirmPassword);
    }

}
