package com.nouha.medibook.slot;

import java.time.LocalDateTime;

public record DoctorSlotResponse(Integer id, LocalDateTime startAt,
                                 LocalDateTime endAt, Integer appointmentId) {}