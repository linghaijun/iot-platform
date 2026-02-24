## Context

当前 3D 房屋监控视图使用 TresJS (Three.js Vue 封装) 实现，传感器使用统一的圆柱体形状展示。设备状态通过 LED 球体颜色区分，但视觉区分度不够明显。房屋尺寸固定为 12x10x4 米，没有明确的区域划分。数据刷新时有 loading 动画干扰用户体验。

后端已有 DeviceType 实体，包含 typeCode 和 icon 字段，可用于前端图标映射。Device 实体已关联 deviceTypeId。

## Goals / Non-Goals

**Goals:**
- 传感器根据设备类型展示不同 3D 图标（温度、湿度、门窗、烟雾等）
- 传感器在线/离线状态颜色更加醒目
- 鼠标悬停显示测点数据卡片，提升交互效率
- 房屋尺寸扩大，增加区域划分和标签
- 数据后台静默刷新，不重置 3D 场景

**Non-Goals:**
- 不新增设备类型管理功能
- 不修改设备类型数据结构
- 不实现传感器 3D 模型动态加载（使用代码构建几何体）

## Decisions

### 1. 传感器类型图标映射

**决策**: 使用 typeCode 到 3D 几何体的映射表，在 SensorMarker.vue 中根据设备类型渲染不同形状。

**映射表设计**:
| typeCode | 图标形状 | 说明 |
|----------|----------|------|
| temperature | 温度计形状 | 圆柱体 + 顶部红色球体 |
| humidity | 水滴形状 | 球体 + 圆柱体组合 |
| door | 门形状 | 扁平方块 + 门把手球体 |
| window | 窗户形状 | 带十字格子的方块 |
| smoke | 烟雾探测器 | 扁平圆盘叠加 |
| motion | 人体感应 | 小型球体 + 悬停光环 |
| default | 通用圆柱 | 当前形状 |

### 2. 状态颜色增强

**决策**: 扩大 LED 球体尺寸，增加发光强度，底座颜色与状态同步。

**颜色方案**:
- Online: #10b981 (绿色) - 发光强度 2.0
- Offline: #64748b (灰色) - 发光强度 0.5，整体透明度降低
- Alert: #ef4444 (红色) - 发光强度 3.0，添加脉冲动画

### 3. 悬停信息卡片

**决策**: 使用 Teleport + CSS 定位卡片跟随鼠标，通过 TresJS 事件系统检测悬停。

**实现方式**:
- SensorMarker 组件监听 pointerenter/pointermove/pointerleave 事件
- 使用全局鼠标位置跟踪 (globalMousePos)
- 显示传感器名称、状态、主要测点数据
- 延迟 300ms 显示，避免快速划过时闪烁
- 使用 computed 从 devices 中实时查找设备数据

### 4. 房屋区域划分

**决策**: 扩大房屋尺寸至 40x32x4 米，使用地板颜色和 Html 组件标签划分区域。

**区域布局**:
```
房间尺寸: 40m x 32m x 4m
每个区域: 16m x 12m

+--------------------+--------------------+
|                    |                    |
|     卧室           |      客厅          |
|   (16x12m)         |    (16x12m)        |
|   紫色 #8b5cf6     |    青色 #06b6d4    |
|                    |                    |
+--------------------+--------------------+
|                    |                    |
|     卫生间         |      厨房          |
|   (16x12m)         |    (16x12m)        |
|   蓝色 #3b82f6     |    橙色 #f59e0b    |
|                    |                    |
+--------------------+--------------------+
```

**区域标签**: 使用 TresJS Html 组件，跟随 3D 位置，z-index 设为 5，确保在弹窗之下。

### 5. 静默数据刷新

**决策**: 分离设备数据和实时数据存储，避免 3D 场景重置。

**实现方式**:
- `devices` ref: 存储设备基础信息（位置、名称等），只在初始化时设置
- `shadowDataMap` ref: 单独存储实时数据，每 5 秒更新
- 使用 `v-memo` 指令优化 SensorMarker 渲染
- 使用 computed 合并数据给卡片组件使用

**关键代码**:
```vue
<SensorMarker
  v-for="device in devices"
  :key="device.id"
  :device="device"
  v-memo="[device.id, device.positionX, device.positionY, device.positionZ, device.status]"
/>
```

### 6. 相机与控制

**决策**: 
- 相机初始位置: [35, 25, 35]
- OrbitControls 禁用自动重置: `:enable-reset="false"`
- 最小/最大距离: 15/120

### 7. 位置预设

**决策**: 每个房间提供 3 个预设位置（中心 + 2 个角落），共 13 个预设。

| 位置 | X | Y | Z |
|------|-----|-----|-----|
| 客厅-中心 | 10 | 1.5 | 8 |
| 客厅-角落1 | 14 | 1.5 | 12 |
| 客厅-角落2 | 6 | 1.5 | 4 |
| 卧室-中心 | -10 | 1.5 | 8 |
| 卧室-角落1 | -6 | 1.5 | 12 |
| 卧室-角落2 | -14 | 1.5 | 4 |
| 厨房-中心 | 10 | 1.5 | -8 |
| 厨房-角落1 | 14 | 1.5 | -4 |
| 厨房-角落2 | 6 | 1.5 | -12 |
| 卫生间-中心 | -10 | 1.5 | -8 |
| 卫生间-角落1 | -6 | 1.5 | -4 |
| 卫生间-角落2 | -14 | 1.5 | -12 |
| 门口 | 0 | 1.5 | 15 |

## Risks / Trade-offs

**风险1**: 悬停检测在大量传感器时可能影响性能
→ 缓解: 使用 v-memo 优化渲染，只在必要时更新

**风险2**: 设备类型图标映射不完整
→ 缓解: 提供默认图标，未知类型使用通用形状

**风险3**: 房屋尺寸变更可能影响已配置的传感器位置
→ 缓解: 提供位置迁移脚本或手动调整

**风险4**: Html 组件 z-index 可能与弹窗冲突
→ 缓解: 使用 `:z-index-range="[1, 100]"` 限制范围

## Migration Plan

1. 后端修改 HouseViewDeviceDTO，增加 deviceTypeId 和 typeCode 字段
2. 前端更新 API 类型定义
3. 前端实现传感器类型图标组件
4. 前端实现悬停卡片组件
5. 前端修改房屋模型尺寸和区域
6. 前端修改数据刷新逻辑，分离 shadow 数据
7. 测试验证

**回滚策略**: 各模块独立，可单独回滚

## Files Changed

### Frontend
- `src/views/dashboard/house3d/index.vue` - 主页面，数据刷新逻辑，区域标签
- `src/views/dashboard/house3d/components/SensorMarker.vue` - 传感器 3D 图标
- `src/views/dashboard/house3d/components/SensorHoverCard.vue` - 悬停卡片
- `src/views/dashboard/house3d/components/SensorPopup.vue` - 点击弹窗
- `src/views/dashboard/house3d/components/SensorConfigPanel.vue` - 配置面板，位置预设
- `src/views/dashboard/house3d/components/HouseModel.vue` - 房屋模型，区域地板

### Backend
- `DeviceMapper.xml` - JOIN device_type 表获取 typeCode
- `HouseViewDeviceDTO.java` - 增加 deviceTypeId, typeCode 字段
