-- IoT Platform 初始化数据脚本
-- 执行前请确保表结构已创建

USE iot_platform;

-- 清理现有数据（可选，谨慎使用）
-- SET FOREIGN_KEY_CHECKS = 0;
-- TRUNCATE TABLE alert_record;
-- TRUNCATE TABLE alert_rule;
-- TRUNCATE TABLE device_point;
-- TRUNCATE TABLE device_shadow;
-- TRUNCATE TABLE device;
-- TRUNCATE TABLE device_type_point;
-- TRUNCATE TABLE device_type;
-- TRUNCATE TABLE device_group;
-- TRUNCATE TABLE device_location;
-- TRUNCATE TABLE sys_role_permission;
-- TRUNCATE TABLE sys_permission;
-- TRUNCATE TABLE sys_user;
-- TRUNCATE TABLE sys_role;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 1. 权限数据
-- ============================================
INSERT INTO sys_permission (permission_name, resource, action, description) VALUES
-- 设备管理权限
('设备查看', '/api/devices', 'GET', '查看设备列表和详情'),
('设备创建', '/api/devices', 'POST', '创建新设备'),
('设备编辑', '/api/devices', 'PUT', '编辑设备信息'),
('设备删除', '/api/devices', 'DELETE', '删除设备'),
('设备控制', '/api/devices/control', 'POST', '控制设备操作'),

-- 设备类型权限
('设备类型查看', '/api/device-types', 'GET', '查看设备类型'),
('设备类型管理', '/api/device-types', 'POST', '管理设备类型'),

-- 设备分组权限
('分组查看', '/api/device-groups', 'GET', '查看设备分组'),
('分组管理', '/api/device-groups', 'POST', '管理设备分组'),

-- 测点权限
('测点查看', '/api/points', 'GET', '查看测点配置'),
('测点管理', '/api/points', 'POST', '管理测点配置'),

-- 告警权限
('告警查看', '/api/alerts', 'GET', '查看告警信息'),
('告警处理', '/api/alerts/acknowledge', 'POST', '确认和处理告警'),
('告警规则管理', '/api/alert-rules', 'POST', '管理告警规则'),

-- 数据权限
('实时数据查看', '/api/telemetry/realtime', 'GET', '查看实时数据'),
('历史数据查看', '/api/telemetry/history', 'GET', '查看历史数据'),

-- 系统权限
('用户管理', '/api/users', 'POST', '管理系统用户'),
('角色管理', '/api/roles', 'POST', '管理角色权限'),
('系统配置', '/api/config', 'POST', '系统配置管理'),
('审计日志查看', '/api/audit-logs', 'GET', '查看审计日志');

-- ============================================
-- 2. 角色权限关联
-- ============================================
-- 超级管理员(id=1) 拥有所有权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 设备管理员(id=2) 拥有设备和测点相关权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE resource IN (
    '/api/devices', '/api/device-types', '/api/device-groups', '/api/points', '/api/telemetry/realtime', '/api/telemetry/history'
);

-- 运维人员(id=3) 拥有监控和告警权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE resource IN (
    '/api/devices', '/api/alerts', '/api/alerts/acknowledge', '/api/alert-rules',
    '/api/telemetry/realtime', '/api/telemetry/history', '/api/points'
);

-- 访客(id=4) 只有查看权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE action = 'GET';

-- ============================================
-- 3. 用户数据 (密码均为 password123)
-- BCrypt hash: $2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe
-- ============================================
INSERT INTO sys_user (username, password, email, phone, nickname, status, role_id) VALUES
-- admin 已存在，跳过
-- ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@iot.com', '13800000000', '超级管理员', 1, 1),
('device_admin', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'device_admin@iot.com', '13800000001', '设备管理员张三', 1, 2),
('operator1', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'operator1@iot.com', '13800000002', '运维人员李四', 1, 3),
('operator2', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'operator2@iot.com', '13800000003', '运维人员王五', 1, 3),
('viewer1', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'viewer1@iot.com', '13800000004', '访客赵六', 1, 4),
('viewer2', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'viewer2@iot.com', '13800000005', '访客钱七', 1, 4),
('test_user', '$2a$10$EqKcp1WFKVQISheBxkV3FeYMmM8sOBfKLOlLGiXfY6wRvFJYqGKCe', 'test@iot.com', '13800000006', '测试用户', 0, 4);

