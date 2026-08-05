package com.healthcare.patient.controller;

import com.healthcare.patient.dto.PatientRequest;
import com.healthcare.patient.dto.PatientResponse;
import com.healthcare.patient.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    /**
     * Create a new patient.
     */
    @PostMapping
    public ResponseEntity<PatientResponse> createPatient(
            @Valid @RequestBody PatientRequest request) {

        PatientResponse response =
                patientService.createPatient(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Get patient by ID.
     */
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponse> getPatientById(
            @PathVariable Long patientId) {

        PatientResponse response =
                patientService.getPatientById(patientId);

        return ResponseEntity.ok(response);
    }

    /**
     * Update an existing patient.
     */
    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponse> updatePatient(
            @PathVariable Long patientId,
            @Valid @RequestBody PatientRequest request) {

        PatientResponse response =
                patientService.updatePatient(
                        patientId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate patient.
     */
    @PatchMapping("/{patientId}/deactivate")
    public ResponseEntity<Void> deactivatePatient(
            @PathVariable Long patientId) {

        patientService.deactivatePatient(patientId);

        return ResponseEntity.noContent().build();
    }
}