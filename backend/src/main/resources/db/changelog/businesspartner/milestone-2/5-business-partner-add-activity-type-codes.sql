--liquibase formatted sql

--changeset fabian:5-business-partner-activity-type-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM business_partner_activity_type WHERE business_partner_activity_type_id NOT IN (1,2,3,4,5,6,7,8)
ALTER TABLE business_partner_activity_type
    ADD COLUMN code varchar(64) NULL;

UPDATE business_partner_activity_type
SET code = CASE business_partner_activity_type_id
               WHEN 1 THEN 'CREATED'
               WHEN 2 THEN 'NAME_CHANGED'
               WHEN 3 THEN 'ADDRESS_CHANGED'
               WHEN 4 THEN 'ASSIGNED_AS_SELLER'
               WHEN 5 THEN 'ASSIGNED_AS_BUYER'
               WHEN 6 THEN 'MARKED_AS_SCAMMER'
               WHEN 7 THEN 'UNMARKED_AS_SCAMMER'
               WHEN 8 THEN 'REMOVED_AS_BUYER'
    END;

ALTER TABLE business_partner_activity_type MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_business_partner_activity_type_code UNIQUE (code);