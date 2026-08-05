package com.healthcare.patient.service;
import com.healthcare.patient.dto.PatientRequest;
import com.healthcare.patient.dto.PatientResponse;
import com.healthcare.patient.entity.Patient;
import com.healthcare.patient.entity.PatientStatus;
import com.healthcare.patient.exception.ResourceNotFoundException;
import com.healthcare.patient.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    @Override
    @Transactional
    public PatientResponse createPatient(
            PatientRequest request) {

        if (request.email() != null
                && !request.email().isBlank()
                && patientRepository.existsByEmail(
                request.email().trim())) {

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

        return mapToResponse(savedPatient);
    }

    @Override
    @Transactional(readOnly = true)
    public PatientResponse getPatientById(
            Long patientId) {

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Patient not found with id: "
                                                + patientId
                                ));

        return mapToResponse(patient);
    }

    @Override
    @Transactional
    public PatientResponse updatePatient(
            Long patientId,
            PatientRequest request) {

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Patient not found with id: "
                                                + patientId
                                ));

        if (patient.getStatus()
                == PatientStatus.INACTIVE) {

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

        return mapToResponse(updatedPatient);
    }

    @Override
    @Transactional
    public void deactivatePatient(
            Long patientId) {

        Patient patient =
                patientRepository.findById(patientId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Patient not found with id: "
                                                + patientId
                                ));

        if (patient.getStatus()
                == PatientStatus.INACTIVE) {

            return;
        }

        patient.setStatus(
                PatientStatus.INACTIVE
        );

        patientRepository.save(patient);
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