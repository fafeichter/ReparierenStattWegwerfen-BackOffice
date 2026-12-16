--liquibase formatted sql

--changeset fabian:7-device-add-check-constraints
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device WHERE battery_maximum_capacity NOT BETWEEN 0 AND 100 OR battery_cycle_count < 0 OR purchase_price < 0 OR selling_price < 0
ALTER TABLE device
    ADD CONSTRAINT chk_device_battery_maximum_capacity
        CHECK (battery_maximum_capacity IS NULL OR battery_maximum_capacity BETWEEN 0 AND 100),
    ADD CONSTRAINT chk_device_battery_cycle_count
        CHECK (battery_cycle_count IS NULL OR battery_cycle_count >= 0),
    ADD CONSTRAINT chk_device_purchase_price
        CHECK (purchase_price >= 0),
    ADD CONSTRAINT chk_device_selling_price
        CHECK (selling_price IS NULL OR selling_price >= 0);

--changeset fabian:7-device-installed-spare-part-add-check-constraints
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM device_installed_spare_part WHERE price_netto < 0
ALTER TABLE device_installed_spare_part
    ADD CONSTRAINT chk_device_installed_spare_part_price_netto
        CHECK (price_netto >= 0);