--liquibase formatted sql

--changeset fabian:6-device-add-url-index
CREATE INDEX idx_device_url ON device (url(191));

--changeset fabian:6-device-add-unique-invoice-number
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM (SELECT invoice_number FROM device WHERE invoice_number IS NOT NULL GROUP BY invoice_number HAVING COUNT(*) > 1) duplicated_invoice_numbers
ALTER TABLE device
    ADD CONSTRAINT uq_device_invoice_number UNIQUE (invoice_number);