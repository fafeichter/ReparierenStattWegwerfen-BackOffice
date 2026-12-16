--liquibase formatted sql

--changeset fabian:2-accounting-invoice-number-single-row
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM accounting_invoice_number WHERE accounting_invoice_number_id = 1
--precondition-sql-check expectedResult:1 SELECT COUNT(*) FROM accounting_invoice_number
ALTER TABLE accounting_invoice_number
    MODIFY accounting_invoice_number_id int NOT NULL;
ALTER TABLE accounting_invoice_number
    ADD CONSTRAINT chk_accounting_invoice_number_single_row
        CHECK (accounting_invoice_number_id = 1);