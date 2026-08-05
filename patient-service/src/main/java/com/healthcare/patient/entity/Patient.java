package com.healthcare.patient.entity;

import io.micrometer.core.annotation.Counted;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "patients")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long patientId;

    @Column(nullable = false,length = 100)
    private String name;

    @Column(length = 150)
    private String email;

    @Column(length = 20)
    private String mobileNumber;

    @Column(nullable = false, length = 50)
    private  String timezone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private PatientStatus status;

    @Column(nullable = false,updatable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        OffsetDateTime now =
                OffsetDateTime.now(ZoneOffset.UTC);

        createdAt = now;
        updatedAt = now;

        if (status == null) {
            status = PatientStatus.ACTIVE;
        }
    }

    @PreUpdate
    public void preUpdate() {

        updatedAt =
                OffsetDateTime.now(ZoneOffset.UTC);
    }
}
