-- Patient service owns the `patient` schema.
-- Schema is created by Flyway (quarkus.flyway.create-schemas=true); this file
-- is the only place where its DDL exists. Hibernate runs with
-- quarkus.hibernate-orm.database.generation=none.

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE patiententity (
    id              BIGINT NOT NULL,
    firstname       VARCHAR(255),
    lastname        VARCHAR(255),
    dateofbirth     VARCHAR(255),
    email           VARCHAR(255),
    phonenumber     VARCHAR(255),
    address         VARCHAR(255),
    city            VARCHAR(255),
    gender          VARCHAR(255),
    patienttype     VARCHAR(255),
    createddate     VARCHAR(255),
    updatedate      VARCHAR(255),
    CONSTRAINT patiententity_pkey PRIMARY KEY (id)
);

CREATE TABLE medicalhistory (
    id              BIGINT NOT NULL,
    patientid       BIGINT,
    bloodtype       VARCHAR(255),
    bloodsugar      VARCHAR(255),
    bloodpressure   VARCHAR(255),
    weight          VARCHAR(255),
    notes           VARCHAR(255),
    createddate     VARCHAR(255),
    updatedate      VARCHAR(255),
    CONSTRAINT medicalhistory_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_patiententity_email ON patiententity (email);
CREATE INDEX idx_medicalhistory_patient ON medicalhistory (patientid);
