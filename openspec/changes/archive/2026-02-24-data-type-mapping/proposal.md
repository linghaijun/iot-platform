## Why

后端返回的点位数据类型值（`integer`、`float`、`boolean`、`string`）与前端下拉框选项值（`number`、`string`、`boolean`）不匹配，导致数据类型下拉框无法正确显示选中的值。

## What Changes

- 添加 `mapDataType` 函数，将后端数据类型映射为前端选项值
- 在添加点位、选择设备类型、回显配置时使用映射函数

## Capabilities

### New Capabilities

无

### Modified Capabilities

- `data-simulator`: 数据类型字段支持后端数据类型映射

## Impact

- `frontend/iot-web/src/views/simulator/index.vue` - 添加数据类型映射函数
