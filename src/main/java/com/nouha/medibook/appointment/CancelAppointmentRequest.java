package com.nouha.medibook.appointment;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelAppointmentRequest(
        @NotBlank(message = "Reason is required") @Size(max = 255)
        @Schema(example = "I am sick")
        String reason
) {}