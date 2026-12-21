package com.nouha.medibook.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank
        @Schema(example = "12345678")
        String currentPassword,

        @NotBlank
        @Size(min = 8)
        @Schema(example = "87654321")
        String newPassword
) {
}
