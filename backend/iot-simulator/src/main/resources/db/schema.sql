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
