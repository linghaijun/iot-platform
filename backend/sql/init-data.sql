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
-- 4. 设备类型 - 家庭传感器
-- ============================================
INSERT INTO device_type (type_name, type_code, description, icon, manufacturer, model) VALUES
('温湿度传感器', 'TEMP_HUMIDITY_SENSOR', '用于监测家庭环境温度和湿度', 'icon-temp', '小米', 'WSDCGQ11LM'),
('人体红外传感器', 'PIR_SENSOR', '检测人体移动和存在', 'icon-pir', '小米', 'RTCGQ01LM'),
('门窗传感器', 'DOOR_WINDOW_SENSOR', '检测门窗开关状态', 'icon-door', '小米', 'MCCGQ01LM'),
('烟雾报警器', 'SMOKE_DETECTOR', '家庭火灾烟雾报警', 'icon-smoke', '小米', 'JTYJ-GD-01LM/BW'),
('天然气报警器', 'GAS_DETECTOR', '检测天然气泄漏', 'icon-gas', '小米', 'JTQJ-BF-01LM/BW'),
('水浸传感器', 'WATER_SENSOR', '检测漏水/水浸', 'icon-water', '小米', 'SJCGQ11LM'),
('光照传感器', 'LIGHT_SENSOR', '检测环境光照强度', 'icon-light', '小米', 'GZCGQ01LM'),
('智能插座', 'SMART_PLUG', '智能电源插座，可计量功耗', 'icon-plug', '小米', 'ZNCZ02LM'),
('智能灯', 'SMART_LIGHT', '智能LED照明控制', 'icon-bulb', '飞利浦', 'HUE-White'),
('空气质量传感器', 'AIR_QUALITY_SENSOR', '监测室内空气质量', 'icon-air', '青萍', 'CGS1');

-- ============================================
-- 5. 设备分组 - 家庭区域
-- ============================================
INSERT INTO device_group (group_name, parent_id, description, sort_order) VALUES
-- 一级分组 - 家庭楼层
('一层', NULL, '一层区域设备', 1),
('二层', NULL, '二层区域设备', 2),
('室外', NULL, '室外区域设备', 3),
-- 二级分组 - 房间
('客厅', 1, '一层客厅', 1),
('厨房', 1, '一层厨房', 2),
('卫生间', 1, '一层卫生间', 3),
('卧室', 2, '二层主卧', 1),
('书房', 2, '二层书房', 2),
('阳台', 3, '室外阳台', 1),
('车库', 3, '室外车库', 2);

-- ============================================
-- 6. 设备位置 - 家庭房间
-- ============================================
INSERT INTO device_location (region, building, floor, room, latitude, longitude, description) VALUES
('家庭住宅', '主楼', '1F', '客厅', 39.9042, 116.4074, '一层客厅'),
('家庭住宅', '主楼', '1F', '厨房', 39.9042, 116.4074, '一层厨房'),
('家庭住宅', '主楼', '1F', '卫生间', 39.9042, 116.4074, '一层卫生间'),
('家庭住宅', '主楼', '2F', '主卧', 39.9042, 116.4074, '二层主卧'),
('家庭住宅', '主楼', '2F', '书房', 39.9042, 116.4074, '二层书房'),
('家庭住宅', '主楼', '室外', '阳台', 39.9042, 116.4074, '室外阳台'),
('家庭住宅', '主楼', '室外', '车库', 39.9042, 116.4074, '室外车库'),
('家庭住宅', '主楼', '1F', '玄关', 39.9042, 116.4074, '一层玄关入口');

