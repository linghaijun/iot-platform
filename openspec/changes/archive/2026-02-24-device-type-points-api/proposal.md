## Why

前端数据模拟器需要调用 `/api/v1/device-type-points/device-type/{id}` 接口获取设备类型的点位配置。目前该接口在 iot-point 模块中，但设备类型点位配置与设备类型紧密相关，应该归属于 iot-device 模块管理，减少服务间依赖。

## What Changes

- 在 iot-device 模块新增 DeviceTypePointController
- 新增 DeviceTypePoint 实体和 Service
- 新增数据库表 device_type_point（如果不存在）
- API Gateway 路由配置指向 iot-device 服务

## Capabilities

### New Capabilities

无新增 capability（接口功能已存在，只是迁移到正确的模块）

### Modified Capabilities

- `device-management`: 新增设备类型点位配置管理接口

## Impact

- **后端代码**：
  - `backend/iot-device/src/main/java/com/iot/device/controller/DeviceTypePointController.java` - 新增
  - `backend/iot-device/src/main/java/com/iot/device/entity/DeviceTypePoint.java` - 新增
  - `backend/iot-device/src/main/java/com/iot/device/service/DeviceTypePointService.java` - 新增
  - `backend/iot-device/src/main/java/com/iot/device/mapper/DeviceTypePointMapper.java` - 新增
- **API Gateway**：路由配置 `/api/v1/device-type-points/**` 指向 iot-device (端口 8081)
