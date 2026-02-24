## Why

Dashboard 主页面的"实时数据监控"区域需要更直观的空间可视化展示。将 3D 房屋功能集成到 dashboard 主页面，让用户在进入页面时就能直接看到传感器空间分布，提升监控效率。

## What Changes

- 在 dashboard 主页面的"实时数据监控"区域直接显示 3D 房屋视图
- 复用现有的 3D 房屋组件（HouseModel、SensorMarker 等）
- 3D 房屋视图支持基本的交互（旋转、缩放、悬停显示传感器信息）
- 点击传感器可跳转到独立的 3D 房屋页面查看完整功能
- 显示传感器状态统计（在线/离线/告警数量）

## Capabilities

### New Capabilities
- `dashboard-3d-view`: Dashboard 主页面的嵌入式 3D 房屋视图功能

### Modified Capabilities
- `dashboard`: 扩展现有 dashboard 规格以支持 3D 房屋视图集成

## Impact

- **前端代码**:
  - 修改 `src/views/dashboard/index.vue` 集成 3D 房屋组件
  - 新增 `src/views/dashboard/components/House3DMini.vue` 精简版组件
  - 复用 `src/views/dashboard/house3d/components/` 下的组件
- **依赖**: 已安装的 TresJS 依赖无需新增
- **API**: 复用现有的 `getHouseViewDevices` 和 `getDeviceShadowBatch` API
- **用户体验**: Dashboard 页面直接展示 3D 空间分布，无需额外操作
