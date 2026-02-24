## Why

当前设备在线状态管理存在以下问题：
1. 设备在线状态仅存储在内存中（ConcurrentHashMap），服务重启后丢失
2. 没有定时任务检测设备心跳超时，设备离线检测不可靠
3. 缺少在线时长、离线时长的统计功能
4. 无法快速查询设备在线状态（每次都需要查询数据库）

需要实现定时任务来检测设备超时离线，并将在线状态同步到 Redis 以提高查询效率和可靠性。

## What Changes

- 新增设备在线状态定时检测任务，定期检查心跳超时设备并更新为离线状态
- 将设备在线状态存储到 Redis，包括在线时间、离线时间、最后心跳时间
- 新增设备在线时长统计功能
- 新增设备状态变更事件记录（上线/离线事件）
- 修改现有 `DeviceConnectionService`，将状态同步到 Redis

## Capabilities

### New Capabilities
- `device-online-status-scheduler`: 设备在线状态定时检测和 Redis 存储功能

### Modified Capabilities
- `device-management`: 扩展设备在线状态管理需求，增加定时检测和 Redis 存储要求

## Impact

- **iot-gateway**: 修改 `DeviceConnectionService`，新增定时任务 `DeviceOnlineStatusScheduler`
- **iot-common**: 新增 Redis key 常量定义
- **iot-device**: 新增设备在线时长统计接口
- **Redis**: 新增设备在线状态相关的 key 结构
- **API**: 新增设备在线时长查询接口
