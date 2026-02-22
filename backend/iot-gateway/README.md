# IoT Gateway - 网关模块

## 模块概述

`iot-gateway` 是 IoT 平台的接入网关模块，负责设备连接管理、协议适配和消息路由。

## 核心功能

### 1. MQTT 消息处理 (service)

#### MqttMessageHandler
处理设备上报的 MQTT 消息：
- **遥测数据处理**：接收 `iot/{deviceId}/telemetry` 主题消息，解析后转发至 Kafka
- **心跳处理**：接收 `iot/{deviceId}/heartbeat` 主题消息，更新设备在线状态
- **命令响应处理**：接收 `iot/{deviceId}/response` 主题消息，处理设备命令响应

#### DeviceConnectionService
设备连接管理服务：
- 维护设备连接状态
- 更新设备在线/离线状态
- 管理连接信息缓存

#### CommandDeliveryService
命令下发服务：
- 向设备下发控制命令（通过 MQTT）
- 管理待确认命令状态
- 追踪命令执行结果

### 2. 多协议适配 (protocol)

支持多种设备接入协议：

| 协议 | 处理器 | 说明 |
|------|--------|------|
| MQTT | 内置 | 主要协议，支持发布/订阅模式 |
| HTTP | HttpProtocolHandler | RESTful API 接入 |
| TCP | TcpProtocolHandler | 自定义 TCP 协议 |
| UDP | UdpProtocolHandler | UDP 数据上报 |
| WebSocket | WebSocketProtocolHandler | 实时双向通信 |

#### ProtocolAdapterRegistry
协议适配器注册中心：
- 注册和管理协议处理器
- 根据协议类型获取对应处理器
- 查询支持的协议列表

### 3. MQTT 配置 (config)

- 连接参数配置
- Topic 订阅管理
- QoS 策略配置

## MQTT Topic 规范

| Topic | 方向 | 说明 |
|-------|------|------|
| `iot/{deviceId}/telemetry` | 设备→平台 | 遥测数据上报 |
| `iot/{deviceId}/heartbeat` | 设备→平台 | 心跳消息 |
| `iot/{deviceId}/command` | 平台→设备 | 命令下发 |
| `iot/{deviceId}/response` | 设备→平台 | 命令响应 |

## 技术栈

- Java 17
- Spring Boot 3.2.1
- Eclipse Paho MQTT Client 1.2.5
- Apache Kafka 3.6.1
