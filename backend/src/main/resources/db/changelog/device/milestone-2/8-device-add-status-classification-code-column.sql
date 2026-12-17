--liquibase formatted sql

--changeset fabian:8-device-add-status-classification-code-column
ALTER TABLE device_status_classification
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:8-device-fill-status-classification-code-column
UPDATE device_status_classification
SET code = CASE device_status_classification_id
               WHEN 1 THEN 'COMMON'
               WHEN 2 THEN 'RARE'
               WHEN 3 THEN 'SYSTEM_ONLY'
    END;

--changeset fabian:8-device-add-status-classification-code-column-unique-constraint
ALTER TABLE device_status_classification MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_status_classification_code UNIQUE (code);