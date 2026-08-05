package com.healthcare.patient.service;

import com.healthcare.patient.dto.PatientRequest;
import com.healthcare.patient.dto.PatientResponse;
import jakarta.validation.Valid;

public interface PatientService {

    PatientResponse createPatient(
            PatientRequest request
    );

    PatientResponse getPatientById(
            Long patientId
    );

    PatientResponse updatePatient(
            Long patientId,
            PatientRequest request
    );

    void deactivatePatient(
            Long patientId
    );
}
