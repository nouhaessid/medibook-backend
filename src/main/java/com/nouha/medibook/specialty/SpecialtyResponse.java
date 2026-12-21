package com.nouha.medibook.specialty;

import io.swagger.v3.oas.annotations.media.Schema;

public record SpecialtyResponse(
        @Schema(description = "Use it as specialtyId when searching doctors", example = "1")
        Integer id,
        @Schema(example = "Cardiology")
        String name
) {}