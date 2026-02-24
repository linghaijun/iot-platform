## Context

当前 IoT 平台中，所有数值型测点数据在前端显示时都硬编码使用 `toFixed(2)` 保留2位小数。这种做法存在以下问题：

1. **精度不灵活**：不同传感器对精度要求不同，温度可能需要1位小数，压力可能需要3位小数
2. **数据冗余**：对于整数型数据（如计数器），显示 `.00` 是多余的
3. **配置缺失**：测点配置中没有精度字段，无法按需配置

### 技术约束
- 后端使用 MyBatis Plus + MySQL
- 前端使用 Vue 3 + TypeScript
- 需要保持向后兼容，现有数据默认精度为 2

## Goals / Non-Goals

**Goals:**
- 为测点配置添加精度字段，支持 0-6 位小数
- 前端根据测点精度动态格式化数值显示
- 支持设备类型测点和设备实例测点的精度配置
- 设备实例可继承或覆盖设备类型的精度配置

**Non-Goals:**
- 不修改历史数据存储格式
- 不影响数据采集和传输精度
- 不涉及后端计算精度处理

## Decisions

### Decision 1: 精度字段存储位置

**选择**：在 `device_type_point` 和 `device_point` 表都添加 `precision` 字段

**理由**：
- 设备类型测点作为模板，定义默认精度
- 设备实例测点可覆盖类型配置，实现个性化精度
- 符合现有的继承/覆盖模式

**备选方案**：
- 仅在 `device_type_point` 存储：无法支持设备级别的个性化配置
- 新建独立配置表：增加复杂度，查询效率降低

### Decision 2: 精度范围

**选择**：精度范围为 0-6 位小数，默认值为 2

**理由**：
- 0 位：适用于整数型数据（计数器、状态码）
- 1-3 位：适用于大多数传感器（温度、压力、湿度）
- 4-6 位：适用于高精度传感器（分析仪器）
- 默认值 2 保持向后兼容

### Decision 3: 前端格式化策略

**选择**：创建统一的 `formatValueByPrecision` 工具函数

**理由**：
- 避免各组件重复实现格式化逻辑
- 便于统一维护和扩展
- 支持多种数据类型（number、string、boolean）

**函数签名**：
```typescript
function formatValueByPrecision(
  value: unknown,
  options: {
    dataType?: string
    precision?: number
    unit?: string
  }
): string
```

### Decision 4: 数据类型与精度的关系

**选择**：精度仅对 `float` 和 `integer` 类型生效

**理由**：
- `boolean` 类型显示 ON/OFF，无需精度
- `string` 类型直接显示，无需精度
- `integer` 类型精度为 0 时显示整数，否则按精度显示（用于某些需要小数的整数编码场景）

## Risks / Trade-offs

### Risk 1: 数据迁移
- **风险**：现有测点数据没有精度字段，迁移时需要设置默认值
- **缓解**：数据库迁移脚本设置默认值为 2，保持现有显示效果

### Risk 2: 前端组件遗漏
- **风险**：部分显示测点数据的组件可能遗漏更新
- **缓解**：通过全局搜索 `toFixed` 定位所有格式化位置，逐一更新

### Risk 3: API 兼容性
- **风险**：API 响应新增字段可能影响旧版客户端
- **缓解**：新增字段为可选字段，不影响现有解析逻辑

## Migration Plan

### 阶段 1：数据库迁移
1. 创建迁移脚本 `V20260224__add_precision_to_points.sql`
2. 为 `device_type_point` 表添加 `precision` 字段，默认值 2
3. 为 `device_point` 表添加 `precision` 字段，默认值 2

### 阶段 2：后端更新
1. 更新实体类添加 `precision` 属性
2. 更新 DTO 类添加 `precision` 字段
3. API 自动返回新字段

### 阶段 3：前端更新
1. 创建 `formatValueByPrecision` 工具函数
2. 更新所有显示测点数据的组件
3. 测试各场景显示效果

### 回滚策略
- 数据库：删除 `precision` 字段
- 后端：回滚实体类和 DTO 更改
- 前端：恢复 `toFixed(2)` 硬编码
