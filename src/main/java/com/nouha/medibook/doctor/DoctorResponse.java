package com.nouha.medibook.doctor;

public record DoctorResponse(
        Integer id,
        String firstname,
        String lastname,
        String specialty,
        String biography,
        Integer yearsOfExperience,
        String clinicAddress
) {
}
