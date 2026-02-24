## Context

设备数量字段已改为自动计算，但显示样式为 div，用户期望使用禁用的输入框样式，保持与其他输入字段一致的视觉效果。

## Goals / Non-Goals

**Goals:**
- 设备数量字段使用 disabled input 样式
- 默认数量为 0

**Non-Goals:**
- 不改变计算逻辑

## Decisions

### 1. 使用 disabled input
- **决定**: 将 div 改为 `<input disabled>`
- **原因**: 保持与其他表单字段一致的视觉效果

### 2. 默认值改为 0
- **决定**: 未选择设备时显示 0 而非 10
- **原因**: 更直观地表示"未选择设备"的状态

## Risks / Trade-offs

无明显风险。
