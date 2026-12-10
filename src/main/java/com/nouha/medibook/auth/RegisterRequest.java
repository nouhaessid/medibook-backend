package com.nouha.medibook.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Firstname is mandatory")
        String firstname,

        @NotBlank(message = "Lastname is mandatory")
        String lastname,

        @NotBlank(message = "Email is mandatory")
        @Email(message = "Email is not well formatted")
        String email,

        @NotBlank(message = "Password is mandatory")
        @Size(min = 8, message = "Password should be 8 characters long minimum")
        String password,

        @Pattern(regexp = "\\d{8}|", message = "Phone number must have exactly 8 digits")
        String phoneNumber
) {
}
