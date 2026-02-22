## Context

前端数据模拟器需要获取设备类型的点位配置。目前接口在 iot-point 模块，但设备类型点位与设备类型紧密相关，应该归属 iot-device 模块。

## Goals / Non-Goals

**Goals:**
- 在 iot-device 模块实现设备类型点位配置接口
- 保持与现有 iot-point 模块接口兼容

**Non-Goals:**
- 不删除 iot-point 模块中的现有接口（保持兼容）
- 不修改前端代码

## Decisions

### 1. 模块归属
将 DeviceTypePoint 相关接口放在 iot-device 模块，因为：
- 设备类型点位与设备类型紧密相关
- 减少服务间调用依赖
- 符合领域驱动设计原则

### 2. API 路径
保持 `/api/v1/device-type-points/**` 路径不变，仅修改 API Gateway 路由指向。

### 3. 数据库表
使用现有 `device_type_point` 表，无需新建。

## Risks / Trade-offs

- **重复代码**：iot-point 和 iot-device 模块可能存在重复 → 后续可考虑统一
- **数据一致性**：两个模块访问同一张表 → 使用相同的数据源配置
