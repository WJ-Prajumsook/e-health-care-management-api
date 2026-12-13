-- Laboratory service owns the `laboratory` schema.
-- Schema is created by Flyway; this file is the only place where its DDL
-- exists. Hibernate runs with generation=none.

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE labtypeentity (
    id              BIGINT NOT NULL,
    name            VARCHAR(255),
    description     VARCHAR(255),
    CONSTRAINT labtypeentity_pkey PRIMARY KEY (id)
);

CREATE TABLE laboratoryentity (
    id              BIGINT NOT NULL,
    testtypeid      BIGINT,
    doctorid        BIGINT,
    patientid       BIGINT,
    status          VARCHAR(255),
    notes           VARCHAR(255),
    createddate     VARCHAR(255),
    updateddate     VARCHAR(255),
    CONSTRAINT laboratoryentity_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_laboratory_doctor ON laboratoryentity (doctorid);
CREATE INDEX idx_laboratory_patient ON laboratoryentity (patientid);
CREATE INDEX idx_laboratory_testtype ON laboratoryentity (testtypeid);
