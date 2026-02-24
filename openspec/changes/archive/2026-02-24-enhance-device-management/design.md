# 设备管理功能完善 - 设计文档

## 架构设计

### 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (Vue 3)                          │
├─────────────────────────────────────────────────────────────┤
│  views/devices/          │  api/device.ts                   │
│  ├── index.vue           │  ├── Device API                  │
│  ├── detail.vue          │  ├── DeviceGroup API             │
│  ├── groups.vue          │  └── DeviceType API              │
│  └── types.vue           │                                   │
├─────────────────────────────────────────────────────────────┤
│                     utils/request.ts                        │
│                     (Axios HTTP Client)                     │
└───────────────────────────┬─────────────────────────────────┘
                            │ HTTP/REST
┌───────────────────────────▼─────────────────────────────────┐
│                    API Gateway (8080)                       │
└───────────────────────────┬─────────────────────────────────┘
                            │
┌───────────────────────────▼─────────────────────────────────┐
│                  iot-device Service (8082)                  │
├─────────────────────────────────────────────────────────────┤
│  DeviceController         │  DeviceService                  │
│  DeviceGroupController    │  DeviceGroupService             │
│  DeviceTypeController     │  DeviceTypeService              │
└─────────────────────────────────────────────────────────────┘
```

## 数据模型

### Device (设备)

```typescript
interface Device {
  id: number
  deviceName: string
  deviceCode: string
  serialNumber?: string
  deviceTypeId?: number
  apiKey?: string
  status: 'Online' | 'Offline' | 'Disabled'
  groupId?: number
  locationId?: number
  lastSeenTime?: string
  description?: string
  createTime?: string
  updateTime?: string
}
```

### DeviceGroup (设备分组)

```typescript
interface DeviceGroup {
  id: number
  groupName: string
  parentId?: number
  description?: string
  sortOrder?: number
  children?: DeviceGroup[]
  deviceCount?: number
  createTime?: string
  updateTime?: string
}
```

### DeviceType (设备类型)

```typescript
interface DeviceType {
  id: number
  typeName: string
  typeCode: string
  description?: string
  icon?: string
  manufacturer?: string
  model?: string
  deviceCount?: number
  createTime?: string
  updateTime?: string
}
```

## API接口设计

### 设备接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/v1/devices | 分页查询设备 |
| GET | /api/v1/devices/list | 获取所有设备 |
| GET | /api/v1/devices/{id} | 获取设备详情 |
| GET | /api/v1/devices/code/{code} | 根据编码查询 |
| POST | /api/v1/devices | 创建设备 |
| PUT | /api/v1/devices | 更新设备 |
| DELETE | /api/v1/devices/{id} | 删除设备 |
| PUT | /api/v1/devices/{id}/status | 更新状态 |

### 设备分组接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/v1/device-groups | 分页查询分组 |
| GET | /api/v1/device-groups/tree | 获取分组树 |
| GET | /api/v1/device-groups/{id} | 获取分组详情 |
| POST | /api/v1/device-groups | 创建分组 |
| PUT | /api/v1/device-groups | 更新分组 |
| DELETE | /api/v1/device-groups/{id} | 删除分组 |

### 设备类型接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /api/v1/device-types | 分页查询类型 |
| GET | /api/v1/device-types/list | 获取所有类型 |
| GET | /api/v1/device-types/{id} | 获取类型详情 |
| POST | /api/v1/device-types | 创建类型 |
| PUT | /api/v1/device-types | 更新类型 |
| DELETE | /api/v1/device-types/{id} | 删除类型 |

## 页面设计

### 设备列表页面

```
┌─────────────────────────────────────────────────────────────┐
│  [搜索框]  [状态筛选▼]                    [+ 添加设备]      │
├─────────────────────────────────────────────────────────────┤
│  设备名称    │ 设备编码 │ 设备类型 │ 状态 │ 最后在线 │ 操作 │
├─────────────────────────────────────────────────────────────┤
│  📦 温度传感器│ TEMP-001 │ 温度传感器│ 🟢在线│ 10:30   │ 详情 编辑 删除 │
│  📦 湿度传感器│ HUM-001  │ 湿度传感器│ 🟢在线│ 10:28   │ 详情 编辑 删除 │
│  📦 压力传感器│ PRES-001 │ 压力传感器│ 🔴离线│ 09:15   │ 详情 编辑 删除 │
├─────────────────────────────────────────────────────────────┤
│  共 50 条  < 1 2 3 4 5 >                                   │
└─────────────────────────────────────────────────────────────┘
```

### 设备详情页面

```
┌─────────────────────────────────────────────────────────────┐
│  ← 返回列表                                                 │
├─────────────────────────────────────────────────────────────┤
│  📦 温度传感器-A01                          🟢 在线          │
│  ─────────────────────────────────────────────────────────  │
│  │ 基本信息 │ 遥测数据 │ 告警历史 │ 操作日志 │              │
│  ─────────────────────────────────────────────────────────  │
│  设备编码: TEMP-001                                         │
│  设备类型: 温度传感器                                        │
│  所属分组: 工业传感器                                        │
│  最后在线: 2024-01-15 10:30:00                              │
│  创建时间: 2024-01-01 08:00:00                              │
│  描述: 工厂车间温度监测                                      │
├─────────────────────────────────────────────────────────────┤
│  实时遥测数据                                                │
│  ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│  │ 温度: 25.5°C │ │ 湿度: 65%    │ │ 电压: 3.3V   │        │
│  └──────────────┘ └──────────────┘ └──────────────┘        │
└─────────────────────────────────────────────────────────────┘
```

### 设备分组页面

```
┌─────────────────────────────────────────────────────────────┐
│  [搜索分组...]                              [+ 添加分组]     │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐ ┌─────────────────┐ ┌───────────────┐ │
│  │ 📁 工业传感器    │ │ 📁 环境监测      │ │ 📁 智能电表   │ │
│  │ 45 个设备       │ │ 28 个设备        │ │ 52 个设备     │ │
│  │ 工业环境传感器  │ │ 环境参数监测设备  │ │ 电能计量设备  │ │
│  │ [编辑] [删除]   │ │ [编辑] [删除]    │ │ [编辑][删除]  │ │
│  └─────────────────┘ └─────────────────┘ └───────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### 设备类型页面

