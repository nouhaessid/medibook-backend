package com.nouha.medibook.appointment;

import java.time.LocalDateTime;

public record AppointmentResponse(
        Integer id,
        AppointmentStatus status,
        LocalDateTime startAt,
        LocalDateTime endAt,
        String doctorFirstname,
        String doctorLastname,
        String specialty,
        String clinicAddress,
        String patientFirstname,
        String patientLastname,
        String cancellationReason
) {}
