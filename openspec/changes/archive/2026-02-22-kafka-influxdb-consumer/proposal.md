## Why

当前 IoT 平台已有数据转发功能将设备数据发送到 Kafka，但缺少从 Kafka 消费数据并存储到 InfluxDB 的消费者服务。这导致通过 Kafka 转发的数据无法持久化到时序数据库，影响数据的查询和分析能力。

## What Changes

- 新增 Kafka 消费者服务，订阅设备遥测数据 Topic
- 消费者将接收到的消息解析并写入 InfluxDB
- 支持批量消费和批量写入优化
- 实现消费失败重试和错误处理机制
- 支持消费者组实现水平扩展

## Capabilities

### New Capabilities
- `kafka-influxdb-consumer`: Kafka 消费者从指定 Topic 消费设备遥测数据并存储到 InfluxDB，支持批量处理、错误重试和消费者组

### Modified Capabilities
- `influxdb-storage`: 扩展数据写入接口，支持从 Kafka 消费的数据写入

## Impact

- **代码变更**: iot-data 模块新增 Kafka 消费者配置和服务
- **依赖**: 已有 spring-kafka 和 influxdb-client-java 依赖
- **配置**: 新增 Kafka 消费者配置项（bootstrap-servers, group-id, topic 等）
- **运维**: 需确保 Kafka 和 InfluxDB 服务可用
