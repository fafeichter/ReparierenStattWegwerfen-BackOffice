--liquibase formatted sql

--changeset fabian:5-business-partner-add-activity-type-code-column
ALTER TABLE business_partner_activity_type
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:5-business-partner-fill-activity-type-code-column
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

--changeset fabian:5-business-partner-add-activity-type-code-unique-constraint
ALTER TABLE business_partner_activity_type MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_business_partner_activity_type_code UNIQUE (code);