-- ============================================
-- 7. 设备类型测点配置 - 家庭传感器
-- ============================================
-- 温湿度传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(1, '温度', 'temperature', 'float', '°C', 'read', '25.0', '室内温度'),
(1, '湿度', 'humidity', 'float', '%RH', 'read', '50.0', '室内湿度'),
(1, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(1, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 人体红外传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(2, '人体存在', 'presence', 'boolean', '', 'read', 'false', '是否检测到人体'),
(2, '移动状态', 'motion', 'boolean', '', 'read', 'false', '是否检测到移动'),
(2, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(2, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 门窗传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(3, '门窗状态', 'status', 'boolean', '', 'read', 'false', 'true=打开,false=关闭'),
(3, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(3, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 烟雾报警器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(4, '烟雾浓度', 'smoke_level', 'integer', '', 'read', '0', '烟雾浓度等级0-100'),
(4, '报警状态', 'alarm', 'boolean', '', 'read', 'false', '烟雾报警状态'),
(4, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(4, '自检状态', 'self_test', 'boolean', '', 'read', 'false', '自检进行中');

-- 天然气报警器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(5, '天然气浓度', 'gas_level', 'integer', 'ppm', 'read', '0', '天然气浓度'),
(5, '报警状态', 'alarm', 'boolean', '', 'read', 'false', '天然气泄漏报警'),
(5, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量');

-- 水浸传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(6, '水浸状态', 'water_detected', 'boolean', '', 'read', 'false', '是否检测到水浸'),
(6, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(6, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 光照传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(7, '光照强度', 'illuminance', 'integer', 'lux', 'read', '0', '环境光照强度'),
(7, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量'),
(7, '信号强度', 'signal', 'integer', 'dBm', 'read', '-60', '无线信号强度');

-- 智能插座测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(8, '开关状态', 'power', 'boolean', '', 'read_write', 'false', '插座开关'),
(8, '当前功率', 'power_consumption', 'float', 'W', 'read', '0.0', '当前功耗'),
(8, '累计电量', 'energy', 'float', 'kWh', 'read', '0.0', '累计用电量'),
(8, '电压', 'voltage', 'float', 'V', 'read', '220.0', '当前电压');

-- 智能灯测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(9, '开关状态', 'power', 'boolean', '', 'read_write', 'false', '灯光开关'),
(9, '亮度', 'brightness', 'integer', '%', 'read_write', '100', '亮度百分比'),
(9, '色温', 'color_temp', 'integer', 'K', 'read_write', '4000', '色温开尔文值'),
(9, '功耗', 'power_consumption', 'float', 'W', 'read', '0.0', '当前功耗');

-- 空气质量传感器测点
INSERT INTO device_type_point (device_type_id, point_name, point_identifier, data_type, unit, access_mode, default_value, description) VALUES
(10, 'PM2.5', 'pm25', 'integer', 'μg/m³', 'read', '0', 'PM2.5浓度'),
(10, 'CO2', 'co2', 'integer', 'ppm', 'read', '400', '二氧化碳浓度'),
(10, '温度', 'temperature', 'float', '°C', 'read', '25.0', '室内温度'),
(10, '湿度', 'humidity', 'float', '%RH', 'read', '50.0', '室内湿度'),
(10, '电池电量', 'battery', 'integer', '%', 'read', '100', '电池剩余电量');

-- ============================================
-- 8. 设备数据 - 家庭传感器实例
-- ============================================
INSERT INTO device (device_name, device_code, serial_number, device_type_id, api_key, mqtt_username, mqtt_password, status, group_id, location_id, description) VALUES
-- 温湿度传感器
('客厅温湿度传感器', 'TH-001', 'SN-TH-001', 1, 'api_key_th_001_x7k9m2', 'device_th_001', 'mqtt_pass_th_001', 'Online', 4, 1, '客厅温湿度监测'),
('卧室温湿度传感器', 'TH-002', 'SN-TH-002', 1, 'api_key_th_002_p3n5q8', 'device_th_002', 'mqtt_pass_th_002', 'Online', 7, 4, '主卧温湿度监测'),
('书房温湿度传感器', 'TH-003', 'SN-TH-003', 1, 'api_key_th_003_r2t6y1', 'device_th_003', 'mqtt_pass_th_003', 'Online', 8, 5, '书房温湿度监测'),

-- 人体红外传感器
('客厅人体传感器', 'PIR-001', 'SN-PIR-001', 2, 'api_key_pir_001_a1s2d3', 'device_pir_001', 'mqtt_pass_pir_001', 'Online', 4, 1, '客厅人体检测'),
('卧室人体传感器', 'PIR-002', 'SN-PIR-002', 2, 'api_key_pir_002_f4g5h6', 'device_pir_002', 'mqtt_pass_pir_002', 'Online', 7, 4, '主卧人体检测'),
('玄关人体传感器', 'PIR-003', 'SN-PIR-003', 2, 'api_key_pir_003_j7k8l9', 'device_pir_003', 'mqtt_pass_pir_003', 'Online', 4, 8, '玄关人体检测'),

-- 门窗传感器
('大门门窗传感器', 'DW-001', 'SN-DW-001', 3, 'api_key_dw_001_v4b5n6', 'device_dw_001', 'mqtt_pass_dw_001', 'Online', 4, 8, '大门状态检测'),
('卧室窗户传感器', 'DW-002', 'SN-DW-002', 3, 'api_key_dw_002_m7q8w9', 'device_dw_002', 'mqtt_pass_dw_002', 'Online', 7, 4, '卧室窗户状态'),
('阳台门传感器', 'DW-003', 'SN-DW-003', 3, 'api_key_dw_003_e3r4t5', 'device_dw_003', 'mqtt_pass_dw_003', 'Online', 9, 6, '阳台门状态'),

-- 烟雾报警器
('客厅烟雾报警器', 'SMK-001', 'SN-SMK-001', 4, 'api_key_smk_001_r1t2y3', 'device_smk_001', 'mqtt_pass_smk_001', 'Online', 4, 1, '客厅烟雾探测'),
('厨房烟雾报警器', 'SMK-002', 'SN-SMK-002', 4, 'api_key_smk_002_u4i5o6', 'device_smk_002', 'mqtt_pass_smk_002', 'Online', 5, 2, '厨房烟雾探测'),
('卧室烟雾报警器', 'SMK-003', 'SN-SMK-003', 4, 'api_key_smk_003_p7a8s9', 'device_smk_003', 'mqtt_pass_smk_003', 'Online', 7, 4, '卧室烟雾探测'),

-- 天然气报警器
('厨房天然气报警器', 'GAS-001', 'SN-GAS-001', 5, 'api_key_gas_001_d1f2g3', 'device_gas_001', 'mqtt_pass_gas_001', 'Online', 5, 2, '厨房天然气检测'),

-- 水浸传感器
('卫生间水浸传感器', 'WT-001', 'SN-WT-001', 6, 'api_key_wt_001_h4j5k6', 'device_wt_001', 'mqtt_pass_wt_001', 'Online', 6, 3, '卫生间漏水检测'),
('厨房水浸传感器', 'WT-002', 'SN-WT-002', 6, 'api_key_wt_002_l7z8x9', 'device_wt_002', 'mqtt_pass_wt_002', 'Online', 5, 2, '厨房漏水检测'),

-- 光照传感器
('客厅光照传感器', 'LUX-001', 'SN-LUX-001', 7, 'api_key_lux_001_c1v2b3', 'device_lux_001', 'mqtt_pass_lux_001', 'Online', 4, 1, '客厅光照检测'),
('卧室光照传感器', 'LUX-002', 'SN-LUX-002', 7, 'api_key_lux_002_n4m5q6', 'device_lux_002', 'mqtt_pass_lux_002', 'Online', 7, 4, '卧室光照检测'),

-- 智能插座
('客厅电视插座', 'PLUG-001', 'SN-PLUG-001', 8, 'api_key_plug_001_w7e8r9', 'device_plug_001', 'mqtt_pass_plug_001', 'Online', 4, 1, '客厅电视电源'),
('书房电脑插座', 'PLUG-002', 'SN-PLUG-002', 8, 'api_key_plug_002_t1y2u3', 'device_plug_002', 'mqtt_pass_plug_002', 'Online', 8, 5, '书房电脑电源'),
('卧室空调插座', 'PLUG-003', 'SN-PLUG-003', 8, 'api_key_plug_003_i4o5p6', 'device_plug_003', 'mqtt_pass_plug_003', 'Online', 7, 4, '卧室空调电源'),

-- 智能灯
('客厅主灯', 'LIGHT-001', 'SN-LIGHT-001', 9, 'api_key_light_001_a7s8d9', 'device_light_001', 'mqtt_pass_light_001', 'Online', 4, 1, '客厅主照明'),
('卧室主灯', 'LIGHT-002', 'SN-LIGHT-002', 9, 'api_key_light_002_f1g2h3', 'device_light_002', 'mqtt_pass_light_002', 'Online', 7, 4, '卧室主照明'),
('书房台灯', 'LIGHT-003', 'SN-LIGHT-003', 9, 'api_key_light_003_j4k5l6', 'device_light_003', 'mqtt_pass_light_003', 'Online', 8, 5, '书房台灯'),
('厨房灯', 'LIGHT-004', 'SN-LIGHT-004', 9, 'api_key_light_004_z7x8c9', 'device_light_004', 'mqtt_pass_light_004', 'Online', 5, 2, '厨房照明'),

-- 空气质量传感器
('客厅空气质量传感器', 'AIR-001', 'SN-AIR-001', 10, 'api_key_air_001_q1w2e3', 'device_air_001', 'mqtt_pass_air_001', 'Online', 4, 1, '客厅空气质量监测'),
('卧室空气质量传感器', 'AIR-002', 'SN-AIR-002', 10, 'api_key_air_002_r4t5y6', 'device_air_002', 'mqtt_pass_air_002', 'Online', 7, 4, '卧室空气质量监测');

-- ============================================
-- 9. 告警规则 - 家庭场景
-- ============================================
INSERT INTO alert_rule (rule_name, rule_type, device_type_id, point_identifier, condition_type, threshold_value, severity, duration, enabled, notification_channels, description) VALUES
-- 温湿度传感器告警
('室内高温告警', 'threshold', 1, 'temperature', 'gt', 30.0, 'Warning', 300, 1, 'email,sms', '室内温度超过30度'),
('室内低温告警', 'threshold', 1, 'temperature', 'lt', 10.0, 'Warning', 300, 1, 'email,sms', '室内温度低于10度'),
('室内高湿度告警', 'threshold', 1, 'humidity', 'gt', 70.0, 'Warning', 600, 1, 'email', '室内湿度超过70%'),
('温湿度传感器低电量', 'threshold', 1, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 人体传感器告警
('人体传感器低电量', 'threshold', 2, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 门窗传感器告警
('门窗传感器低电量', 'threshold', 3, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 烟雾报警器告警
('烟雾报警', 'threshold', 4, 'smoke_level', 'gt', 50, 'Critical', 0, 1, 'email,sms,webhook', '检测到烟雾'),
('烟雾报警器低电量', 'threshold', 4, 'battery', 'lt', 20, 'Warning', 0, 1, 'email', '烟雾报警器电量低'),

-- 天然气报警器告警
('天然气泄漏报警', 'threshold', 5, 'gas_level', 'gt', 100, 'Critical', 0, 1, 'email,sms,webhook', '检测到天然气泄漏'),
('天然气报警器低电量', 'threshold', 5, 'battery', 'lt', 20, 'Warning', 0, 1, 'email', '天然气报警器电量低'),

-- 水浸传感器告警
('水浸报警', 'threshold', 6, 'water_detected', 'eq', 1, 'Critical', 0, 1, 'email,sms,webhook', '检测到漏水'),
('水浸传感器低电量', 'threshold', 6, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 光照传感器告警
('光照传感器低电量', 'threshold', 7, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 智能插座告警
('插座过载告警', 'threshold', 8, 'power_consumption', 'gt', 2000.0, 'Critical', 60, 1, 'email,sms', '功率超过2000W'),

-- 空气质量传感器告警
('PM2.5超标告警', 'threshold', 10, 'pm25', 'gt', 75, 'Warning', 600, 1, 'email', 'PM2.5超过75μg/m³'),
('CO2超标告警', 'threshold', 10, 'co2', 'gt', 1000, 'Warning', 600, 1, 'email', 'CO2浓度超过1000ppm'),
('空气质量传感器低电量', 'threshold', 10, 'battery', 'lt', 20, 'Info', 0, 1, 'email', '电池电量低于20%'),

-- 设备离线告警
('设备离线告警', 'offline', NULL, NULL, NULL, NULL, 'Warning', 300, 1, 'email', '设备离线超过5分钟');

-- ============================================
-- 10. 设备测点实例初始化
-- ============================================
-- 为每个设备创建测点实例，基于设备类型测点配置
INSERT INTO device_point (device_id, point_identifier, point_name, data_type, unit, access_mode, description)
SELECT 
    d.id AS device_id,
    dtp.point_identifier,
    dtp.point_name,
    dtp.data_type,
    dtp.unit,
    dtp.access_mode,
    dtp.description
FROM device d
JOIN device_type_point dtp ON d.device_type_id = dtp.device_type_id
ORDER BY d.id, dtp.id;

-- ============================================
-- 11. 系统配置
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
SELECT '设备测点统计', COUNT(*) FROM device_point
UNION ALL
SELECT '告警规则统计', COUNT(*) FROM alert_rule;
