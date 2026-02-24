## Why

当前系统中，所有数值型测点数据在前端显示时都硬编码保留2位小数（使用 `toFixed(2)`），无法根据不同测点的实际精度需求灵活配置。不同类型的传感器对数据精度的要求不同，例如温度可能需要1位小数，压力可能需要3位小数，开关量则不需要小数。缺乏精度配置导致数据显示不够精确或产生不必要的精度冗余。

## What Changes

- **数据库层**：为 `device_type_point` 和 `device_point` 表添加 `precision` 字段，用于存储小数位数
- **后端层**：更新实体类、DTO 和 API 响应，返回测点精度信息
- **前端层**：创建统一的数值格式化工具函数，根据测点精度动态格式化显示

## Capabilities

### New Capabilities
- `data-precision-formatting`: 基于测点配置的精度进行数值格式化显示的能力

### Modified Capabilities
- `device-point-config`: 修改测点配置规范，增加精度字段的配置和管理

## Impact

### 后端影响
- 数据库迁移脚本：添加 `precision` 字段到 `device_type_point` 和 `device_point` 表
- 实体类：`DeviceTypePoint.java`、`DevicePoint.java` 添加 precision 属性
- DTO 类：相关 DTO 添加 precision 字段
- API 响应：测点相关 API 返回精度信息

### 前端影响
- 工具函数：创建 `formatValueByPrecision` 统一格式化函数
- 组件更新：
  - `PointRealtimeCard.vue` - 实时数据卡片
  - `SensorHoverCard.vue` - 传感器悬浮卡片
  - `SensorPopup.vue` - 传感器弹窗
  - `StringDataTable.vue` - 字符串数据表格（数值类型）
  - `dashboard/index.vue` - 仪表盘页面
  - 其他显示测点数据的组件

### 数据迁移
- 现有测点数据默认精度设为 2（保持向后兼容）
