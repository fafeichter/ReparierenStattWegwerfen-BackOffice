--liquibase formatted sql

--changeset fabian:7-model-add-series-code-column
ALTER TABLE model_series
    ADD COLUMN code varchar(64) NULL AFTER name;

--changeset fabian:7-model-fill-series-code-column
UPDATE model_series
SET code = CASE model_series_id
               WHEN 1 THEN 'MACBOOK_AIR'
               WHEN 2 THEN 'MACBOOK_PRO'
               WHEN 3 THEN 'MACBOOK_NEO'
               WHEN 4 THEN 'IPAD_PRO'
               WHEN 5 THEN 'IPAD_AIR'
    END;

--changeset fabian:7-model-add-series-code-unique-column
ALTER TABLE model_series MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_model_series_code UNIQUE (code);