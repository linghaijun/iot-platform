-- IoT Platform Database Schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS iot_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE iot_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    role_id BIGINT COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='系统用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    permission_name VARCHAR(100) NOT NULL COMMENT '权限名称',
    resource VARCHAR(100) NOT NULL COMMENT '资源路径',
    action VARCHAR(50) NOT NULL COMMENT '操作类型',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE INDEX idx_resource_action (resource, action)
) ENGINE=InnoDB COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_role_id (role_id),
    INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB COMMENT='角色权限关联表';

-- 设备类型表
CREATE TABLE IF NOT EXISTS device_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    type_name VARCHAR(100) NOT NULL COMMENT '类型名称',
    type_code VARCHAR(50) NOT NULL UNIQUE COMMENT '类型编码',
    description VARCHAR(500) COMMENT '描述',
    icon VARCHAR(255) COMMENT '图标',
    manufacturer VARCHAR(100) COMMENT '制造商',
    model VARCHAR(100) COMMENT '型号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_type_code (type_code)
) ENGINE=InnoDB COMMENT='设备类型表';

-- 设备表
CREATE TABLE IF NOT EXISTS device (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    device_code VARCHAR(100) NOT NULL UNIQUE COMMENT '设备编码',
    serial_number VARCHAR(100) UNIQUE COMMENT '序列号',
    device_type_id BIGINT NOT NULL COMMENT '设备类型ID',
    api_key VARCHAR(255) NOT NULL UNIQUE COMMENT 'API Key',
    mqtt_username VARCHAR(100) COMMENT 'MQTT用户名',
    mqtt_password VARCHAR(255) COMMENT 'MQTT密码',
    status VARCHAR(20) DEFAULT 'Offline' COMMENT '状态: Online/Offline/Disabled',
    group_id BIGINT COMMENT '设备分组ID',
    location_id BIGINT COMMENT '位置ID',
    last_seen_time DATETIME COMMENT '最后在线时间',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_device_code (device_code),
    INDEX idx_device_type_id (device_type_id),
    INDEX idx_api_key (api_key),
    INDEX idx_status (status),
    INDEX idx_group_id (group_id)
) ENGINE=InnoDB COMMENT='设备表';

-- 设备分组表
CREATE TABLE IF NOT EXISTS device_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    group_name VARCHAR(100) NOT NULL COMMENT '分组名称',
    parent_id BIGINT COMMENT '父分组ID',
    description VARCHAR(500) COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB COMMENT='设备分组表';

-- 设备位置表
CREATE TABLE IF NOT EXISTS device_location (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    region VARCHAR(100) COMMENT '区域',
    building VARCHAR(100) COMMENT '建筑',
    floor VARCHAR(50) COMMENT '楼层',
    room VARCHAR(100) COMMENT '房间',
    latitude DECIMAL(10, 7) COMMENT '纬度',
    longitude DECIMAL(10, 7) COMMENT '经度',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_region (region)
) ENGINE=InnoDB COMMENT='设备位置表';

-- 设备类型测点配置表
CREATE TABLE IF NOT EXISTS device_type_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_type_id BIGINT NOT NULL COMMENT '设备类型ID',
    point_name VARCHAR(100) NOT NULL COMMENT '测点名称',
    point_identifier VARCHAR(100) NOT NULL COMMENT '测点标识符',
    data_type VARCHAR(20) NOT NULL COMMENT '数据类型: integer/float/boolean/string',
    unit VARCHAR(20) COMMENT '单位',
    access_mode VARCHAR(20) DEFAULT 'read' COMMENT '访问模式: read/write/read_write',
    default_value VARCHAR(255) COMMENT '默认值',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE INDEX idx_type_point (device_type_id, point_identifier),
    INDEX idx_point_identifier (point_identifier)
) ENGINE=InnoDB COMMENT='设备类型测点配置表';