-- ============================================
-- 4. 设备类型
-- ============================================
INSERT INTO device_type (type_name, type_code, description, icon, manufacturer, model) VALUES
('温湿度传感器', 'TEMP_HUMIDITY_SENSOR', '用于监测环境温度和湿度', 'icon-temp', '华为', 'TH-2000'),
('智能电表', 'SMART_METER', '智能电力监测设备', 'icon-meter', '施耐德电气', 'PM5560'),
('智能门锁', 'SMART_LOCK', '支持远程控制的智能门锁', 'icon-lock', '小米', 'XM-L01'),
('摄像头', 'CAMERA', '高清网络摄像头', 'icon-camera', '海康威视', 'DS-2CD2143G2-I'),
('空调控制器', 'AC_CONTROLLER', '中央空调智能控制器', 'icon-ac', '大金', 'DK-CTRL-500'),
('烟雾探测器', 'SMOKE_DETECTOR', '火灾烟雾报警探测器', 'icon-smoke', '霍尼韦尔', 'XLS100'),
('水浸传感器', 'WATER_SENSOR', '漏水检测传感器', 'icon-water', '博世', 'BWT-100'),
('智能照明', 'SMART_LIGHT', '智能LED照明控制', 'icon-light', '飞利浦', 'HUE-PRO'),
('门禁控制器', 'ACCESS_CONTROL', '门禁系统控制器', 'icon-door', '中控智慧', 'ZKTeco-K40'),
('环境监测站', 'ENV_STATION', '综合环境监测设备', 'icon-env', '西门子', 'SITRANS');

-- ============================================
-- 5. 设备分组
-- ============================================
INSERT INTO device_group (group_name, parent_id, description, sort_order) VALUES
-- 一级分组
('总部大楼', NULL, '总部办公大楼设备', 1),
('研发中心', NULL, '研发中心设备', 2),
('生产基地', NULL, '生产基地设备', 3),
-- 二级分组
('总部-1楼', 1, '总部大楼1楼', 1),
('总部-2楼', 1, '总部大楼2楼', 2),
('总部-3楼', 1, '总部大楼3楼', 3),
('研发-实验室', 2, '研发实验室', 1),
('研发-办公区', 2, '研发办公区域', 2),
('生产-车间A', 3, '生产车间A区', 1),
('生产-车间B', 3, '生产车间B区', 2),
('生产-仓库', 3, '生产仓库区域', 3);

-- ============================================
-- 6. 设备位置
-- ============================================
INSERT INTO device_location (region, building, floor, room, latitude, longitude, description) VALUES
('北京总部', '主楼', '1F', '大厅', 39.9042, 116.4074, '总部大楼一楼大厅'),
('北京总部', '主楼', '1F', '会议室101', 39.9042, 116.4074, '一楼会议室'),
('北京总部', '主楼', '2F', '办公区A', 39.9042, 116.4074, '二楼办公区A区'),
('北京总部', '主楼', '2F', '办公区B', 39.9042, 116.4074, '二楼办公区B区'),
('北京总部', '主楼', '3F', '会议室301', 39.9042, 116.4074, '三楼大会议室'),
('北京总部', '主楼', '3F', '机房', 39.9042, 116.4074, '三楼服务器机房'),
('北京研发', '研发楼', '1F', '实验室1', 39.9100, 116.4100, '研发一楼实验室'),
('北京研发', '研发楼', '1F', '实验室2', 39.9100, 116.4100, '研发一楼实验室2'),
('北京研发', '研发楼', '2F', '办公区', 39.9100, 116.4100, '研发二楼办公区'),
('天津基地', '生产车间', '1F', '车间A', 39.1000, 117.2000, '天津生产基地车间A'),
('天津基地', '生产车间', '1F', '车间B', 39.1000, 117.2000, '天津生产基地车间B'),
('天津基地', '仓库', '1F', '原材料库', 39.1000, 117.2000, '原材料仓库'),
('天津基地', '仓库', '1F', '成品库', 39.1000, 117.2000, '成品仓库');

