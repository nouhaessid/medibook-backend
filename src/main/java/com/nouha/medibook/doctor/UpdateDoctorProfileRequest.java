package com.nouha.medibook.doctor;


import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDoctorProfileRequest(
        @Size(max = 2000) String biography,
        @Min(0) @Max(60) Integer yearsOfExperience,
        @NotBlank @Size(max = 255) String clinicAddress) {}
