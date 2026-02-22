# IoT Device - 设备管理模块

## 模块概述

`iot-device` 是 IoT 平台的设备管理模块，负责设备全生命周期管理、设备分组和位置管理。

## 核心功能

### 1. 设备管理 (Device)

#### 实体信息
| 字段 | 类型 | 说明 |
|------|------|------|
| deviceName | String | 设备名称 |
| deviceCode | String | 设备编码（唯一） |
| serialNumber | String | 序列号 |
| deviceTypeId | Long | 设备类型ID |
| apiKey | String | API Key（设备认证） |
| mqttUsername | String | MQTT 用户名 |
| mqttPassword | String | MQTT 密码 |
| status | String | 状态：Online/Offline/Disabled |
| groupId | Long | 设备分组ID |
| locationId | Long | 位置ID |
| lastSeenTime | LocalDateTime | 最后在线时间 |

#### API 接口
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/devices` | GET | 分页查询设备 |
| `/api/v1/devices/list` | GET | 获取所有设备 |
| `/api/v1/devices/{id}` | GET | 获取设备详情 |
| `/api/v1/devices/code/{deviceCode}` | GET | 根据编码查询 |
| `/api/v1/devices` | POST | 创建设备 |
| `/api/v1/devices` | PUT | 更新设备 |
| `/api/v1/devices/{id}` | DELETE | 删除设备 |
| `/api/v1/devices/{id}/status` | PUT | 更新设备状态 |

### 2. 设备类型管理 (DeviceType)

管理设备类型定义：
- 类型名称、编码
- 制造商、型号
- 图标配置

### 3. 设备分组管理 (DeviceGroup)

支持树形结构的设备分组：
- 分组名称、父分组
- 排序、描述

### 4. 设备位置管理 (DeviceLocation)

管理设备物理位置：
- 区域、建筑、楼层、房间
- GPS 坐标（经纬度）

### 5. 设备认证 (DeviceAuthController)

设备接入认证：
- API Key 验证
- MQTT 凭证管理

## 技术栈

- Java 17
- Spring Boot 3.2.1
- MyBatis-Plus 3.5.8
- SpringDoc OpenAPI 2.3.0
