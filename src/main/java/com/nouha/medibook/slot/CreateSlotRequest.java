package com.nouha.medibook.slot;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateSlotRequest(
        @NotNull
        @Schema(description = "The slot lasts 30 minutes", example = "2027-01-12T09:00:00")
        LocalDateTime startAt
) {}