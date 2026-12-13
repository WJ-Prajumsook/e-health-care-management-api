-- Medication service owns the `medication` schema.
-- Schema is created by Flyway; this file is the only place where its DDL
-- exists. Hibernate runs with generation=none.

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE medicationentity (
    id              BIGINT NOT NULL,
    doctorid        BIGINT,
    patientid       BIGINT,
    medication      VARCHAR(255),
    status          VARCHAR(255),
    intent          VARCHAR(255),
    priority        VARCHAR(255),
    value           VARCHAR(255),
    unit            VARCHAR(255),
    notes           VARCHAR(255),
    createddate     VARCHAR(255),
    updateddate     VARCHAR(255),
    CONSTRAINT medicationentity_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_medication_doctor ON medicationentity (doctorid);
CREATE INDEX idx_medication_patient ON medicationentity (patientid);
