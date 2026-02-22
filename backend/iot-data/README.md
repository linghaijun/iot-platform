# IoT Data - 数据服务模块

## 模块概述

`iot-data` 是 IoT 平台的数据服务模块，负责遥测数据的存储、查询和设备影子管理。

## 核心功能

### 1. 遥测数据管理 (TelemetryController)

#### 数据写入
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/telemetry` | POST | 写入单条遥测数据 |
| `/api/v1/telemetry/batch` | POST | 批量写入遥测数据 |

#### 数据查询
| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/v1/telemetry/latest` | GET | 查询测点最新值 |
| `/api/v1/telemetry/history` | GET | 查询历史数据 |
| `/api/v1/telemetry/aggregate` | GET | 查询聚合数据（mean/max/min等） |

#### 数据模型 (TelemetryData)
| 字段 | 类型 | 说明 |
|------|------|------|
| deviceId | String | 设备ID |
| pointId | String | 测点标识符 |
| value | Object | 数据值 |
| quality | String | 数据质量：good/bad/uncertain |
| timestamp | Long | 时间戳 |

### 2. InfluxDB 时序数据库服务 (InfluxDBService)

#### 存储配置
- Bucket: `telemetry`
- Measurements: `sensor`、`gps`、`energy`

#### 核心功能
- **写入数据**：单条/批量写入遥测数据
- **查询最新值**：获取指定测点的最新数据
- **历史数据查询**：按时间范围查询原始数据
- **聚合查询**：支持 mean、max、min、sum 等聚合函数

### 3. 设备影子服务 (DeviceShadow)

#### 实体信息
| 字段 | 类型 | 说明 |
|------|------|------|
| deviceId | Long | 设备ID |
| shadowData | String | 影子数据（JSON格式） |
| updateTime | LocalDateTime | 更新时间 |

#### 功能说明
设备影子是设备的虚拟副本，存储设备的期望状态和实际状态：
- 支持设备离线时的状态同步
- 记录设备最后一次上报的所有测点值
- 支持期望状态配置（设备上线后同步）

### 4. InfluxDB 配置 (InfluxDBConfig)

- 连接参数配置
- Bucket 管理
- 写入策略配置

## 技术栈

- Java 17
- Spring Boot 3.2.1
- InfluxDB Client Java 7.0.0
- MyBatis-Plus 3.5.8（设备影子）
