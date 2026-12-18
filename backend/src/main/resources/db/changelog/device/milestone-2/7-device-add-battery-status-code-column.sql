--liquibase formatted sql

--changeset fabian:7-device-add-battery-status-code-column
ALTER TABLE device_battery_status
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:7-device-fill-battery-status-code-column
UPDATE device_battery_status
SET code = CASE device_battery_status_id
               WHEN 1 THEN 'NOT_REPLACED'
               WHEN 2 THEN 'REPLACED_SERVICE_RECOMMENDED'
               WHEN 3 THEN 'REPLACED_DEFECTIVE'
               WHEN 4 THEN 'REPLACED_VOLUNTARILY'
    END;

--changeset fabian:7-device-add-battery-status-code-unique-constraint
ALTER TABLE device_battery_status MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_battery_status_code UNIQUE (code);