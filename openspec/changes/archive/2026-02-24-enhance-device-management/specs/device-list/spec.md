# 设备列表页面规格

## 功能概述

设备列表页面展示所有设备，支持搜索、筛选、分页，以及设备的增删改查操作。

## 页面元素

### 搜索筛选区域

| 元素 | 类型 | 描述 |
|------|------|------|
| 搜索框 | Input | 支持按设备名称、编码搜索 |
| 状态筛选 | Select | 全部/在线/离线/禁用 |
| 分组筛选 | Select | 分组列表，支持选择分组 |
| 添加设备按钮 | Button | 打开添加设备弹窗 |

### 设备列表表格

| 列名 | 字段 | 描述 |
|------|------|------|
| 设备名称 | deviceName | 显示设备图标和名称 |
| 设备编码 | deviceCode | 设备唯一编码 |
| 设备类型 | deviceTypeId | 关联设备类型名称 |
| 状态 | status | 在线(绿)/离线(红)/禁用(灰) |
| 最后在线 | lastSeenTime | 格式化时间显示 |
| 操作 | - | 详情/编辑/删除按钮 |

### 分页组件

- 显示总条数
- 每页条数选择（10/20/50）
- 页码导航

## 弹窗组件

### 添加/编辑设备弹窗

| 字段 | 类型 | 必填 | 验证规则 |
|------|------|------|----------|
| 设备名称 | Input | 是 | 1-50字符 |
| 设备编码 | Input | 是 | 字母数字，唯一 |
| 序列号 | Input | 否 | - |
| 设备类型 | Select | 是 | 选择已有类型 |
| 所属分组 | Select | 否 | 选择分组 |
| 描述 | Textarea | 否 | 最多200字符 |

### 删除确认弹窗

- 显示设备名称
- 确认/取消按钮
- 警告提示：删除后数据不可恢复

## API调用

### 获取设备列表

```typescript
getDeviceList({
  pageNum: 1,
  pageSize: 10,
  deviceName: '',
  deviceCode: '',
  status: '',
  groupId: undefined
})
```

### 创建设备

```typescript
createDevice({
  deviceName: '温度传感器-A01',
  deviceCode: 'TEMP-001',
  deviceTypeId: 1,
  groupId: 1,
  description: ''
})
```

### 更新设备

```typescript
updateDevice({
  id: 1,
  deviceName: '温度传感器-A01',
  deviceCode: 'TEMP-001',
  ...
})
```

### 删除设备

```typescript
deleteDevice(1)
```

## 状态管理

```typescript
const loading = ref(false)
const devices = ref<Device[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchQuery = ref('')
const statusFilter = ref('')
const groupFilter = ref<number | undefined>()
const showModal = ref(false)
const editingDevice = ref<Device | null>(null)
const submitting = ref(false)
```

## 错误处理

1. 列表加载失败：显示错误提示和重试按钮
2. 创建/更新失败：显示具体错误信息
3. 删除失败：显示错误提示，不关闭弹窗
4. 401错误：跳转登录页

## 交互流程

### 加载列表

1. 显示loading状态
2. 调用API获取数据
3. 成功：更新列表数据，隐藏loading
4. 失败：显示错误信息，提供重试

### 添加设备

1. 点击添加按钮
2. 打开弹窗，清空表单
3. 填写表单
4. 点击保存
5. 验证表单
6. 提交API
7. 成功：关闭弹窗，刷新列表
8. 失败：显示错误信息

### 编辑设备

1. 点击编辑按钮
2. 打开弹窗，填充当前数据
3. 修改表单
4. 点击保存
5. 验证表单
6. 提交API
7. 成功：关闭弹窗，刷新列表
8. 失败：显示错误信息

### 删除设备

1. 点击删除按钮
2. 显示确认弹窗
3. 确认删除
4. 提交API
5. 成功：关闭弹窗，刷新列表
6. 失败：显示错误信息
