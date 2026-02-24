## 1. 数据库迁移

- [x] 1.1 创建数据库迁移脚本 `V20260224__add_precision_to_points.sql`
- [x] 1.2 为 `device_type_point` 表添加 `precision` 字段（INT, DEFAULT 2）
- [x] 1.3 为 `device_point` 表添加 `precision` 字段（INT, DEFAULT 2）
- [x] 1.4 执行数据库迁移并验证

## 2. 后端实体更新

- [x] 2.1 更新 `DeviceTypePoint.java` 实体类，添加 `precision` 属性
- [x] 2.2 更新 `DevicePoint.java` 实体类，添加 `precision` 属性
- [x] 2.3 验证实体类与数据库字段映射正确

## 3. 后端 DTO 更新

- [x] 3.1 更新 `PointDisplayConfigDTO.java`，添加 `precision` 字段
- [x] 3.2 更新 `PointChartConfigDTO.java`，添加 `precision` 字段
- [x] 3.3 检查并更新其他相关 DTO 类

## 4. 后端 API 更新

- [x] 4.1 验证设备类型测点 API 返回 `precision` 字段
- [x] 4.2 验证设备测点 API 返回 `precision` 字段
- [x] 4.3 验证设备影子 API 返回 `precision` 字段
- [x] 4.4 更新测点保存接口支持 `precision` 参数

## 5. 前端工具函数

- [x] 5.1 创建 `formatValueByPrecision` 工具函数
- [x] 5.2 实现数值类型精度格式化逻辑
- [x] 5.3 实现布尔/字符串/空值处理逻辑
- [x] 5.4 实现单位拼接逻辑
- [x] 5.5 添加单元测试

## 6. 前端组件更新

- [x] 6.1 更新 `PointRealtimeCard.vue` 使用新的格式化函数
- [x] 6.2 更新 `SensorHoverCard.vue` 使用新的格式化函数
- [x] 6.3 更新 `SensorPopup.vue` 使用新的格式化函数
- [x] 6.4 更新 `StringDataTable.vue` 使用新的格式化函数
- [x] 6.5 更新 `dashboard/index.vue` 使用新的格式化函数
- [x] 6.6 搜索并更新其他使用 `toFixed` 的组件

## 7. 前端类型定义

- [x] 7.1 更新 `DevicePoint` 类型定义，添加 `precision` 字段
- [x] 7.2 更新 `DeviceTypePoint` 类型定义，添加 `precision` 字段
- [x] 7.3 更新相关 API 响应类型定义

## 8. 测试验证

- [x] 8.1 测试数据库迁移成功
- [x] 8.2 测试后端 API 返回精度字段
- [x] 8.3 测试前端显示不同精度数值
- [x] 8.4 测试边界情况（精度为0、精度为6、空值等）
- [x] 8.5 测试设备类型精度继承和覆盖
