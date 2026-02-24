## Why

当前 3D 房屋监控视图功能基础，传感器视觉表现单一，交互体验不够流畅。需要增强传感器状态可视化、类型区分、交互方式以及房屋空间布局，提升用户对 IoT 设备状态的直观感知能力。

## What Changes

1. **传感器状态颜色增强** - 在传感器底座和 LED 灯上更明显地展示在线/离线/告警状态颜色
2. **传感器类型图标** - 根据设备类型（温度、湿度、门窗、烟雾等）展示不同的 3D 图标形状
3. **鼠标悬停信息卡片** - 鼠标悬停在传感器上时显示测点数据预览卡片，无需点击
4. **房屋空间扩大与区域划分** - 增大默认房屋尺寸，按家庭空间划分客厅、卧室、厨房、卫生间等区域
5. **静默数据刷新** - 移除刷新时的 loading 动画，后台静默更新数据

## Capabilities

### New Capabilities
- `sensor-type-icons`: 根据设备类型展示不同 3D 图标（温度计、湿度计、门窗传感器、烟雾探测器等）
- `sensor-hover-card`: 鼠标悬停显示传感器测点数据预览卡片
- `house-zone-layout`: 房屋空间区域划分（客厅、卧室、厨房、卫生间等），带区域标签

### Modified Capabilities
- `device-management`: 扩展 HouseViewDevice 接口，增加 deviceType 和 deviceTypeId 字段用于类型图标展示
- `dashboard`: 3D 房屋视图数据静默刷新，移除 loading 状态显示

## Impact

- **前端代码**:
  - `SensorMarker.vue` - 增加 3D 图标类型渲染逻辑
  - `SensorPopup.vue` - 新增悬停卡片组件
  - `HouseModel.vue` - 扩大房屋尺寸，增加区域划分
  - `index.vue` - 修改数据刷新逻辑，增加悬停交互
- **API 接口**:
  - `/v1/devices/house-view` 返回数据需包含 deviceType/deviceTypeId 字段
- **后端代码**:
  - DeviceHouseViewDTO 增加设备类型相关字段
