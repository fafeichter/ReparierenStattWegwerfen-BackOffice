--liquibase formatted sql

--changeset fabian:7-model-series-add-code
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM model_series WHERE model_series_id NOT IN (1,2,3,4,5)
ALTER TABLE model_series
    ADD COLUMN code varchar(64) NULL;

UPDATE model_series
SET code = CASE model_series_id
               WHEN 1 THEN 'MACBOOK_AIR'
               WHEN 2 THEN 'MACBOOK_PRO'
               WHEN 3 THEN 'MACBOOK_NEO'
               WHEN 4 THEN 'IPAD_PRO'
               WHEN 5 THEN 'IPAD_AIR'
    END;

ALTER TABLE model_series MODIFY COLUMN code varchar (64) NOT NULL,
    ADD CONSTRAINT uq_model_series_code UNIQUE (code);