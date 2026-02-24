## Context

当前系统设备在线状态管理存在以下问题：
1. `DeviceConnectionService` 使用内存 `ConcurrentHashMap` 存储在线设备信息，服务重启后数据丢失
2. 设备心跳超时检测依赖 MQTT 连接断开事件，而非主动定时检测
3. 缺少设备在线时长、离线时长的统计功能
4. 每次查询设备状态都需要访问数据库，性能较差

系统已有 Redis 基础设施（docker-compose 中配置），`DeviceShadowServiceImpl` 已使用 `StringRedisTemplate`。

## Goals / Non-Goals

**Goals:**
- 实现定时任务检测心跳超时设备，自动更新为离线状态
- 将设备在线状态存储到 Redis，支持快速查询
- 记录设备上线时间、离线时间、最后心跳时间
- 提供设备在线时长统计 API
- 记录设备状态变更事件（上线/离线）

**Non-Goals:**
- 不实现设备在线状态的历史数据持久化（仅保留最近一次上线/离线记录）
- 不实现设备在线状态变更的消息推送（可作为后续功能）
- 不修改前端页面展示逻辑

## Architecture

采用 Kafka 解耦的架构设计：

```
┌─────────────────┐      Kafka        ┌─────────────────┐
│   iot-gateway   │  ──────────────►  │    iot-data     │
│  (MQTT接入层)    │  device.status   │  (数据处理层)    │
│                 │                   │                 │
│ - 接收MQTT消息   │                   │ - 消费Kafka消息  │
│ - 发送状态到Kafka│                   │ - 存储到Redis    │
│                 │                   │ - 定时超时检测   │
│                 │                   │ - 提供API查询    │
└─────────────────┘                   └─────────────────┘
```

**职责分离：**
- **iot-gateway**: 只负责接收 MQTT 消息，将设备状态变更发送到 Kafka
- **iot-data**: 消费 Kafka 消息，处理 Redis 存储、定时检测、API 查询

## Decisions

### 1. Redis 数据结构设计

**决定**: 使用 Hash 结构存储设备在线状态

```
Key: device:online:{deviceCode}
Fields:
  - status: "online" | "offline"
  - onlineTime: 上线时间戳（毫秒）
  - offlineTime: 离线时间戳（毫秒）
  - lastHeartbeat: 最后心跳时间戳（毫秒）
  - onlineDuration: 累计在线时长（秒）
```

**理由**: 
- Hash 结构支持部分字段更新，避免全量覆盖
- 便于扩展新字段
- 查询效率高

### 2. Kafka 消息格式

**决定**: 使用 JSON 格式的设备状态消息

```json
{
  "deviceCode": "device-001",
  "status": "online",
  "reason": "heartbeat",
  "timestamp": 1700000000000
}
```

**reason 字段值：**
- `connect`: 设备首次连接
- `heartbeat`: 心跳更新
- `disconnect`: 设备断开连接
- `timeout`: 超时离线

### 3. 定时任务实现方式

**决定**: 使用 Spring `@Scheduled` 注解实现定时任务（在 iot-data 中）

```java
@Scheduled(fixedRateString = "${device.heartbeat.check-interval:30s}")
public void checkDeviceOnlineStatus() {
    // 检查心跳超时设备
}
```

**理由**:
- Spring Boot 内置支持，无需额外依赖
- 配置简单，易于维护
- 满足当前需求

### 4. 心跳超时配置

**决定**: 超时时间可配置，默认 60 秒（在 iot-data 中配置）

```yaml
device:
  heartbeat:
    timeout: 60s  # 心跳超时时间
    check-interval: 30s  # 检查间隔
```

### 5. 在线时长统计策略

**决定**: 实时计算 + Redis 缓存

- 设备上线时记录 `onlineTime`
- 设备离线时计算本次在线时长，累加到 `onlineDuration`
- 查询时：如果设备在线，实时计算当前在线时长 = `onlineDuration + (now - onlineTime)`

### 6. 状态变更事件存储

**决定**: 使用 Redis List 存储最近的状态变更事件

```
Key: device:status:events:{deviceCode}
Value: List<StatusEvent>
```

保留最近 100 条事件。

## Risks / Trade-offs

### Risk 1: 定时任务单点问题
**风险**: 如果 iot-data 服务多实例部署，定时任务会重复执行
**缓解**: 使用 Redis 分布式锁，确保同一时刻只有一个实例执行检查任务

### Risk 2: Redis 数据一致性
**风险**: Redis 数据与数据库不一致
**缓解**: 
- 设备上线/离线状态以 Redis 为准
- 定时任务检查时以 Redis 中的心跳时间为准

### Risk 3: Kafka 消息丢失
**风险**: Kafka 消息丢失导致状态不同步
**缓解**: 
- 使用 Kafka 的 ack 机制确保消息可靠传递
- 可通过定时任务补偿机制检测异常状态

## Migration Plan

### 部署步骤
1. 部署新代码，iot-data 定时任务默认启用
2. 现有在线设备会在下次心跳时自动同步到 Redis
3. 离线设备会在首次超时检查时更新状态

### 回滚策略
1. 回滚代码到之前版本
2. Redis 数据不影响旧版本运行
3. 可手动清理 Redis 中的设备状态数据
