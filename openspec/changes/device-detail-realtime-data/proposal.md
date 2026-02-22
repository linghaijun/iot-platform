## Why

当前设备详情页的遥测数据展示是硬编码查询特定测点，无法动态展示该设备配置的所有测点的实时数据。用户需要在设备详情页直观地看到该设备所有测点的当前值，以便快速了解设备整体状态。

## What Changes

- 新增设备测点配置查询API，获取设备关联的所有测点信息
- 新增设备影子批量查询API，一次性获取设备所有测点的实时数据
- 修改设备详情页，在基本信息Tab顶部展示所有测点的实时数据卡片
- 支持实时数据自动刷新（可配置刷新间隔）

## Capabilities

### New Capabilities
- `device-point-realtime`: 设备测点实时数据展示能力，包括获取设备测点配置、批量获取测点实时值、前端实时数据卡片展示

### Modified Capabilities
- `device-detail`: 设备详情页需要增加测点实时数据展示区域

## Impact

- **后端**：
  - iot-gateway: 新增设备测点配置查询API、设备影子批量查询API
  - 可能需要调用 iot-device 服务获取测点配置
  - 可能需要调用 iot-shadow 服务获取实时数据

- **前端**：
  - `frontend/iot-web/src/views/devices/detail.vue`: 增加测点实时数据展示区域
  - `frontend/iot-web/src/api/device.ts`: 新增测点配置查询API
  - `frontend/iot-web/src/api/telemetry.ts`: 新增批量获取实时数据API

- **依赖**：
  - 依赖现有的 device-point-config（测点配置）
  - 依赖现有的 device-shadow（设备影子）
