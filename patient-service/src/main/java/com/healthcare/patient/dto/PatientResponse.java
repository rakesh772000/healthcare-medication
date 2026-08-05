package com.healthcare.patient.dto;

import com.healthcare.patient.entity.PatientStatus;

public record PatientResponse(
        Long patientId,

        String name,

        String mobileNumber,

        String email,

        String timezone,

        PatientStatus status
) {
}
