package com.nouha.medibook.slot;

import java.time.LocalDateTime;

public record SlotResponse(
        Integer id,
        LocalDateTime startAt,
        LocalDateTime endAt
) {}