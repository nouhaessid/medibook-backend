package com.nouha.medibook.doctor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDoctorProfileRequest(
        @Size(max = 2000)
        @Schema(example = "Cardiologist with 10 years of experience")
        String biography,

        @Min(0) @Max(60)
        @Schema(example = "10")
        Integer yearsOfExperience,

        @NotBlank @Size(max = 255)
        @Schema(example = "Monastir")
        String clinicAddress) {}