-- 设备测点实例表
CREATE TABLE IF NOT EXISTS device_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    point_identifier VARCHAR(100) NOT NULL COMMENT '测点标识符',
    point_name VARCHAR(100) COMMENT '测点名称',
    data_type VARCHAR(20) NOT NULL COMMENT '数据类型',
    unit VARCHAR(20) COMMENT '单位',
    access_mode VARCHAR(20) DEFAULT 'read' COMMENT '访问模式',
    custom_value VARCHAR(255) COMMENT '自定义值',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    UNIQUE INDEX idx_device_point (device_id, point_identifier),
    INDEX idx_device_id (device_id)
) ENGINE=InnoDB COMMENT='设备测点实例表';

-- 设备影子表
CREATE TABLE IF NOT EXISTS device_shadow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_id BIGINT NOT NULL UNIQUE COMMENT '设备ID',
    shadow_data JSON COMMENT '影子数据',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_device_id (device_id)
) ENGINE=InnoDB COMMENT='设备影子表';

-- 测点配置历史表
CREATE TABLE IF NOT EXISTS point_config_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    device_id BIGINT COMMENT '设备ID',
    device_type_id BIGINT COMMENT '设备类型ID',
    point_identifier VARCHAR(100) NOT NULL COMMENT '测点标识符',
    change_type VARCHAR(20) NOT NULL COMMENT '变更类型: create/update/delete',
    old_value JSON COMMENT '旧值',
    new_value JSON COMMENT '新值',
    operator_id BIGINT COMMENT '操作人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_device_id (device_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB COMMENT='测点配置历史表';

-- 告警规则表
CREATE TABLE IF NOT EXISTS alert_rule (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type VARCHAR(50) NOT NULL COMMENT '规则类型: threshold/trend/offline',
    device_type_id BIGINT COMMENT '设备类型ID',
    device_id BIGINT COMMENT '设备ID',
    point_identifier VARCHAR(100) COMMENT '测点标识符',
    condition_type VARCHAR(50) COMMENT '条件类型: gt/lt/eq/gte/lte',
    threshold_value DECIMAL(20, 4) COMMENT '阈值',
    trend_rate DECIMAL(10, 4) COMMENT '变化率',
    time_window INT COMMENT '时间窗口(秒)',
    severity VARCHAR(20) DEFAULT 'Warning' COMMENT '严重程度: Info/Warning/Critical',
    duration INT DEFAULT 0 COMMENT '持续时间(秒)',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    notification_channels VARCHAR(255) COMMENT '通知渠道: email/sms/webhook',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_rule_type (rule_type),
    INDEX idx_device_id (device_id),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB COMMENT='告警规则表';

-- 告警记录表
CREATE TABLE IF NOT EXISTS alert_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_id BIGINT NOT NULL COMMENT '规则ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    point_identifier VARCHAR(100) COMMENT '测点标识符',
    trigger_value DECIMAL(20, 4) COMMENT '触发值',
    threshold_value DECIMAL(20, 4) COMMENT '阈值',
    severity VARCHAR(20) COMMENT '严重程度',
    status VARCHAR(20) DEFAULT 'Triggered' COMMENT '状态: Triggered/Acknowledged/Recovered/Closed',
    trigger_time DATETIME NOT NULL COMMENT '触发时间',
    acknowledge_time DATETIME COMMENT '确认时间',
    acknowledge_by BIGINT COMMENT '确认人ID',
    recover_time DATETIME COMMENT '恢复时间',
    close_time DATETIME COMMENT '关闭时间',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_rule_id (rule_id),
    INDEX idx_device_id (device_id),
    INDEX idx_status (status),
    INDEX idx_trigger_time (trigger_time)
) ENGINE=InnoDB COMMENT='告警记录表';

