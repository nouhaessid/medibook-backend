package com.nouha.medibook.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthenticationResponse(
        @Schema(description = "Send it as: Authorization: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiJ9...")
        String jwtToken
) {}