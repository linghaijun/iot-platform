# Proposal: Multi-Instance Simulator

## Why

当前模拟器是单实例架构，同一时间只能运行一个配置。用户需要能够同时运行多个模拟器配置，每个配置独立启动、停止和管理。此外，当前存在限制"Cannot load config while simulator is running"，阻止用户在模拟器运行时加载其他配置，这严重影响了用户体验。

## What Changes

- **BREAKING**: 重构模拟器架构，从单实例改为多实例架构
- 每个配置对应一个独立的模拟器实例，可以独立启动、停止、暂停、恢复
- 移除"Cannot load config while simulator is running"限制，允许随时加载任何配置
- API 接口增加 `configId` 参数，支持按配置操作模拟器
- 前端界面重构，配置列表中每个配置显示独立状态和控制按钮
- 支持同时运行多个模拟器实例

## Capabilities

### New Capabilities
- `simulator-multi-instance`: 多实例模拟器管理，支持同时运行多个配置，每个配置独立控制

### Modified Capabilities
- `data-simulator`: 修改模拟器控制逻辑，从单实例改为多实例架构，API 接口增加 configId 参数

## Impact

### 后端影响
- `SimulatorControlService`: 完全重构，支持多实例管理
- `SimulatorController`: API 接口增加 configId 参数
- 新增 `SimulatorInstance`: 模拟器实例实体类
- 新增 `SimulatorInstanceManager`: 实例管理器
- `MqttDataPublisher`: 增加支持外部 ValueGenerator 的方法
- `SimulatorConfigServiceImpl`: 增加 updateConfig 方法

### 前端影响
- `simulator/index.vue`: 界面重构，配置列表显示独立状态和控制按钮
- `api/simulator.ts`: API 接口增加 configId 参数

### API 变更
| 接口 | 变更 |
|------|------|
| POST /api/v1/simulator/start | 增加 configId 参数 |
| POST /api/v1/simulator/stop | 增加 configId 参数 |
| POST /api/v1/simulator/pause | 增加 configId 参数 |
| POST /api/v1/simulator/resume | 增加 configId 参数 |
| GET /api/v1/simulator/status | 增加 configId 可选参数，不传时返回所有实例状态 |
| POST /api/v1/simulator/device/offline | 增加 configId 参数 |
| POST /api/v1/simulator/device/online | 增加 configId 参数 |
| POST /api/v1/simulator/device/alert | 增加 configId 参数 |
| POST /api/v1/simulator/configure | 增加 configId 参数（保存时自动关联） |
