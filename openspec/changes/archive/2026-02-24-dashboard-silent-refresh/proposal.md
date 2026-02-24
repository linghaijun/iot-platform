## Why

Dashboard 页面在自动刷新数据时会显示全屏 loading 遮罩，导致页面闪烁，影响用户体验。需要实现后台静默更新功能，在不干扰用户的情况下自动刷新数据。

## What Changes

- 修改 `fetchDashboardData` 函数，增加 `silent` 参数支持静默刷新模式
- 静默模式下不显示 loading 遮罩，不弹出错误提示
- 自动刷新定时器使用静默模式调用
- 静默刷新时同步更新饼图数据

## Capabilities

### New Capabilities

无新增能力

### Modified Capabilities

- `dashboard`: 修改数据刷新行为，支持静默更新模式

## Impact

- **前端代码**: `frontend/iot-web/src/views/dashboard/index.vue`
- **用户体验**: 自动刷新时无页面闪烁，数据平滑更新
- **错误处理**: 静默模式下错误不弹窗提示，仅记录日志
