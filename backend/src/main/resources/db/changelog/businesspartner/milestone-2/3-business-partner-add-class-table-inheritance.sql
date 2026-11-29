--liquibase formatted sql

--changeset fabian:3-business-partner-class-table-inheritance-add-type-column
ALTER TABLE business_partner
    ADD COLUMN business_partner_type varchar(16) DEFAULT NULL AFTER business_partner_address_id;

--changeset fabian:3-business-partner-class-table-inheritance-fill-type-column
UPDATE business_partner
SET business_partner_type = CASE
                                WHEN company_name IS NOT NULL OR company_uid IS NOT NULL THEN 'COMPANY'
                                ELSE 'PERSON'
    END;

--changeset fabian:3-business-partner-class-table-inheritance-constrain-type-column
ALTER TABLE business_partner
    MODIFY COLUMN business_partner_type varchar (16) NOT NULL,
    ADD UNIQUE KEY uq_bp_id_type (business_partner_id, business_partner_type),
    ADD CONSTRAINT chk_bp_type
    CHECK (business_partner_type IN ('PERSON', 'COMPANY'));

--changeset fabian:3-business-partner-class-table-inheritance-create-person-table
CREATE TABLE business_partner_person
(
    business_partner_id   int         NOT NULL,
    business_partner_type varchar(16) NOT NULL DEFAULT 'PERSON',
    created_at            datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (business_partner_id),
    KEY                   idx_bpp_business_partner_id_type (business_partner_id, business_partner_type),
    CONSTRAINT chk_bpp_type
        CHECK (business_partner_type = 'PERSON'),
    CONSTRAINT fk_bpp_business_partner_id
        FOREIGN KEY (business_partner_id, business_partner_type) REFERENCES business_partner (business_partner_id, business_partner_type)
);

--changeset fabian:3-business-partner-class-table-inheritance-create-company-table
CREATE TABLE business_partner_company
(
    business_partner_id   int          NOT NULL,
    name                  varchar(256) NOT NULL,
    uid                   varchar(32)           DEFAULT NULL,
    business_partner_type varchar(16)  NOT NULL DEFAULT 'COMPANY',
    created_at            datetime(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            datetime(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (business_partner_id),
    UNIQUE KEY uq_bpc_uid (uid),
    KEY                   idx_bpc_business_partner_id_type (business_partner_id, business_partner_type),
    CONSTRAINT chk_bpc_type
        CHECK (business_partner_type = 'COMPANY'),
    CONSTRAINT fk_bpc_business_partner_id
        FOREIGN KEY (business_partner_id, business_partner_type) REFERENCES business_partner (business_partner_id, business_partner_type)
);

--changeset fabian:3-business-partner-class-table-inheritance-migrate-persons
INSERT INTO business_partner_person (business_partner_id, created_at, updated_at)
SELECT business_partner_id, created_at, updated_at
FROM business_partner
WHERE business_partner_type = 'PERSON';

--changeset fabian:3-business-partner-class-table-inheritance-migrate-companies
INSERT INTO business_partner_company (business_partner_id, name, uid, created_at, updated_at)
SELECT business_partner_id, company_name, company_uid, created_at, updated_at
FROM business_partner
WHERE business_partner_type = 'COMPANY';

--changeset fabian:3-business-partner-class-table-inheritance-drop-old-company-columns
ALTER TABLE business_partner
DROP INDEX uq_bp_company_uid,
DROP
COLUMN company_name,
DROP
COLUMN company_uid;