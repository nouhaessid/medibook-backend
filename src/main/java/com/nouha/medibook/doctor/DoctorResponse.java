package com.nouha.medibook.doctor;

import io.swagger.v3.oas.annotations.media.Schema;

public record DoctorResponse(
        @Schema(description = "Doctor profile id", example = "1")
        Integer id,
        @Schema(example = "Ahmed")
        String firstname,
        @Schema(example = "Ben Ali")
        String lastname,
        @Schema(example = "Cardiology")
        String specialty,
        @Schema(example = "Cardiologist with 10 years of experience")
        String biography,
        @Schema(example = "10")
        Integer yearsOfExperience,
        @Schema(example = "Monastir")
        String clinicAddress
) {}