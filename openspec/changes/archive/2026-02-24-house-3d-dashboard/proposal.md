## Why

当前Dashboard的实时数据监控以传统图表和列表形式展示，缺乏空间感知能力，用户难以直观理解传感器在物理空间中的分布和数据关系。通过引入3D房屋布局可视化，用户可以在三维空间中直观查看传感器的位置分布，并实时监控各测点数据，提升物联网监控的沉浸感和决策效率。

## What Changes

- 新增3D房屋布局视图，支持房屋模型的可视化展示
- 支持传感器在3D空间中的位置配置（x, y, z坐标）
- 支持传感器测点的实时数据展示配置（可选择显示哪些测点）
- 3D视图支持全屏最大化展示
- 传感器在3D视图中以图标形式展示，点击可查看详细数据
- 实时数据通过WebSocket推送更新

## Capabilities

### New Capabilities

- `house-3d-layout`: 3D房屋布局可视化能力，包括房屋模型渲染、传感器位置展示、交互操作
- `sensor-position-config`: 传感器位置配置能力，支持在3D空间中设置和调整传感器位置
- `sensor-display-config`: 传感器测点展示配置能力，支持配置需要展示的测点数据

### Modified Capabilities

无现有能力需要修改。

## Impact

### 前端影响
- 需要引入Three.js或TresJS（Vue 3的Three.js封装）作为3D渲染引擎
- 新增3D房屋布局页面组件
- 新增传感器位置配置组件
- 新增测点展示配置组件
- 需要扩展传感器数据模型以支持位置信息

### 后端影响
- Device实体需要扩展位置字段（positionX, positionY, positionZ）
- DevicePoint实体需要扩展展示配置字段
- 可能需要新增API端点支持位置和展示配置的CRUD

### 数据库影响
- device表需要新增位置相关字段
- device_point表需要新增展示配置字段

### 依赖影响
- 新增Three.js或TresJS依赖
- 可能需要3D模型资源（房屋模型）
