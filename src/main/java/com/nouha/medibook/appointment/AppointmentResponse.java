package com.nouha.medibook.appointment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record AppointmentResponse(
        @Schema(example = "1")
        Integer id,
        AppointmentStatus status,
        @Schema(example = "2027-01-12T09:00:00")
        LocalDateTime startAt,
        @Schema(example = "2027-01-12T09:30:00")
        LocalDateTime endAt,
        @Schema(example = "Ahmed")
        String doctorFirstname,
        @Schema(example = "Ben Ali")
        String doctorLastname,
        @Schema(example = "Cardiology")
        String specialty,
        @Schema(example = "Monastir")
        String clinicAddress,
        @Schema(example = "Yasmine")
        String patientFirstname,
        @Schema(example = "Gharbi")
        String patientLastname,
        @Schema(description = "Only when the appointment is cancelled", example = "I am sick")
        String cancellationReason
) {}