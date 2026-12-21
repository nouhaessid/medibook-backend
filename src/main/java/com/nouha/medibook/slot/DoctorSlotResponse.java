package com.nouha.medibook.slot;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record DoctorSlotResponse(
        @Schema(example = "1")
        Integer id,
        @Schema(example = "2027-01-12T09:00:00")
        LocalDateTime startAt,
        @Schema(example = "2027-01-12T09:30:00")
        LocalDateTime endAt,
        @Schema(description = "Null when the slot is free", example = "5")
        Integer appointmentId) {}