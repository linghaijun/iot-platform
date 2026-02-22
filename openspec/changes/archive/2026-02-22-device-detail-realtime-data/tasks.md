## 1. 前端API层

- [x] 1.1 在 `frontend/iot-web/src/api/device.ts` 添加获取设备测点列表API类型定义
- [x] 1.2 在 `frontend/iot-web/src/api/telemetry.ts` 添加获取设备影子数据API类型定义

## 2. 前端组件实现

- [x] 2.1 创建测点实时数据卡片组件 `frontend/iot-web/src/views/devices/components/PointRealtimeCard.vue`
- [x] 2.2 在设备详情页 `detail.vue` 添加测点实时数据展示区域
- [x] 2.3 实现测点配置与设备影子数据合并逻辑
- [x] 2.4 实现自动刷新功能（30秒间隔）
- [x] 2.5 实现手动刷新功能
- [x] 2.6 实现测点数量过多时的"查看更多"功能

## 3. 样式与交互

- [x] 3.1 添加测点实时数据区域样式
- [x] 3.2 添加loading状态样式
- [x] 3.3 添加错误状态样式

## 4. 测试验证

- [x] 4.1 验证测点实时数据正确展示
- [x] 4.2 验证自动刷新功能
- [x] 4.3 验证手动刷新功能
- [x] 4.4 验证测点数量过多时的展示
- [x] 4.5 验证无测点数据时的展示
