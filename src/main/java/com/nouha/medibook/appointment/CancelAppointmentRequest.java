package com.nouha.medibook.appointment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelAppointmentRequest(
        @NotBlank @Size(max = 255) String reason
) {}