```
┌─────────────────────────────────────────────────────────────┐
│  [搜索类型...]                              [+ 添加类型]     │
├─────────────────────────────────────────────────────────────┤
│  类型名称   │ 类型编码     │ 制造商      │ 型号    │ 操作   │
├─────────────────────────────────────────────────────────────┤
│  温度传感器 │ TEMP_SENSOR  │ SensorCorp  │ TC-100  │ 编辑 删除│
│  湿度传感器 │ HUM_SENSOR   │ SensorCorp  │ HS-200  │ 编辑 删除│
│  压力传感器 │ PRES_SENSOR  │ PressureTech│ PT-500  │ 编辑 删除│
│  电能表     │ POWER_METER  │ EnergyCorp  │ EM-3000 │ 编辑 删除│
└─────────────────────────────────────────────────────────────┘
```

## 错误处理

### 错误类型

1. **网络错误** - 请求失败，显示重试按钮
2. **认证错误 (401)** - 跳转登录页面
3. **权限错误 (403)** - 显示无权限提示
4. **业务错误** - 显示错误消息

### 错误处理流程

```typescript
try {
  const response = await api.getDeviceList(params)
  devices.value = response.data.records
} catch (error) {
  if (error.response?.status === 401) {
    router.push('/login')
  } else {
    ElMessage.error(error.response?.data?.message || '请求失败')
  }
} finally {
  loading.value = false
}
```

## 加载状态

### 页面级加载

```vue
<div v-if="loading" class="flex justify-center py-8">
  <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-iot-primary"></div>
</div>
<div v-else>
  <!-- 内容 -->
</div>
```

### 按钮级加载

```vue
<button :disabled="submitting" class="...">
  <span v-if="submitting" class="animate-spin mr-2">⟳</span>
  {{ submitting ? '保存中...' : '保存' }}
</button>
```
