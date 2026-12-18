--liquibase formatted sql

--changeset fabian:9-device-add-activity-type-code-column
ALTER TABLE device_activity_type
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:9-device-fill-activity-type-code-column
UPDATE device_activity_type
SET code = CASE device_activity_type_id
               WHEN 1 THEN 'DEVICE_CREATED'
               WHEN 2 THEN 'STATUS_CHANGED'
               WHEN 3 THEN 'BATTERY_STATUS_CHANGED'
               WHEN 4 THEN 'GRADE_CHANGED'
               WHEN 5 THEN 'TAG_ADDED'
               WHEN 6 THEN 'TAG_REMOVED'
               WHEN 7 THEN 'APPLE_SILICON_CHANGED'
               WHEN 8 THEN 'UNIFIED_MEMORY_CHANGED'
               WHEN 9 THEN 'STORAGE_CHANGED'
               WHEN 10 THEN 'COLOR_CHANGED'
               WHEN 11 THEN 'SERIAL_NUMBER_CHANGED'
               WHEN 12 THEN 'REPORTED_DEFECT_CHANGED'
               WHEN 13 THEN 'CORRECTED_DEFECT_CHANGED'
               WHEN 14 THEN 'BUYING_DATE_CHANGED'
               WHEN 15 THEN 'SELLING_DATE_CHANGED'
               WHEN 16 THEN 'NOTE_ADDED'
               WHEN 17 THEN 'NOTE_DELETED'
               WHEN 18 THEN 'SPARE_PART_ADDED'
               WHEN 19 THEN 'SPARE_PART_DELETED'
               WHEN 20 THEN 'SELLER_ASSIGNED'
               WHEN 21 THEN 'BUYER_ASSIGNED'
               WHEN 22 THEN 'REPORTED_DEFECT_CONFIRMED'
               WHEN 23 THEN 'REPORTED_DEFECT_NOT_CONFIRMED'
               WHEN 24 THEN 'INVOICE_NUMBER_ASSIGNED'
               WHEN 25 THEN 'SELLING_PRICE_CHANGED'
               WHEN 26 THEN 'NOTE_EDITED'
               WHEN 27 THEN 'BATTERY_HEALTH_CHANGED'
               WHEN 28 THEN 'ACCESSORIES_CHANGED'
               WHEN 29 THEN 'BUYER_REMOVED'
    END;

--changeset fabian:9-device-add-activity-type-code-column-unique-constraint
ALTER TABLE device_activity_type MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_activity_type_code UNIQUE (code);