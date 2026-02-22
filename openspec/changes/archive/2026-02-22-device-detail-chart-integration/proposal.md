## Why

设备详情页面的遥测数据标签页目前只显示简单的数值卡片和占位符，缺乏直观的数据可视化能力。用户无法直观地查看测点的历史趋势变化，也无法根据不同测点的特性选择合适的聚合方式（如累计求和、最大值、最小值等）。对于字符串类型的测点数据，当前没有合适的展示方式。

## What Changes

- 在设备详情页面的遥测数据标签页集成 ECharts 图表库
- 为数值类型测点（integer、float）提供时序折线图展示
- 支持用户为每个测点单独配置聚合方式（平均值、累计求和、最小值、最大值）
- 默认聚合方式为平均值（mean）
- 为字符串类型测点提供表格展示，每个字符串测点对应一个独立的 Tab
- 支持 1小时、6小时、24小时、7天的时间范围切换
- 后端 API 支持按测点指定不同的聚合方式

## Capabilities

### New Capabilities

- `point-chart-config`: 测点图表配置能力，支持为每个测点配置聚合方式（mean/sum/min/max），配置持久化存储

### Modified Capabilities

- `dashboard`: 扩展仪表盘规格，增加设备详情页面的图表展示需求，支持数值测点的时序图表和字符串测点的表格展示

## Impact

- **前端**: 
  - 需要安装 ECharts 依赖
  - 修改 `detail.vue` 遥测数据标签页
  - 新增测点图表组件和字符串数据表格组件
  - 新增测点聚合配置 UI

- **后端**:
  - 扩展 TelemetryController 聚合查询 API，支持按测点指定不同聚合方式
  - 新增测点图表配置存储（可复用 device_point 表扩展字段或新建配置表）

- **API**:
  - 扩展 `GET /v1/telemetry/aggregate` 接口，支持传入每个测点的聚合方式
  - 新增 `GET /v1/device-points/{deviceId}/chart-config` 获取测点图表配置
  - 新增 `PUT /v1/device-points/{pointId}/chart-config` 更新测点图表配置
