package com.healthcare.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PatientRequest (
        @NotBlank(message = "Patient name is required")
        @Size(
                max = 100,
                message = "Patient name cannot exceed 100 characters"
        )
        String name,

        @Size(
                max = 20,
                message = "Mobile number cannot exceed 20 characters"
        )
        String mobileNumber,

        @Email(message = "Invalid email format")
        @Size(
                max = 150,
                message = "Email cannot exceed 150 characters"
        )
        String email,

        @NotBlank(message = "Timezone is required")
        @Size(
                max = 50,
                message = "Timezone cannot exceed 50 characters"
        )
        String timezone
){}
