-- Appointment service owns the `appointment` schema.
-- Schema is created by Flyway; this file is the only place where its DDL
-- exists. Hibernate runs with generation=none.

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE appointmententity (
    id              BIGINT NOT NULL,
    doctorid        BIGINT,
    patientid       BIGINT,
    type            VARCHAR(255),
    startdate       VARCHAR(255),
    enddate         VARCHAR(255),
    createddate     VARCHAR(255),
    updateddate     VARCHAR(255),
    CONSTRAINT appointmententity_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_appointment_doctor ON appointmententity (doctorid);
CREATE INDEX idx_appointment_patient ON appointmententity (patientid);
CREATE INDEX idx_appointment_startdate ON appointmententity (startdate);
