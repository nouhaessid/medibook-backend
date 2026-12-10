package com.nouha.medibook.slot;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateSlotRequest(
        @NotNull LocalDateTime startAt
) {}
