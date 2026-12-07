--liquibase formatted sql
--changeset fabian:4-device-add-device-tag-asgoodasnew-failed-test

UPDATE device_tag t
SET t.sort_order = 8
WHERE t.device_tag_id = 7;

INSERT INTO device_tag (device_tag_id, name, sort_order)
VALUES (8, 'Test bei asgoodasnew nicht bestanden', 7);

INSERT INTO device_tag_available_model_series (device_tag_available_model_series_id,
                                               device_tag_id, model_series_id)
VALUES (27, 8, 1),
       (28, 8, 2),
       (29, 8, 3),
       (30, 8, 4),
       (31, 8, 5);