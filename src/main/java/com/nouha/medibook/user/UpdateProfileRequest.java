package com.nouha.medibook.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateProfileRequest(
        @NotBlank(message = "Firstname is mandatory")
        String firstname,

        @NotBlank(message = "Lastname is mandatory")
        String lastname,

        @Pattern(regexp = "\\d{8}|", message = "Phone number must have exactly 8 digits")
        String phoneNumber
) {}
