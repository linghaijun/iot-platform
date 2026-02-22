## Context

IoT 平台当前架构中，设备遥测数据通过 MQTT 网关接收后，转发到 Kafka Topic `iot.raw`。数据格式为 `List<TelemetryData>` 的 JSON 序列化字符串。现有的 InfluxDB 服务 (`InfluxDBService`) 已支持单点和批量写入，但缺少从 Kafka 消费数据并调用写入的逻辑。

## Goals / Non-Goals

**Goals:**
- 实现 Kafka 消费者订阅 `iot.raw` Topic
- 将消费的消息解析为 `TelemetryData` 列表并写入 InfluxDB
- 支持批量消费和批量写入以优化性能
- 实现消费失败重试机制
- 支持消费者组实现水平扩展

**Non-Goals:**
- 不处理消息过滤和转换（由数据转发模块负责）
- 不实现复杂的错误告警机制（由监控模块负责）
- 不实现死信队列（可后续扩展）

## Decisions

### 1. 使用 Spring Kafka 注解式消费者
**选择**: 使用 `@KafkaListener` 注解
**理由**: 项目已引入 `spring-kafka` 依赖，注解式开发简洁，与 Spring Boot 集成良好
**备选**: 手动管理 KafkaConsumer，但需要更多样板代码

### 2. 批量消费模式
**选择**: 配置 `batch=true` 批量消费
**理由**: 遥测数据写入频繁，批量消费可减少网络开销，提高吞吐量
**配置**: `max-poll-records: 100`, `fetch-min-size: 1KB`

### 3. 消费者组配置
**选择**: 使用配置化的消费者组 ID
**理由**: 支持多实例部署时自动负载均衡，默认 `iot-data-consumer`

### 4. 错误处理策略
**选择**: 使用 `DefaultErrorHandler` 实现重试
**理由**: Spring Kafka 3.x 推荐方式，支持配置重试次数和退避策略
**配置**: 重试 3 次，指数退避，最终失败记录日志

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|----------|
| Kafka 消费延迟导致数据积压 | 配置合理的批量大小，监控消费 lag |
| InfluxDB 写入失败导致数据丢失 | 重试机制 + 日志记录，后续可扩展死信队列 |
| 消费者组 Rebalance 影响可用性 | 配置合理的 session.timeout 和 heartbeat.interval |
