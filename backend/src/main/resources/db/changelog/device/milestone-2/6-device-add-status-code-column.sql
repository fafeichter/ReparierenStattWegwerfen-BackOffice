--liquibase formatted sql

--changeset fabian:6-device-add-status-code-column
ALTER TABLE device_status
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:6-device-fill-status-code-column
UPDATE device_status
SET code = CASE device_status_id
               WHEN 1 THEN 'CREATED'
               WHEN 2 THEN 'ARRIVED'
               WHEN 3 THEN 'IN_REPAIR'
               WHEN 4 THEN 'REPAIRED'
               WHEN 5 THEN 'OFFERED_FOR_SALE'
               WHEN 6 THEN 'SOLD'
               WHEN 7 THEN 'AVAILABLE_FOR_DISASSEMBLY'
               WHEN 8 THEN 'ARCHIVED'
               WHEN 9 THEN 'RETURNED'
               WHEN 10 THEN 'SELLER_CHANGED_MIND'
               WHEN 11 THEN 'NEVER_RECEIVED_MONEY_NOT_REFUNDED'
               WHEN 12 THEN 'NEVER_RECEIVED_MONEY_REFUNDED'
    END;

--changeset fabian:6-device-add-status-code-unique-constraint
ALTER TABLE device_status MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_status_code UNIQUE (code);