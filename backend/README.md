# IoT Platform - 物联网平台后端

## 项目概述

IoT Platform 是一个基于 Spring Boot 3.2 和 Spring Cloud 的微服务架构物联网平台，提供设备接入、数据采集、告警监控、报表分析等完整功能。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 3.2.1 | 基础框架 |
| Spring Cloud | 2023.0.0 | 微服务框架 |
| MyBatis-Plus | 3.5.8 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| InfluxDB | - | 时序数据库 |
| Kafka | 3.6.1 | 消息队列 |
| MQTT (Paho) | 1.2.5 | 物联网协议 |
| JWT | 0.12.3 | 认证令牌 |
| Hutool | 5.8.23 | 工具库 |
| SpringDoc | 2.3.0 | API 文档 |
| EasyExcel | 3.3.4 | Excel 处理 |
| iText | 5.5.13 | PDF 生成 |

## 模块结构

```
iot-parent
├── iot-common      # 公共模块 - 常量、异常、分页、统一响应
├── iot-api         # API 聚合模块 - 统一 API 入口
├── iot-gateway     # 网关模块 - MQTT 接入、多协议适配
├── iot-device      # 设备管理模块 - 设备 CRUD、分组、位置、测点
├── iot-data        # 数据服务模块 - 遥测数据存储、设备影子
├── iot-alert       # 告警模块 - 告警规则、告警通知
├── iot-report      # 报表模块 - 报表生成、导出
├── iot-forward     # 数据转发模块 - Kafka/HTTP 转发
├── iot-auth        # 认证授权模块 - 用户认证、权限控制
├── iot-audit       # 审计日志模块 - 操作日志记录
├── iot-config      # 配置中心模块 - 系统配置管理
└── iot-simulator   # 设备模拟器 - 设备行为模拟
```

## 架构图

```
                    ┌─────────────────┐
                    │   设备/传感器    │
                    └────────┬────────┘
                             │ MQTT/HTTP/TCP/UDP/WebSocket
                             ▼
                    ┌─────────────────┐
                    │   iot-gateway   │ ← 设备接入网关
                    └────────┬────────┘
                             │ Kafka
                             ▼
         ┌───────────────────┼───────────────────┐
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   iot-device    │ │    iot-data     │ │   iot-alert     │
│   设备管理       │ │   数据服务       │ │   告警服务       │
└─────────────────┘ └─────────────────┘ └─────────────────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │     iot-api     │ ← API 聚合层
                    └─────────────────┘
                             │
                             ▼
                    ┌─────────────────┐
                    │   前端应用       │
                    └─────────────────┘
```

## 数据流向

```
设备 → MQTT → Gateway → Kafka → Data Service → InfluxDB
                              ↓
                         Alert Service → 通知
                              ↓
                         Forward Service → 外部系统
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- InfluxDB 2.x
- Kafka 3.x
- MQTT Broker (如 EMQX、Mosquitto)

### 数据库初始化

```bash
mysql -u root -p < sql/iot-platform.sql
```

### 编译构建

```bash
cd backend
mvn clean install
```

### 启动服务

按依赖顺序启动各模块服务。

## 各模块详细说明

请查看各模块目录下的 README.md 文件。

## 许可证

MIT License
