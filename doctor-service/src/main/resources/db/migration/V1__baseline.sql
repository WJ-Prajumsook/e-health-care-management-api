-- Doctor service owns the `doctor` schema.
-- Schema is created by Flyway; this file is the only place where its DDL
-- exists. Hibernate runs with generation=none.

CREATE SEQUENCE hibernate_sequence START WITH 1 INCREMENT BY 1;

CREATE TABLE doctorentity (
    id              BIGINT NOT NULL,
    firstname       VARCHAR(255),
    lastname        VARCHAR(255),
    email           VARCHAR(255),
    phonenumber     VARCHAR(255),
    createddate     VARCHAR(255),
    updateddate     VARCHAR(255),
    CONSTRAINT doctorentity_pkey PRIMARY KEY (id)
);

CREATE TABLE specialization (
    id              BIGINT NOT NULL,
    doctorid        BIGINT,
    name            VARCHAR(255),
    description     VARCHAR(255),
    CONSTRAINT specialization_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_doctorentity_email ON doctorentity (email);
CREATE INDEX idx_specialization_doctor ON specialization (doctorid);
