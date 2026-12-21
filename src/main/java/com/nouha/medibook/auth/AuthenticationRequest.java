package com.nouha.medibook.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record AuthenticationRequest(
        @NotBlank(message = "Email is mandatory")
        @Email(message = "Email is not well formatted")
        @Schema(example = "yasmine@test.tn")
        String email,

        @NotBlank(message = "Password is mandatory")
        @Schema(example = "12345678")
        String password
) {}