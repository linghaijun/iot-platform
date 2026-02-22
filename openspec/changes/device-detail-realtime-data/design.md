## Context

当前系统架构：
- **iot-device**: 管理设备和设备类型
- **iot-point**: 管理设备测点配置，已有 `GET /api/v1/device-points/device/{deviceId}` 获取设备测点列表
- **iot-data**: 管理设备影子，已有 `GET /api/v1/device-shadow/{deviceId}` 获取设备影子数据
- **iot-gateway**: API网关

当前设备详情页 (`detail.vue`) 的遥测数据展示是硬编码查询特定测点（temperature, humidity, voltage），无法动态展示设备配置的所有测点。

## Goals / Non-Goals

**Goals:**
- 在设备详情页基本信息Tab顶部展示该设备所有测点的实时数据卡片
- 数据来源：设备测点配置 + 设备影子实时值
- 支持自动刷新（可配置刷新间隔，默认30秒）

**Non-Goals:**
- 不修改遥测数据Tab的历史数据查询功能
- 不实现WebSocket实时推送（后续可扩展）
- 不实现测点数据的编辑功能

## Decisions

### 1. API设计：复用现有API vs 新增聚合API

**决策**: 复用现有API，前端并行调用

**理由**:
- 现有API已满足需求：
  - `GET /api/v1/device-points/device/{deviceId}` - 获取测点配置
  - `GET /api/v1/device-shadow/{deviceId}` - 获取实时值
- 减少后端改动，降低风险
- 两个API响应都很快，并行调用性能可接受
- 前端可独立缓存两个数据源

**备选方案**: 新增聚合API `/api/v1/devices/{deviceId}/realtime-data`
- 优点：单次请求，减少网络开销
- 缺点：需要修改多个服务，增加维护成本

### 2. 数据合并策略

**决策**: 前端合并数据

**理由**:
- 测点配置包含：pointIdentifier, pointName, unit, dataType
- 设备影子包含：{ pointIdentifier: value } 的键值对
- 前端合并逻辑简单，易于调试

### 3. 刷新策略

**决策**: 定时轮询，默认30秒间隔

**理由**:
- 实现简单，无需后端改动
- 对于IoT场景，30秒刷新间隔足够
- 后续可扩展为WebSocket推送

**备选方案**: WebSocket实时推送
- 优点：实时性更好
- 缺点：需要后端大量改动，当前需求不紧急

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|----------|
| 设备测点数量过多导致页面性能问题 | 限制最大显示数量，超出时显示"查看更多" |
| 设备影子数据为空 | 显示默认值或"-"，不影响其他测点展示 |
| 网络请求失败 | 显示错误提示，提供手动刷新按钮 |

## Migration Plan

无需迁移，纯新增功能。

## Open Questions

无
