--liquibase formatted sql

--changeset fabian:2-accounting-invoice-number-add-single-row-check
ALTER TABLE accounting_invoice_number
    MODIFY accounting_invoice_number_id int NOT NULL;
ALTER TABLE accounting_invoice_number
    ADD CONSTRAINT chk_accounting_invoice_number_single_row
        CHECK (accounting_invoice_number_id = 1);