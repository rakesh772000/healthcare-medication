package com.healthcare.patient.service;

import com.healthcare.patient.dto.PatientRequest;
import com.healthcare.patient.dto.PatientResponse;
import com.healthcare.patient.entity.Patient;
import com.healthcare.patient.entity.PatientStatus;
import com.healthcare.patient.exception.ResourceNotFoundException;
import com.healthcare.patient.repository.PatientRepository;
import com.healthcare.patient.service.PatientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    private Patient patient;
    private PatientRequest patientRequest;

    @BeforeEach
    void setUp() {

        patientRequest = new PatientRequest(
                "rakesh",
                "9898989898",
                "rakesh@gmail.com",
                "Asia/Kolkata"
        );

        patient = Patient.builder()
                .patientId(1L)
                .name("rakesh")
                .mobileNumber("9898989898")
                .email("rakesh@gmail.com")
                .timezone("Asia/Kolkata")
                .status(PatientStatus.ACTIVE)
                .build();
    }

    @Test
    void createPatient() {

        when(patientRepository.existsByEmail(
                "rakesh@gmail.com"
        )).thenReturn(false);

        when(patientRepository.save(
                any(Patient.class)
        )).thenReturn(patient);

        PatientResponse response =
                patientService.createPatient(
                        patientRequest
                );

        assertNotNull(response);

        assertEquals(
                1L,
                response.patientId()
        );

        assertEquals(
                "rakesh",
                response.name()
        );

        assertEquals(
                PatientStatus.ACTIVE,
                response.status()
        );

        verify(patientRepository)
                .existsByEmail("rakesh@gmail.com");

        verify(patientRepository)
                .save(any(Patient.class));
    }

    @Test
    void createPatient_shouldThrowExceptionWhenEmailAlreadyExists() {

        when(patientRepository.existsByEmail(
                "rakesh@gmail.com"
        )).thenReturn(true);

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> patientService.createPatient(
                                patientRequest
                        )
                );

        assertEquals(
                "Patient already exists with email: rakesh@gmail.com",
                exception.getMessage()
        );

        verify(patientRepository)
                .existsByEmail("rakesh@gmail.com");

        verify(patientRepository, never())
                .save(any(Patient.class));
    }

    @Test
    void getPatientById() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        PatientResponse response =
                patientService.getPatientById(1L);

        assertNotNull(response);

        assertEquals(
                1L,
                response.patientId()
        );

        assertEquals(
                "rakesh",
                response.name()
        );

        assertEquals(
                "9898989898",
                response.mobileNumber()
        );

        assertEquals(
                "rakesh@gmail.com",
                response.email()
        );

        assertEquals(
                PatientStatus.ACTIVE,
                response.status()
        );

        verify(patientRepository)
                .findById(1L);
    }

    @Test
    void getPatientById_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> patientService.getPatientById(1L)
        );

        verify(patientRepository)
                .findById(1L);
    }

    @Test
    void updatePatient() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        when(patientRepository.save(
                any(Patient.class)
        )).thenReturn(patient);

        PatientRequest updateRequest =
                new PatientRequest(
                        "rakesh updated",
                        "9999999999",
                        "rakesh.updated@gmail.com",
                        "Asia/Kolkata"
                );

        PatientResponse response =
                patientService.updatePatient(
                        1L,
                        updateRequest
                );

        assertNotNull(response);

        assertEquals(
                "rakesh updated",
                response.name()
        );

        assertEquals(
                "9999999999",
                response.mobileNumber()
        );

        assertEquals(
                "rakesh.updated@gmail.com",
                response.email()
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository)
                .save(patient);
    }

    @Test
    void updatePatient_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.empty());

        PatientRequest updateRequest =
                new PatientRequest(
                        "rakesh updated",
                        "9999999999",
                        "rakesh.updated@gmail.com",
                        "Asia/Kolkata"
                );

        assertThrows(
                ResourceNotFoundException.class,
                () -> patientService.updatePatient(
                        1L,
                        updateRequest
                )
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository, never())
                .save(any(Patient.class));
    }

    @Test
    void updatePatient_shouldThrowExceptionWhenPatientIsInactive() {

        patient.setStatus(
                PatientStatus.INACTIVE
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        PatientRequest updateRequest =
                new PatientRequest(
                        "rakesh updated",
                        "9999999999",
                        "rakesh.updated@gmail.com",
                        "Asia/Kolkata"
                );

        assertThrows(
                IllegalStateException.class,
                () -> patientService.updatePatient(
                        1L,
                        updateRequest
                )
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository, never())
                .save(any(Patient.class));
    }

    @Test
    void deactivatePatient() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        patientService.deactivatePatient(1L);

        assertEquals(
                PatientStatus.INACTIVE,
                patient.getStatus()
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository)
                .save(patient);
    }

    @Test
    void deactivatePatient_shouldDoNothingWhenAlreadyInactive() {

        patient.setStatus(
                PatientStatus.INACTIVE
        );

        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        patientService.deactivatePatient(1L);

        assertEquals(
                PatientStatus.INACTIVE,
                patient.getStatus()
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository, never())
                .save(any(Patient.class));
    }

    @Test
    void deactivatePatient_shouldThrowExceptionWhenPatientNotFound() {

        when(patientRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> patientService.deactivatePatient(1L)
        );

        verify(patientRepository)
                .findById(1L);

        verify(patientRepository, never())
                .save(any(Patient.class));
    }
}
