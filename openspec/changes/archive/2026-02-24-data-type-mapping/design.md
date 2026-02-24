## Context

后端设备类型点位的 `data_type` 字段使用 `integer`、`float`、`boolean`、`string` 等值，而前端模拟器配置页面的数据类型下拉框选项值为 `number`、`string`、`boolean`。由于值不匹配，Vue 的 v-model 绑定无法正确显示选中状态。

## Goals / Non-Goals

**Goals:**
- 数据类型下拉框正确显示选中的值
- 支持后端数据类型到前端选项的映射

**Non-Goals:**
- 不修改后端数据结构
- 不修改数据库字段

## Decisions

### 1. 前端映射方案
- **决定**: 在前端添加 `mapDataType` 函数进行类型映射
- **映射规则**:
  - `integer` → `number`
  - `float` → `number`
  - `double` → `number`
  - `boolean` → `boolean`
  - `string` → `string`
- **原因**: 前端下拉框只需要三种类型（数值、字符串、布尔），后端的 `integer`/`float`/`double` 都属于数值类型

### 2. 映射时机
- **决定**: 在三个地方应用映射：
  1. `addSelectedPoint` - 手动添加点位时
  2. `onDeviceTypeChange` - 选择设备类型自动加载点位时
  3. `onSavedConfigChange` - 回显已保存配置时
- **原因**: 确保所有数据来源都经过统一映射

## Risks / Trade-offs

无明显风险。
