# Design: Multi-Instance Simulator

## Context

当前模拟器采用单实例架构，核心组件包括：
- `SimulatorControlService`: 单例服务，管理一个模拟器实例
- `DeviceManagerService`: 管理模拟设备
- `MqttDataPublisher`: 发布 MQTT 数据
- `ValueGenerator`: 生成模拟数值

当前架构限制：
1. 使用 `AtomicReference<SimulatorConfig>` 存储单一配置
2. 启动/停止操作没有 configId 参数
3. 加载配置时检查 `isRunning()`，运行中无法加载其他配置

## Goals / Non-Goals

**Goals:**
- 支持同时运行多个模拟器实例
- 每个配置独立启动、停止、暂停、恢复
- 移除运行时加载配置的限制
- API 向后兼容（configId 可选参数）

**Non-Goals:**
- 不修改 MQTT 发布机制
- 不修改数值生成算法
- 不修改配置持久化逻辑

## Decisions

### Decision 1: 实例隔离策略

**选择**: 每个配置对应一个独立的 `SimulatorInstance` 对象

**理由**:
- 每个实例拥有独立的设备列表、调度器、状态
- 实例之间完全隔离，互不影响
- 便于扩展和管理

**替代方案**:
- 共享调度器，不同任务队列：复杂度高，隔离性差
- 进程级隔离：资源消耗大，通信复杂

### Decision 2: 实例管理架构

**选择**: 新增 `SimulatorInstanceManager` 管理所有实例

**理由**:
- 集中管理实例生命周期
- 提供 `ConcurrentHashMap<Long, SimulatorInstance>` 存储
- 线程安全，支持并发访问

### Decision 3: API 设计

**选择**: 所有控制接口增加 `configId` 必填参数

**理由**:
- 明确操作目标实例
- 避免歧义
- 便于错误处理

**API 变更**:
```
POST /api/v1/simulator/start?configId=1
POST /api/v1/simulator/stop?configId=1
POST /api/v1/simulator/pause?configId=1
POST /api/v1/simulator/resume?configId=1
GET /api/v1/simulator/status?configId=1  // 可选，不传返回所有
```

### Decision 4: ValueGenerator 隔离

**选择**: 每个实例拥有独立的 `ValueGenerator`

**理由**:
- 保持数值生成的连续性
- 避免不同实例之间的相位干扰
- 在 `SimulatorControlService` 中维护 `Map<Long, ValueGenerator>`

## Risks / Trade-offs

### Risk 1: 资源消耗
- **风险**: 多实例同时运行可能消耗大量线程和内存
- **缓解**: 设置最大实例数限制（建议 10 个），监控资源使用

### Risk 2: MQTT 连接压力
- **风险**: 多实例同时发布数据可能造成 MQTT 消息堆积
- **缓解**: 复用单一 MQTT 连接，消息队列缓冲

### Risk 3: 状态一致性
- **风险**: 实例状态与数据库配置可能不同步
- **缓解**: 删除配置时自动停止并移除实例

## Migration Plan

### Phase 1: 后端重构
1. 创建 `SimulatorInstance` 实体类
2. 创建 `SimulatorInstanceManager` 管理器
3. 重构 `SimulatorControlService`
4. 更新 `SimulatorController` API
5. 更新 `MqttDataPublisher` 支持外部 ValueGenerator

### Phase 2: 前端适配
1. 更新 API 接口定义
2. 重构模拟器页面，配置列表显示独立控制

### Rollback Strategy
- 保留原有单实例代码路径
- 通过配置开关切换新旧实现
