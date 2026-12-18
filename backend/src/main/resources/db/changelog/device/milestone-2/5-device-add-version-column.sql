--liquibase formatted sql

--changeset fabian:5-device-add-version-column
ALTER TABLE device
    ADD COLUMN version int NOT NULL DEFAULT 0 AFTER invoice_number;

--changeset fabian:5-device-note-add-version-column
ALTER TABLE device_note
    ADD COLUMN version int NOT NULL DEFAULT 0 AFTER date;