-- Add house 3D dashboard fields to device table
ALTER TABLE device ADD COLUMN position_x DECIMAL(10,2) DEFAULT NULL COMMENT '3D空间X坐标';
ALTER TABLE device ADD COLUMN position_y DECIMAL(10,2) DEFAULT NULL COMMENT '3D空间Y坐标';
ALTER TABLE device ADD COLUMN position_z DECIMAL(10,2) DEFAULT NULL COMMENT '3D空间Z坐标';
ALTER TABLE device ADD COLUMN show_in_house TINYINT(1) DEFAULT 1 COMMENT '是否在房屋视图中展示';

-- Add house 3D dashboard fields to device_point table
ALTER TABLE device_point ADD COLUMN show_in_house TINYINT(1) DEFAULT 1 COMMENT '是否在房屋视图中展示';
ALTER TABLE device_point ADD COLUMN display_order INT DEFAULT 0 COMMENT '展示顺序';
