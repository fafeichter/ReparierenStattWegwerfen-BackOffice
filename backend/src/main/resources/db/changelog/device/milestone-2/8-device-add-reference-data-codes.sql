--liquibase formatted sql

--changeset fabian:8-device-status-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device_status WHERE device_status_id NOT IN (1,2,3,4,5,6,7,8,9,10,11,12)
ALTER TABLE device_status
    ADD COLUMN code varchar(64) NULL;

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

ALTER TABLE device_status MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_status_code UNIQUE (code);

--changeset fabian:8-device-battery-status-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device_battery_status WHERE device_battery_status_id NOT IN (1,2,3,4)
ALTER TABLE device_battery_status
    ADD COLUMN code varchar(64) NULL;

UPDATE device_battery_status
SET code = CASE device_battery_status_id
               WHEN 1 THEN 'NOT_REPLACED'
               WHEN 2 THEN 'REPLACED_SERVICE_RECOMMENDED'
               WHEN 3 THEN 'REPLACED_DEFECTIVE'
               WHEN 4 THEN 'REPLACED_VOLUNTARILY'
    END;

ALTER TABLE device_battery_status MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_battery_status_code UNIQUE (code);

--changeset fabian:8-device-status-classification-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device_status_classification WHERE device_status_classification_id NOT IN (1,2,3)
ALTER TABLE device_status_classification
    ADD COLUMN code varchar(64) NULL;

UPDATE device_status_classification
SET code = CASE device_status_classification_id
               WHEN 1 THEN 'COMMON'
               WHEN 2 THEN 'RARE'
               WHEN 3 THEN 'SYSTEM_ONLY'
    END;

ALTER TABLE device_status_classification MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_status_classification_code UNIQUE (code);

--changeset fabian:8-device-activity-type-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device_activity_type WHERE device_activity_type_id NOT IN (1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29)
ALTER TABLE device_activity_type
    ADD COLUMN code varchar(64) NULL;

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

ALTER TABLE device_activity_type MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_device_activity_type_code UNIQUE (code);