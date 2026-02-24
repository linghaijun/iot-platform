# 设备管理功能完善 - 提案

## 背景

当前设备管理模块（设备列表、设备详情、设备分组、设备类型）使用的是前端模拟数据，需要集成后端真实API接口，实现完整的CRUD功能。

## 目标

1. 将设备列表页面从模拟数据切换到真实API
2. 完善设备详情页面，展示设备完整信息和遥测数据
3. 将设备分组页面从模拟数据切换到真实API，实现分组树形结构
4. 将设备类型页面从模拟数据切换到真实API
5. 实现统一的错误处理和加载状态管理

## 范围

### 包含内容

- 设备列表页面API集成
  - 分页查询设备
  - 设备搜索和筛选
  - 添加/编辑/删除设备
  - 设备状态更新

- 设备详情页面完善
  - 设备基本信息展示
  - 设备遥测数据展示
  - 设备告警历史
  - 设备操作日志

- 设备分组页面API集成
  - 分组列表展示
  - 分组树形结构
  - 添加/编辑/删除分组
  - 分组设备关联

- 设备类型页面API集成
  - 类型列表展示
  - 添加/编辑/删除类型
  - 类型设备统计

### 不包含内容

- 设备数据模拟器功能
- 设备协议适配
- 设备影子功能

## 技术方案

### API服务层

扩展现有的 `src/api/device.ts`，新增分组和类型API：

```typescript
// 设备分组API
export function getDeviceGroupList(params): AxiosPromise<PageResult<DeviceGroup>>
export function getDeviceGroupTree(): AxiosPromise<DeviceGroup[]>
export function createDeviceGroup(data): AxiosPromise<boolean>
export function updateDeviceGroup(data): AxiosPromise<boolean>
export function deleteDeviceGroup(id): AxiosPromise<boolean>

// 设备类型API
export function getDeviceTypeList(params): AxiosPromise<PageResult<DeviceType>>
export function getAllDeviceTypes(): AxiosPromise<DeviceType[]>
export function createDeviceType(data): AxiosPromise<boolean>
export function updateDeviceType(data): AxiosPromise<boolean>
export function deleteDeviceType(id): AxiosPromise<boolean>
```

### 页面改造

1. **设备列表页面** (`views/devices/index.vue`)
   - 使用 `getDeviceList` API获取分页数据
   - 实现搜索、筛选功能
   - 添加设备弹窗表单
   - 编辑设备弹窗表单
   - 删除确认对话框

2. **设备详情页面** (`views/devices/detail.vue`)
   - 使用 `getDeviceById` API获取设备详情
   - 集成遥测数据API展示实时数据
   - 集成告警API展示告警历史

3. **设备分组页面** (`views/devices/groups.vue`)
   - 使用 `getDeviceGroupTree` API获取分组树
   - 实现分组CRUD操作
   - 显示每个分组下的设备数量

4. **设备类型页面** (`views/devices/types.vue`)
   - 使用 `getDeviceTypeList` API获取类型列表
   - 实现类型CRUD操作
   - 显示每种类型下的设备数量

## 风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| API接口变更 | 中 | 使用TypeScript接口定义，编译时检查 |
| 网络延迟 | 低 | 添加loading状态，优化用户体验 |
| 数据格式不一致 | 中 | 前后端统一数据格式约定 |

## 验收标准

1. 所有页面正常显示真实数据
2. CRUD操作功能正常
3. 错误处理和加载状态正常
4. 页面响应时间 < 2秒
