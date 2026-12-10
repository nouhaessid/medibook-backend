package com.nouha.medibook.doctor;

import jakarta.validation.constraints.*;

public record CreateDoctorRequest(
        @NotBlank @Size(max = 100) String firstname,
        @NotBlank @Size(max = 100) String lastname,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 72) String password,
        @Pattern(regexp = "\\d{8}|") String phoneNumber,
        @NotNull Integer specialtyId,
        @NotBlank @Size(max = 100) String licenseNumber,
        @Size(max = 2000) String biography,
        @Min(0) @Max(60) Integer yearsOfExperience,
        @NotBlank @Size(max = 255) String clinicAddress) {}