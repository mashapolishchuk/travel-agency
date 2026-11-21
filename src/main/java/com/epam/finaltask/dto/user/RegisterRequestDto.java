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


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDto {

    @NotBlank(message = "First name is required")
    @Size(min = 3, max = 100, message = "First name must be between 3 and 100 characters ")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 3, max = 100, message = "Last name must be between 3 and 100 characters ")
    private String lastName;


    @NotBlank(message = "Email must not be blank")
    @Email
    private String email;

    @NotBlank
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,64}$",
            message = "Пароль має містити від 8 символів, велику та малу літери, цифру і спецсимвол"
    )
    private String password;

    @NotBlank(message = "Phone number is demanded")
    @Size(min = 3, max = 35)
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Номер має бути у міжнародному форматі, наприклад +380671234567")
    private String phoneNumber;

    @NotBlank(message = "Повторіть пароль")
    private String confirmPassword;

    @AssertTrue(message = "The confirm password does not match")
    public boolean isPasswordsMatch() {
        return password.equals(confirmPassword);
    }

}
