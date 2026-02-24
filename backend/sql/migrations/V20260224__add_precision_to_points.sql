ALTER TABLE device_type_point
    ADD COLUMN `precision` INT DEFAULT 2 COMMENT '小数精度(0-6位)' AFTER data_type;

ALTER TABLE device_point
    ADD COLUMN `precision` INT DEFAULT 2 COMMENT '小数精度(0-6位)' AFTER data_type;