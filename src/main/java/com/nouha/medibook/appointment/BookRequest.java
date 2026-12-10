package com.nouha.medibook.appointment;

import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotNull Integer slotId
) {}
