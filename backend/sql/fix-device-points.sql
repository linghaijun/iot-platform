-- 为现有设备从设备类型模板复制测点配置
-- 设备ID 1-5: 温湿度传感器 (device_type_id = 1)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 1, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 1;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 2, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 1;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 3, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 1;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 4, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 1;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 5, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 1;

-- 设备ID 6-9: 智能电表 (device_type_id = 2)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 6, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 2;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 7, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 2;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 8, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 2;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 9, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 2;

-- 设备ID 10-13: 智能门锁 (device_type_id = 3)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 10, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 3;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 11, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 3;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 12, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 3;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 13, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 3;

-- 设备ID 14-17: 摄像头 (device_type_id = 4)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 14, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 4;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 15, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 4;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 16, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 4;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 17, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 4;

-- 设备ID 18-21: 空调控制器 (device_type_id = 5)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 18, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 5;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 19, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 5;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 20, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 5;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 21, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 5;

-- 设备ID 22-24: 烟雾探测器 (device_type_id = 6)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 22, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 6;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 23, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 6;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 24, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 6;

-- 设备ID 25-27: 水浸传感器 (device_type_id = 7)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 25, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 7;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 26, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 7;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 27, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 7;

-- 设备ID 28-31: 智能照明 (device_type_id = 8)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 28, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 8;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 29, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 8;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 30, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 8;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 31, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 8;

-- 设备ID 32-34: 门禁控制器 (device_type_id = 9)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 32, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 9;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 33, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 9;
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 34, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 9;

-- 设备ID 35: 环境监测站 (device_type_id = 10)
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, custom_value, description)
SELECT 35, point_identifier, point_name, data_type, unit, access_mode, default_value, description
FROM device_type_point WHERE device_type_id = 10;
