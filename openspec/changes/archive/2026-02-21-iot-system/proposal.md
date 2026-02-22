## Why

构建一套完整的物联网系统，实现设备数据采集、实时存储、可视化监控和告警管理，解决当前物联网数据分散管理、缺乏统一监控的问题。

## What Changes

- 创建基于 MQTT 协议的物联网网关，支持多种设备接入，可扩展其他协议（TCP/UDP/HTTP/WebSocket）
- 实现实时数据存储到 InfluxDB
- 设计灵活的测点配置系统，按设备类型定义数据点
- 开发监控、告警、报表后端服务
- 构建数据可视化 Dashboard
- 提供模拟数据生成工具
- 后端采用 Spring Boot + MyBatis-Plus 架构，模块化设计
- 前端采用 Vue 3 + frontend design
- 支持设备分组、区域、层级管理
- 支持数据转发到第三方系统 (Kafka, HTTP Webhook)
- 支持设备影子 (Device Shadow) 离线状态缓存
- 基于角色的权限管理 (RBAC)
- API 网关统一入口，支持认证、限流
- 关键操作日志审计
- 配置中心支持动态配置

## Capabilities

### New Capabilities
- `mqtt-gateway`: MQTT 协议网关，支持设备连接和数据收发，可扩展其他协议
- `protocol-adapter`: 协议适配器框架，支持 TCP/UDP/HTTP/WebSocket 扩展
- `influxdb-storage`: InfluxDB 实时数据存储服务
- `device-point-config`: 设备测点配置管理，按设备类型定义数据点
- `device-management`: 设备注册、在线状态、连接管理，支持分组/区域/层级
- `device-shadow`: 设备影子服务，离线状态缓存和同步
- `monitoring-alert`: 监控指标采集和告警触发引擎
- `data-forward`: 数据转发服务，支持 Kafka、HTTP Webhook
- `reporting`: 报表数据生成和导出
- `dashboard`: 数据可视化仪表盘
- `data-simulator`: 模拟数据生成工具
- `api-gateway`: API 网关，统一入口，支持认证、限流
- `auth-rbac`: 基于角色的权限管理
- `audit-log`: 操作日志审计
- `config-center`: 动态配置中心

### Modified Capabilities
<!-- 无现有能力修改 -->

## Impact

- 后端模块: `backend/iot-gateway`, `backend/iot-data`, `backend/iot-device`, `backend/iot-alert`, `backend/iot-report`, `backend/iot-forward`, `backend/iot-api`, `backend/iot-auth`, `backend/iot-audit`, `backend/iot-config`
- 前端: `frontend/iot-dashboard`, `frontend/iot-device`, `frontend/iot-alert`, `frontend/iot-report`, `frontend/iot-auth`
- 数据库: MySQL (设备配置、告警配置、用户权限), InfluxDB (时序数据)
- 消息队列: Kafka (内部数据流转)
- 外部依赖: MQTT Broker, InfluxDB, Kafka
