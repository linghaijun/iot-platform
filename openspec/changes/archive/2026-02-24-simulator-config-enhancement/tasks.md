## 1. 后端修改

- [x] 1.1 修改 SimulatorConfig.java 添加 deviceTypeId、pointConfigs、deviceIds 字段
- [x] 1.2 修改 SimulatorStatusResponse.java 添加配置回显字段
- [x] 1.3 修改 SimulatorControlService.java loadConfig 返回完整配置信息
- [x] 1.4 修改 SimulatorConfigServiceImpl.java saveConfig 支持更新现有配置

## 2. 前端修改

- [x] 2.1 修改 API 类型定义 SimulatorStatusResponse 添加新字段
- [x] 2.2 将配置选择器移到模拟器状态下方作为独立卡片
- [x] 2.3 移除设备数量手动输入，改为计算属性自动计算
- [x] 2.4 实现 onSavedConfigChange 配置回显逻辑
- [x] 2.5 修改 saveConfig 传递 configId 支持更新现有配置

## 3. 验证

- [x] 3.1 前端构建验证通过
- [x] 3.2 后端编译验证通过
