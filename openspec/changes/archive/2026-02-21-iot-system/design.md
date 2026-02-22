## Context

本项目旨在构建一套完整的物联网系统，用于设备数据采集、实时存储、可视化监控和告警管理。当前项目为全新启动，无历史包袱，可从零设计最优架构。

### 系统边界
- **数据采集层**: 物联网网关 (MQTT/TCP/UDP/HTTP/WebSocket)
- **数据存储层**: MySQL (配置/元数据) + InfluxDB (时序数据) + Kafka (消息流转)
- **业务服务层**: Spring Boot 微服务模块
- **前端应用层**: Vue 3 单页应用

### 技术栈
| 层级 | 技术选型 |
|------|----------|
| 后端框架 | Spring Boot 3.x |
| ORM | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0, InfluxDB 2.x |
| 消息队列 | Kafka 3.x |
| MQTT Broker | EMQX / Mosquitto |
| 前端框架 | Vue 3 + Vite |
| UI 设计 | frontend design / shadcn/ui |
| API 网关 | Spring Cloud Gateway |

## Goals / Non-Goals

**Goals:**
- 实现可扩展的物联网网关，支持 MQTT 协议，未来可扩展 TCP/UDP/HTTP/WebSocket
- 实时数据写入 InfluxDB，延迟 < 100ms
- 灵活的测点配置系统，按设备类型管理数据点
- 完整的监控告警引擎，支持阈值、趋势、复合告警
- 数据可视化 Dashboard，支持实时图表
- 模拟数据工具，便于开发和测试
- 模块化的后端架构，高内聚低耦合
- RBAC 权限管理
- API 网关统一入口

**Non-Goals:**
- 不实现设备远程控制（OTA/远程命令）
- 不实现复杂的规则引擎（预留接口）
- 不实现复杂的流计算（时序数据聚合可在 InfluxDB 层完成）
- 暂不涉及设备固件升级
- 暂不考虑多租户架构

## Decisions

### Decision 1: 网关架构选择 - 嵌入式 vs 独立部署

**选择**: 嵌入式网关（Gateway 作为 Spring Boot 模块）

**理由**:
- 统一部署、运维简单
- 与业务服务共享配置中心
- 减少网络跳数，降低延迟
- 未来可通过插件机制扩展协议

**备选**: EMQX Cloud / Mosquitto 独立部署 → 暂不采用，增加运维复杂度

### Decision 2: 测点配置设计 - 设备类型 vs 设备实例

**选择**: 按设备类型配置测点，设备实例继承

**理由**:
- 减少配置工作量，同类型设备共享测点模板
- 设备实例可覆盖特定配置，灵活性
- 支持测点版本管理

**数据模型**:
```
DeviceType (设备类型)
  └── DeviceTypePoint (类型测点配置)
        └── PointConfig (测点详情: 名称、标识符、数据类型、单位、读写权限)
Device (设备实例)
  └── DevicePoint (实例测点，覆盖类型配置)
```

### Decision 3: 数据存储架构

**选择**: MySQL + InfluxDB 双写

**理由**:
- InfluxDB: 时序数据写入性能高，查询高效，支持 Downsample
- MySQL: 配置数据、告警规则、设备台账需要事务和复杂查询
- Kafka: 异步解耦，削峰填谷

**数据流**:
```
设备 → MQTT Gateway → Kafka (iot.raw) → InfluxDB Writer → InfluxDB
                      → Data Processor → 告警判断 → 告警服务
                      → Data Forward → 第三方系统
```

### Decision 4: 告警引擎设计

**选择**: 推拉结合 + 事件驱动

**理由**:
- 阈值告警: 数据写入时实时计算（推）
- 趋势告警: 定时任务拉取分析
- 事件驱动: 告警状态变化触发通知

**告警类型**:
- 阈值告警: 值超过/低于阈值
- 趋势告警: 变化率异常
- 离线告警: 设备心跳超时
- 复合告警: 多条件组合

### Decision 5: 前端架构

**选择**: Vue 3 + Vite + Pinia + Vue Router

**理由**:
- Vue 3 Composition API 更灵活的组件逻辑复用
- Vite 快速热更新
- Pinia 轻量级状态管理
- shadcn/ui 现代化 UI 组件库

**目录结构**:
```
frontend/
├── components/     # 通用组件
├── views/         # 页面视图
├── stores/        # Pinia 状态
├── api/           # API 接口
├── utils/         # 工具函数
└── router/        # 路由配置
```

### Decision 6: 后端模块划分

**选择**: 按业务领域划分 Maven模块

```
backend/
├── iot-parent 多/           # 父 POM
├── iot-common/           # 公共模块 (工具类、常量、异常)
├── iot-api/              # API 网关
├── iot-gateway/          # 物联网网关 (MQTT/协议适配)
├── iot-device/           # 设备管理服务
├── iot-data/             # 数据服务 (写入/查询)
├── iot-point/            # 测点配置服务
├── iot-alert/            # 告警服务
├── iot-report/           # 报表服务
├── iot-forward/         # 数据转发服务
├── iot-auth/             # 认证授权服务
├── iot-audit/            # 审计日志服务
├── iot-config/           # 配置中心服务
└── iot-simulator/        # 模拟数据工具
```

### Decision 7: 权限设计 - RBAC

**选择**: 基于角色的访问控制

**模型**:
```
User (用户)
  └── Role (角色)
        └── Permission (权限)
              └── Resource (资源) + Action (操作)
```

**内置角色**:
- 超级管理员: 所有权限
- 设备管理员: 设备管理、测点配置
- 运维人员: 监控、告警
- 访客: 只读 Dashboard

## Risks / Trade-offs

### Risk 1: 高并发写入性能
**风险**: 万级设备高频写入可能成为瓶颈
**缓解**:
- InfluxDB 支持批量写入
- Kafka 削峰填谷
- 读写分离
- 考虑分库分表 (按时间/设备ID)

### Risk 2: 告警漏报/误报
**风险**: 阈值设置不当导致告警风暴
**缓解**:
- 告警聚合、收敛
- 告警升级机制
- 告警历史分析

### Risk 3: 协议扩展复杂度
**风险**: 未来扩展其他协议需要较大改动
**缓解**:
- 抽象协议适配器接口
- 设计良好的插件机制
- 先实现 MQTT，再逐步扩展

### Risk 4: 前端复杂度
**风险**: 大量页面和组件，维护困难
**缓解**:
- 组件库统一 (shadcn/ui)
- 目录结构清晰
- TypeScript 严格类型
- 统一状态管理

## Migration Plan

本项目为全新启动，无历史数据迁移。

**部署顺序**:
1. 基础设施: MySQL, InfluxDB, Kafka, MQTT Broker
2. 公共模块: iot-common
3. 核心服务: iot-device, iot-point, iot-data
4. 网关: iot-gateway
5. 增值服务: iot-alert, iot-report, iot-forward
6. 支撑服务: iot-auth, iot-api, iot-audit, iot-config
7. 前端: 各模块页面
8. 工具: iot-simulator

## Open Questions

1. **MQTT Broker 选择**: EMQX (功能丰富) vs Mosquitto (轻量) - 需要根据并发量决定
2. **时序数据保留策略**: 数据保留 30天/90天/1年? 需要根据业务需求
3. **是否需要支持 MQTT QoS 2?**: 涉及消息确认机制，增加复杂度
4. **前端 UI 风格**: 深色主题 vs 浅色主题?
5. **设备数量级**: 千级/万级/十万级? 影响架构选择

这些问题可在后续迭代中逐步明确。
