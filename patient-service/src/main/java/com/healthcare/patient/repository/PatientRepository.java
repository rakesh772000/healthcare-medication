package com.healthcare.patient.repository;

import com.healthcare.patient.entity.Patient;
import com.healthcare.patient.entity.PatientStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository
        extends JpaRepository<Patient, Long> {

    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByMobileNumber(String mobileNumber);

    Optional<Patient> findByPatientIdAndStatus(
            Long patientId,
            PatientStatus status
    );
}