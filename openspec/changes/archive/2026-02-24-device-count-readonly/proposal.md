## Why

设备数量字段当前显示为只读的 div，用户期望使用禁用的输入框样式，且默认数量应为 0 而非 10。

## What Changes

- 将设备数量显示从 div 改为 disabled 状态的 input
- 默认设备数量从 10 改为 0

## Capabilities

### New Capabilities

无

### Modified Capabilities

- `data-simulator`: 设备数量字段改为禁用输入框样式，默认值为 0

## Impact

- `frontend/iot-web/src/views/simulator/index.vue` - UI 样式调整
