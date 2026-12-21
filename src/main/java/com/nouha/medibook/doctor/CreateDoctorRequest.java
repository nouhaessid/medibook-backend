package com.nouha.medibook.doctor;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record CreateDoctorRequest(
        @NotBlank @Size(max = 100)
        @Schema(example = "Karim")
        String firstname,

        @NotBlank @Size(max = 100)
        @Schema(example = "Mansour")
        String lastname,

        @NotBlank @Email
        @Schema(example = "karim@test.tn")
        String email,

        @NotBlank @Size(min = 8, max = 72)
        @Schema(example = "12345678")
        String password,

        @Pattern(regexp = "\\d{8}|")
        @Schema(description = "Optional. 8 digits, or empty", example = "20333333")
        String phoneNumber,

        @NotNull
        @Schema(example = "1")
        Integer specialtyId,

        @NotBlank @Size(max = 100)
        @Schema(example = "LIC-100")
        String licenseNumber,

        @Size(max = 2000)
        @Schema(example = "Cardiologist with 10 years of experience")
        String biography,

        @Min(0) @Max(60)
        @Schema(example = "10")
        Integer yearsOfExperience,

        @NotBlank @Size(max = 255)
        @Schema(example = "Monastir")
        String clinicAddress) {}