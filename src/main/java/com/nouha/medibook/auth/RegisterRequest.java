package com.nouha.medibook.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Firstname is mandatory")
        @Schema(example = "Yasmine")
        String firstname,

        @NotBlank(message = "Lastname is mandatory")
        @Schema(example = "Gharbi")
        String lastname,

        @NotBlank(message = "Email is mandatory")
        @Email(message = "Email is not well formatted")
        @Schema(example = "yasmine@test.tn")
        String email,

        @NotBlank(message = "Password is mandatory")
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
        @Schema(example = "12345678")
        String password,

        @Pattern(regexp = "\\d{8}|", message = "Phone number must have exactly 8 digits")
        @Schema(description = "Optional. 8 digits, or empty", example = "20111111")
        String phoneNumber
) {}