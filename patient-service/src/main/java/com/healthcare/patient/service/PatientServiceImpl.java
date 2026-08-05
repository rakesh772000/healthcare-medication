package com.healthcare.patient.service;

import com.healthcare.patient.dto.PatientRequest;
import com.healthcare.patient.dto.PatientResponse;
import com.healthcare.patient.entity.Patient;
import com.healthcare.patient.entity.PatientStatus;
import com.healthcare.patient.exception.ResourceNotFoundException;
import com.healthcare.patient.repository.PatientRepository;
import com.healthcare.patient.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public PatientResponse createPatient(PatientRequest request) {

        log.info("Creating new patient");

        if (request.email() != null
                && !request.email().isBlank()
                && patientRepository.existsByEmail(
                request.email().trim())) {

            log.warn("Patient creation failed - patient already exists");

            throw new IllegalStateException(
                    "Patient already exists with email: "
                            + request.email()
            );
        }

        Patient patient = Patient.builder()
                .name(request.name().trim())
                .mobileNumber(
                        normalize(request.mobileNumber())
                )
                .email(
                        normalize(request.email())
                )
                .timezone(request.timezone().trim())
                .status(PatientStatus.ACTIVE)
                .build();

        Patient savedPatient =
                patientRepository.save(patient);

        log.info(
                "Patient created successfully, patientId={}",
                savedPatient.getPatientId()
        );

        return mapToResponse(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(Long patientId) {

        log.info(
                "Fetching patient, patientId={}",
                patientId
        );

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() -> {

                            log.warn(
                                    "Patient not found, patientId={}",
                                    patientId
                            );

                            return new ResourceNotFoundException(
                                    "Patient not found with id: "
                                            + patientId
                            );
                        });

        log.info(
                "Patient fetched successfully, patientId={}",
                patientId
        );

        return mapToResponse(patient);
    }

    @Override
    @Transactional
    public PatientResponse updatePatient(
            Long patientId,
            PatientRequest request) {

        log.info(
                "Updating patient, patientId={}",
                patientId
        );

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() -> {

                            log.warn(
                                    "Patient update failed - patient not found, patientId={}",
                                    patientId
                            );

                            return new ResourceNotFoundException(
                                    "Patient not found with id: "
                                            + patientId
                            );
                        });

        if (patient.getStatus()
                == PatientStatus.INACTIVE) {

            log.warn(
                    "Patient update rejected - patient is inactive, patientId={}",
                    patientId
            );

            throw new IllegalStateException(
                    "Inactive patient cannot be updated"
            );
        }

        patient.setName(
                request.name().trim()
        );

        patient.setMobileNumber(
                normalize(request.mobileNumber())
        );

        patient.setEmail(
                normalize(request.email())
        );

        patient.setTimezone(
                request.timezone().trim()
        );

        Patient updatedPatient =
                patientRepository.save(patient);

        log.info(
                "Patient updated successfully, patientId={}",
                patientId
        );

        return mapToResponse(updatedPatient);
    }

    @Override
    @Transactional
    public void deactivatePatient(Long patientId) {

        log.info(
                "Deactivating patient, patientId={}",
                patientId
        );

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() -> {

                            log.warn(
                                    "Patient deactivation failed - patient not found, patientId={}",
                                    patientId
                            );

                            return new ResourceNotFoundException(
                                    "Patient not found with id: "
                                            + patientId
                            );
                        });

        if (patient.getStatus()
                == PatientStatus.INACTIVE) {

            log.info(
                    "Patient already inactive, patientId={}",
                    patientId
            );

            return;
        }

        patient.setStatus(
                PatientStatus.INACTIVE
        );

        patientRepository.save(patient);

        log.info(
                "Patient deactivated successfully, patientId={}",
                patientId
        );
    }

    private PatientResponse mapToResponse(
            Patient patient) {

        return new PatientResponse(
                patient.getPatientId(),
                patient.getName(),
                patient.getMobileNumber(),
                patient.getEmail(),
                patient.getTimezone(),
                patient.getStatus()
        );
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}