-- ============================================
-- 7. 设备类型测点配置
-- ============================================
-- 温湿度传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(1, '温度', 'temperature', 'float', '°C', 'read', '25.0', '环境温度'),
(1, '湿度', 'humidity', 'float', '%RH', 'read', '50.0', '环境湿度'),
(1, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(1, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 智能电表测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(2, '电压', 'voltage', 'float', 'V', 'read', '220.0', '当前电压'),
(2, '电流', 'current', 'float', 'A', 'read', '0.0', '当前电流'),
(2, '功率', 'power', 'float', 'kW', 'read', '0.0', '当前功率'),
(2, '电能', 'energy', 'float', 'kWh', 'read', '0.0', '累计电能'),
(2, '功率因数', 'power_factor', 'float', '', 'read', '0.95', '功率因数'),
(2, '频率', 'frequency', 'float', 'Hz', 'read', '50.0', '电网频率');

-- 智能门锁测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(3, '锁状态', 'lock_state', 'boolean', '', 'read', 'true', 'true=锁定,false=解锁'),
(3, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(3, '开门记录', 'open_count', 'integer', '', 'read', '0', '今日开门次数'),
(3, '远程开锁', 'remote_unlock', 'boolean', '', 'write', 'false', '远程开锁命令');

-- 摄像头测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(4, '在线状态', 'online', 'boolean', '', 'read', 'true', '设备在线状态'),
(4, '录制状态', 'recording', 'boolean', '', 'read', 'false', '是否正在录制'),
(4, '移动侦测', 'motion_detect', 'boolean', '', 'read', 'false', '移动侦测报警'),
(4, '存储使用率', 'storage_usage', 'integer', '%', 'read', '0', '存储空间使用率');

-- 空调控制器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(5, '运行状态', 'running', 'boolean', '', 'read', 'false', '空调运行状态'),
(5, '当前温度', 'current_temp', 'float', '°C', 'read', '25.0', '当前室内温度'),
(5, '设定温度', 'set_temp', 'float', '°C', 'read_write', '26.0', '设定目标温度'),
(5, '运行模式', 'mode', 'string', '', 'read_write', 'cool', 'cool/heat/auto/fan/dry'),
(5, '风速', 'fan_speed', 'string', '', 'read_write', 'auto', 'auto/low/medium/high');

-- 烟雾探测器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(6, '烟雾浓度', 'smoke_level', 'integer', '', 'read', '0', '烟雾浓度等级0-100'),
(6, '报警状态', 'alarm', 'boolean', '', 'read', 'false', '烟雾报警状态'),
(6, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(6, '自检状态', 'self_test', 'boolean', '', 'read', 'false', '自检进行中');

-- 水浸传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(7, '水浸状态', 'water_detected', 'boolean', '', 'read', 'false', '是否检测到水浸'),
(7, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(7, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 智能照明测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(8, '开关状态', 'power', 'boolean', '', 'read_write', 'false', '灯光开关'),
(8, '亮度', 'brightness', 'integer', '%', 'read_write', '100', '亮度百分比'),
(8, '色温', 'color_temp', 'integer', 'K', 'read_write', '4000', '色温开尔文值'),
(8, '功耗', 'power_consumption', 'float', 'W', 'read', '0.0', '当前功耗');

-- 门禁控制器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(9, '门状态', 'door_state', 'string', '', 'read', 'closed', 'open/closed/forced'),
(9, '刷卡记录', 'card_count', 'integer', '', 'read', '0', '今日刷卡次数'),
(9, '远程开门', 'remote_open', 'boolean', '', 'write', 'false', '远程开门命令'),
(9, '报警状态', 'alarm', 'boolean', '', 'read', 'false', '门禁报警状态');

-- 环境监测站测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(10, 'PM2.5', 'pm25', 'integer', 'μg/m³', 'read', '0', 'PM2.5浓度'),
(10, 'PM10', 'pm10', 'integer', 'μg/m³', 'read', '0', 'PM10浓度'),
(10, 'CO2', 'co2', 'integer', 'ppm', 'read', '400', '二氧化碳浓度'),
(10, '甲醛', 'formaldehyde', 'float', 'mg/m³', 'read', '0.0', '甲醛浓度'),
(10, 'TVOC', 'tvoc', 'float', 'mg/m³', 'read', '0.0', '总挥发性有机物'),
(10, '噪音', 'noise', 'float', 'dB', 'read', '40.0', '环境噪音');

-- ============================================
-- 8. 设备数据
-- ============================================
INSERT INTO device (device_name, device_code, serial_number, device_type_id, api_key, mqtt_username, mqtt_password, status, group_id, location_id, description) VALUES
-- 温湿度传感器
('大厅温湿度传感器', 'TH-001', 'SN-TH-001', 1, 'api_key_th_001_x7k9m2', 'device_th_001', 'mqtt_pass_th_001', 'Online', 4, 1, '大厅入口温湿度监测'),
('会议室101温湿度', 'TH-002', 'SN-TH-002', 1, 'api_key_th_002_p3n5q8', 'device_th_002', 'mqtt_pass_th_002', 'Online', 4, 2, '会议室101环境监测'),
('办公区A温湿度', 'TH-003', 'SN-TH-003', 1, 'api_key_th_003_r2t6y1', 'device_th_003', 'mqtt_pass_th_003', 'Online', 5, 3, '二楼办公区A环境监测'),
('机房温湿度', 'TH-004', 'SN-TH-004', 1, 'api_key_th_004_w4e8u3', 'device_th_004', 'mqtt_pass_th_004', 'Online', 6, 6, '机房环境监测'),
('实验室1温湿度', 'TH-005', 'SN-TH-005', 1, 'api_key_th_005_i9o2p5', 'device_th_005', 'mqtt_pass_th_005', 'Online', 7, 7, '实验室环境监测'),

-- 智能电表
('总配电室电表', 'MT-001', 'SN-MT-001', 2, 'api_key_mt_001_a1s2d3', 'device_mt_001', 'mqtt_pass_mt_001', 'Online', 4, 6, '总配电室智能电表'),
('办公区电表', 'MT-002', 'SN-MT-002', 2, 'api_key_mt_002_f4g5h6', 'device_mt_002', 'mqtt_pass_mt_002', 'Online', 5, 3, '二楼办公区电表'),
('车间A电表', 'MT-003', 'SN-MT-003', 2, 'api_key_mt_003_j7k8l9', 'device_mt_003', 'mqtt_pass_mt_003', 'Online', 9, 10, '车间A电力监测'),
('车间B电表', 'MT-004', 'SN-MT-004', 2, 'api_key_mt_004_z1x2c3', 'device_mt_004', 'mqtt_pass_mt_004', 'Online', 10, 11, '车间B电力监测'),

-- 智能门锁
('会议室101门锁', 'LK-001', 'SN-LK-001', 3, 'api_key_lk_001_v4b5n6', 'device_lk_001', 'mqtt_pass_lk_001', 'Online', 4, 2, '会议室101智能门锁'),
('机房门锁', 'LK-002', 'SN-LK-002', 3, 'api_key_lk_002_m7q8w9', 'device_lk_002', 'mqtt_pass_lk_002', 'Online', 6, 6, '机房门禁'),
('实验室门锁', 'LK-003', 'SN-LK-003', 3, 'api_key_lk_003_e3r4t5', 'device_lk_003', 'mqtt_pass_lk_003', 'Online', 7, 7, '实验室门禁'),
('仓库门锁', 'LK-004', 'SN-LK-004', 3, 'api_key_lk_004_y6u7i8', 'device_lk_004', 'mqtt_pass_lk_004', 'Offline', 11, 12, '原材料仓库门锁'),

-- 摄像头
('大厅摄像头', 'CAM-001', 'SN-CAM-001', 4, 'api_key_cam_001_o9p0a1', 'device_cam_001', 'mqtt_pass_cam_001', 'Online', 4, 1, '大厅监控摄像头'),
('办公区摄像头', 'CAM-002', 'SN-CAM-002', 4, 'api_key_cam_002_s2d3f4', 'device_cam_002', 'mqtt_pass_cam_002', 'Online', 5, 3, '办公区监控'),
('车间A摄像头', 'CAM-003', 'SN-CAM-003', 4, 'api_key_cam_003_g5h6j7', 'device_cam_003', 'mqtt_pass_cam_003', 'Online', 9, 10, '车间A监控'),
('仓库摄像头', 'CAM-004', 'SN-CAM-004', 4, 'api_key_cam_004_k8l9z0', 'device_cam_004', 'mqtt_pass_cam_004', 'Online', 11, 12, '仓库监控'),

-- 空调控制器
('会议室101空调', 'AC-001', 'SN-AC-001', 5, 'api_key_ac_001_x1c2v3', 'device_ac_001', 'mqtt_pass_ac_001', 'Online', 4, 2, '会议室空调控制'),
('办公区A空调', 'AC-002', 'SN-AC-002', 5, 'api_key_ac_002_b4n5m6', 'device_ac_002', 'mqtt_pass_ac_002', 'Online', 5, 3, '办公区空调控制'),
('机房空调', 'AC-003', 'SN-AC-003', 5, 'api_key_ac_003_q7w8e9', 'device_ac_003', 'mqtt_pass_ac_003', 'Online', 6, 6, '机房精密空调'),

-- 烟雾探测器
('大厅烟雾探测器', 'SMK-001', 'SN-SMK-001', 6, 'api_key_smk_001_r1t2y3', 'device_smk_001', 'mqtt_pass_smk_001', 'Online', 4, 1, '大厅烟雾探测'),
('机房烟雾探测器', 'SMK-002', 'SN-SMK-002', 6, 'api_key_smk_002_u4i5o6', 'device_smk_002', 'mqtt_pass_smk_002', 'Online', 6, 6, '机房烟雾探测'),
('车间A烟雾探测器', 'SMK-003', 'SN-SMK-003', 6, 'api_key_smk_003_p7a8s9', 'device_smk_003', 'mqtt_pass_smk_003', 'Online', 9, 10, '车间A烟雾探测'),
('仓库烟雾探测器', 'SMK-004', 'SN-SMK-004', 6, 'api_key_smk_004_d1f2g3', 'device_smk_004', 'mqtt_pass_smk_004', 'Online', 11, 12, '仓库烟雾探测'),

-- 水浸传感器
('机房水浸传感器', 'WT-001', 'SN-WT-001', 7, 'api_key_wt_001_h4j5k6', 'device_wt_001', 'mqtt_pass_wt_001', 'Online', 6, 6, '机房漏水检测'),
('仓库水浸传感器', 'WT-002', 'SN-WT-002', 7, 'api_key_wt_002_l7z8x9', 'device_wt_002', 'mqtt_pass_wt_002', 'Online', 11, 13, '成品仓库漏水检测'),

-- 智能照明
('大厅照明', 'LGT-001', 'SN-LGT-001', 8, 'api_key_lgt_001_c1v2b3', 'device_lgt_001', 'mqtt_pass_lgt_001', 'Online', 4, 1, '大厅智能照明'),
('会议室101照明', 'LGT-002', 'SN-LGT-002', 8, 'api_key_lgt_002_n4m5q6', 'device_lgt_002', 'mqtt_pass_lgt_002', 'Online', 4, 2, '会议室照明'),
('办公区A照明', 'LGT-003', 'SN-LGT-003', 8, 'api_key_lgt_003_w7e8r9', 'device_lgt_003', 'mqtt_pass_lgt_003', 'Online', 5, 3, '办公区照明'),
('车间A照明', 'LGT-004', 'SN-LGT-004', 8, 'api_key_lgt_004_t1y2u3', 'device_lgt_004', 'mqtt_pass_lgt_004', 'Online', 9, 10, '车间照明'),

-- 门禁控制器
('大门门禁', 'ACS-001', 'SN-ACS-001', 9, 'api_key_acs_001_i4o5p6', 'device_acs_001', 'mqtt_pass_acs_001', 'Online', 4, 1, '大楼主入口门禁'),
('研发楼门禁', 'ACS-002', 'SN-ACS-002', 9, 'api_key_acs_002_a7s8d9', 'device_acs_002', 'mqtt_pass_acs_002', 'Online', 8, 9, '研发楼门禁'),
('车间门禁', 'ACS-003', 'SN-ACS-003', 9, 'api_key_acs_003_f1g2h3', 'device_acs_003', 'mqtt_pass_acs_003', 'Online', 9, 10, '车间入口门禁'),

-- 环境监测站
('大厅环境监测', 'ENV-001', 'SN-ENV-001', 10, 'api_key_env_001_j4k5l6', 'device_env_001', 'mqtt_pass_env_001', 'Online', 4, 1, '大厅空气质量监测'),
('实验室环境监测', 'ENV-002', 'SN-ENV-002', 10, 'api_key_env_002_z7x8c9', 'device_env_002', 'mqtt_pass_env_002', 'Online', 7, 7, '实验室空气质量监测');

-- ============================================
-- 9. 告警规则
-- ============================================
INSERT INTO alert_rule (rule_name, rule_type, device_type_id, point_identifier, condition_type, threshold_value, severity, duration, enabled, notification_channels, description) VALUES
-- 温湿度告警
('高温告警', 'threshold', 1, 'temperature', 'gt', 35.0, 'Warning', 300, 1, 'email,sms', '温度超过35度告警'),
('低温告警', 'threshold', 1, 'temperature', 'lt', 5.0, 'Warning', 300, 1, 'email,sms', '温度低于5度告警'),
('高湿度告警', 'threshold', 1, 'humidity', 'gt', 80.0, 'Warning', 600, 1, 'email', '湿度超过80%告警'),
('低电量告警', 'threshold', 1, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 电表告警
('过压告警', 'threshold', 2, 'voltage', 'gt', 240.0, 'Critical', 60, 1, 'email,sms', '电压超过240V'),
('欠压告警', 'threshold', 2, 'voltage', 'lt', 200.0, 'Warning', 60, 1, 'email,sms', '电压低于200V'),
('过载告警', 'threshold', 2, 'power', 'gt', 100.0, 'Critical', 60, 1, 'email,sms', '功率超过100kW'),

-- 门锁告警
('低电量告警', 'threshold', 3, 'battery', 'lt', 15, 'Warning', 0, 1, 'email', '门锁电池电量低于15%'),

-- 摄像头告警
('存储空间告警', 'threshold', 4, 'storage_usage', 'gt', 90, 'Warning', 0, 1, 'email', '存储空间使用超过90%'),

-- 空调告警
('机房高温告警', 'threshold', 5, 'current_temp', 'gt', 28.0, 'Critical', 300, 1, 'email,sms', '机房温度超过28度'),

-- 烟雾告警
('烟雾报警', 'threshold', 6, 'smoke_level', 'gt', 50, 'Critical', 0, 1, 'email,sms,webhook', '烟雾浓度超过阈值'),
('烟雾探测器低电量', 'threshold', 6, 'battery', 'lt', 20, 'Warning', 0, 1, 'email', '烟雾探测器电量低'),

-- 水浸告警
('水浸报警', 'threshold', 7, 'water_detected', 'eq', 1, 'Critical', 0, 1, 'email,sms,webhook', '检测到水浸'),

-- 环境监测告警
('PM2.5超标告警', 'threshold', 10, 'pm25', 'gt', 75, 'Warning', 600, 1, 'email', 'PM2.5超过75μg/m³'),
('CO2超标告警', 'threshold', 10, 'co2', 'gt', 1000, 'Warning', 600, 1, 'email', 'CO2浓度超过1000ppm'),
('甲醛超标告警', 'threshold', 10, 'formaldehyde', 'gt', 0.08, 'Critical', 300, 1, 'email,sms', '甲醛浓度超标'),

-- 设备离线告警
('设备离线告警', 'offline', NULL, NULL, NULL, NULL, 'Warning', 300, 1, 'email', '设备离线超过5分钟');

-- ============================================
-- 10. 系统配置
-- ============================================
INSERT INTO sys_config (config_key, config_value, config_type, config_scope, service_name, environment, description) VALUES
('system.name', 'IoT Platform', 'string', 'system', NULL, NULL, '系统名称'),
('system.version', '1.0.0', 'string', 'system', NULL, NULL, '系统版本'),
('mqtt.broker', 'tcp://localhost:1883', 'string', 'environment', 'iot-device', 'dev', 'MQTT Broker地址'),
('mqtt.keepalive', '60', 'int', 'environment', 'iot-device', 'dev', 'MQTT心跳间隔'),
('data.retention.days', '90', 'int', 'system', 'iot-data', NULL, '数据保留天数'),
('alert.notification.email.enabled', 'true', 'boolean', 'system', 'iot-alert', NULL, '邮件通知开关'),
('alert.notification.sms.enabled', 'true', 'boolean', 'system', 'iot-alert', NULL, '短信通知开关'),
('device.heartbeat.interval', '30', 'int', 'system', 'iot-device', NULL, '设备心跳间隔(秒)'),
('device.offline.threshold', '180', 'int', 'system', 'iot-device', NULL, '设备离线判定阈值(秒)');

-- ============================================
-- 完成
-- ============================================
SELECT '数据初始化完成!' AS message;
SELECT '用户统计' AS type, COUNT(*) AS count FROM sys_user
UNION ALL
SELECT '设备类型统计', COUNT(*) FROM device_type
UNION ALL
SELECT '设备统计', COUNT(*) FROM device
UNION ALL
SELECT '告警规则统计', COUNT(*) FROM alert_rule;
