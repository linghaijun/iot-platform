## Why

模拟器配置管理存在以下问题：
1. 配置选择器位置不合理，放在配置参数内部，用户需要滚动才能看到
2. 加载已保存配置后无法正确回显所有配置项（设备类型、点位配置、选中设备等）
3. 设备数量需要手动输入，与实际选择的设备数量可能不一致
4. 更新配置时总是新增记录，无法更新现有配置

## What Changes

- 将"选择已保存的配置"从配置参数卡片中移出，放到模拟器状态下方作为独立卡片
- 实现配置加载时的完整回显，包括：设备类型、点位配置、选中的设备ID列表
- 移除设备数量手动输入框，改为根据选择的设备自动计算
- 支持更新现有配置，选择配置后保存会更新该配置而非新增

## Capabilities

### New Capabilities

无新增能力

### Modified Capabilities

- `data-simulator`: 修改模拟器配置管理功能，支持配置回显和更新

## Impact

**前端修改：**
- `frontend/iot-web/src/views/simulator/index.vue` - UI布局调整、配置回显逻辑、设备数量计算
- `frontend/iot-web/src/api/simulator.ts` - API类型定义更新

**后端修改：**
- `SimulatorConfigServiceImpl.java` - 支持更新现有配置
- `SimulatorControlService.java` - loadConfig返回完整配置信息
- `SimulatorStatusResponse.java` - 添加deviceTypeId、pointConfigs、deviceIds字段
- `SimulatorConfig.java` - 添加配置相关字段
