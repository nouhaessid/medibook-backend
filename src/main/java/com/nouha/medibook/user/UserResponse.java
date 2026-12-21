package com.nouha.medibook.user;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponse(
        @Schema(example = "1")
        Integer id,
        @Schema(example = "Yasmine")
        String firstname,
        @Schema(example = "Gharbi")
        String lastname,
        @Schema(example = "yasmine@test.tn")
        String email,
        @Schema(description = "Null when no phone was given", example = "20111111")
        String phoneNumber,
        UserRole role
) {}