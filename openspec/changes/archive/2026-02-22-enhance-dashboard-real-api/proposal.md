# Dashboard真实数据接口集成

## Why

当前dashboard页面使用硬编码的模拟数据，无法展示真实的设备状态、遥测数据和告警信息。需要集成后端真实API接口，使dashboard能够实时展示IoT系统的真实运行状态，为用户提供准确的设备监控和数据分析能力。

## What Changes

- 创建前端API服务模块，封装设备、遥测、告警等接口调用
- 修改dashboard主页面，使用真实API获取设备统计数据（设备总数、在线设备、告警数量、数据采集量）
- 集成真实遥测数据接口，展示实时数据监控图表
- 集成真实设备状态数据，展示设备状态分布饼图
- 集成真实告警接口，展示最新告警列表
- 集成真实设备接口，展示在线设备列表
- 修改设备地图页面，使用真实设备位置数据
- 添加数据刷新机制，支持定时更新和手动刷新
- 添加加载状态和错误处理

## Capabilities

### New Capabilities

- `dashboard-api-integration`: Dashboard前端API集成服务，封装设备、遥测、告警等接口调用

### Modified Capabilities

- `dashboard`: 修改dashboard能力需求，增加真实数据接口集成要求

## Impact

**前端代码影响：**
- `/frontend/iot-web/src/api/` - 新增API服务模块
- `/frontend/iot-web/src/views/dashboard/index.vue` - 修改为使用真实API
- `/frontend/iot-web/src/views/dashboard/map.vue` - 修改为使用真实API

**后端API依赖：**
- `/api/v1/devices` - 设备管理接口
- `/api/v1/telemetry` - 遥测数据接口
- `/api/v1/alerts` - 告警接口（需要确认是否存在）

**数据流：**
- Dashboard前端 -> API Gateway -> iot-device服务（设备数据）
- Dashboard前端 -> API Gateway -> iot-data服务（遥测数据）
- Dashboard前端 -> API Gateway -> iot-alert服务（告警数据）
