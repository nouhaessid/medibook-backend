package com.nouha.medibook.user;

public record UserResponse(
        Integer id,
        String firstname,
        String lastname,
        String email,
        String phoneNumber,
        UserRole role
) {}