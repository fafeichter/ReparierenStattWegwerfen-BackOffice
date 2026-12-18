--liquibase formatted sql

--changeset fabian:4-business-partner-add-version-column
ALTER TABLE business_partner
    ADD COLUMN version int NOT NULL DEFAULT 0 AFTER business_partner_type;