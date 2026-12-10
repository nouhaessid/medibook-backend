package com.nouha.medibook.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthenticationRequest(
        @NotBlank(message = "Email is mandatory")
        @Email(message = "Email is not well formatted")
        String email,

        @NotBlank(message = "Password is mandatory")
        String password
) {
}
