package com.nouha.medibook.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateProfileRequest(
        @NotBlank(message = "Firstname is mandatory")
        @Schema(example = "Yasmine")
        String firstname,

        @NotBlank(message = "Lastname is mandatory")
        @Schema(example = "Gharbi")
        String lastname,

        @Pattern(regexp = "\\d{8}|", message = "Phone number must have exactly 8 digits")
        @Schema(description = "Optional. 8 digits, or empty", example = "20111111")
        String phoneNumber
) {}