-- 转发规则表
CREATE TABLE IF NOT EXISTS forwarding_rule (
    id BIGINT PRIMARY_KEY AUTO_INCREMENT COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    forward_type VARCHAR(50) NOT NULL COMMENT '转发类型: kafka/http',
    kafka_topic VARCHAR(100) COMMENT 'Kafka主题',
    kafka_bootstrap_servers VARCHAR(255) COMMENT 'Kafka服务器',
    http_url VARCHAR(500) COMMENT 'HTTP URL',
    http_method VARCHAR(10) DEFAULT 'POST' COMMENT 'HTTP方法',
    http_headers JSON COMMENT 'HTTP请求头',
    http_body_template TEXT COMMENT 'HTTP请求体模板',
    device_filter JSON COMMENT '设备过滤器',
    point_filter JSON COMMENT '测点过滤器',
    value_condition VARCHAR(255) COMMENT '值条件',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_forward_type (forward_type),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB COMMENT='转发规则表';

-- 报表模板表
CREATE TABLE IF NOT EXISTS report_template (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    template_name VARCHAR(100) NOT NULL COMMENT '模板名称',
    template_type VARCHAR(50) NOT NULL COMMENT '模板类型: realtime/trend/alarm',
    data_source JSON NOT NULL COMMENT '数据源配置',
    time_range VARCHAR(50) COMMENT '时间范围',
    aggregation JSON COMMENT '聚合配置',
    layout JSON COMMENT '布局配置',
    output_format VARCHAR(20) DEFAULT 'pdf' COMMENT '输出格式: pdf/excel/csv',
    schedule_cron VARCHAR(50) COMMENT '调度Cron表达式',
    recipients JSON COMMENT '接收人列表',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_template_type (template_type),
    INDEX idx_enabled (enabled)
) ENGINE=InnoDB COMMENT='报表模板表';

-- 配置中心表
CREATE TABLE IF NOT EXISTS sys_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT NOT NULL COMMENT '配置值',
    config_type VARCHAR(50) DEFAULT 'string' COMMENT '配置类型: string/int/boolean/json',
    config_scope VARCHAR(50) COMMENT '配置范围: system/service/environment',
    service_name VARCHAR(100) COMMENT '服务名称',
    environment VARCHAR(50) COMMENT '环境: dev/test/prod',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    INDEX idx_config_key (config_key),
    INDEX idx_service_name (service_name)
) ENGINE=InnoDB COMMENT='配置中心表';

-- 审计日志表
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    resource VARCHAR(100) COMMENT '资源',
    method VARCHAR(10) COMMENT '请求方法',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    request_body TEXT COMMENT '请求体',
    response_status INT COMMENT '响应状态',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    error_message TEXT COMMENT '错误信息',
    duration_ms INT COMMENT '耗时(毫秒)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB COMMENT='审计日志表';

-- 初始化默认角色
INSERT INTO sys_role (role_name, role_code, description) VALUES 
('超级管理员', 'SUPER_ADMIN', '拥有所有权限'),
('设备管理员', 'DEVICE_ADMIN', '设备管理和测点配置'),
('运维人员', 'OPERATOR', '监控和告警管理'),
('访客', 'VIEWER', '只读访问');

-- 初始化默认管理员用户 (密码: admin123)
INSERT INTO sys_user (username, password, email, nickname, role_id) VALUES 
('admin', '$2a$10$s6jlnjHV5Ku1y8fUQPVDpubByxpcurzIfhoyFEOuJLyzahkWHlSw.', 'admin@iot.com', '超级管理员', 1);


CREATE TABLE IF NOT EXISTS `simulator_config` (
                                                  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                                                  `name` VARCHAR(100) NOT NULL COMMENT '模拟器名称',
                                                  `device_count` INT DEFAULT 10 COMMENT '设备数量',
                                                  `data_frequency_ms` INT DEFAULT 1000 COMMENT '数据频率(毫秒)',
                                                  `device_type_id` BIGINT DEFAULT NULL COMMENT '设备类型ID',
                                                  `point_configs` TEXT DEFAULT NULL COMMENT '点位配置JSON',
                                                  `device_ids` TEXT DEFAULT NULL COMMENT '真实设备ID列表JSON',
                                                  `status` VARCHAR(20) DEFAULT 'IDLE' COMMENT '状态: IDLE, RUNNING, PAUSED, STOPPED',
                                                  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                                                  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                                                  `deleted` TINYINT DEFAULT 0 COMMENT '删除标记',
                                                  PRIMARY KEY (`id`),
                                                  INDEX `idx_name` (`name`),
                                                  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模拟器配置表';