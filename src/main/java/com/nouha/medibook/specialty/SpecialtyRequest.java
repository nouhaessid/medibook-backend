package com.nouha.medibook.specialty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecialtyRequest(
        @NotBlank @Size(max = 255)
        @Schema(description = "Name of the specialty", example = "Neurology")String name
) {
}
