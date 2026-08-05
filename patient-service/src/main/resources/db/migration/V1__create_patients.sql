CREATE TABLE patients (

    patient_id BIGINT NOT NULL AUTO_INCREMENT,

    name VARCHAR(100) NOT NULL,

    mobile_number VARCHAR(20),

    email VARCHAR(150),

    timezone VARCHAR(50) NOT NULL,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP NOT NULL,

    PRIMARY KEY (patient_id),

    CONSTRAINT uk_patient_email
        UNIQUE (email)
);

CREATE INDEX idx_patients_status
    ON patients(status);

CREATE INDEX idx_patients_mobile
    ON patients(mobile_number);