# device-detail Delta Specification

## Purpose
设备详情页变更规格，新增测点实时数据展示区域。

## ADDED Requirements

### Requirement: 测点实时数据展示区域
设备详情页 SHALL 在基本信息Tab顶部展示测点实时数据区域。

#### Scenario: 显示测点实时数据区域
- **WHEN** 用户进入设备详情页
- **THEN** 系统在基本信息Tab顶部显示"实时数据"区域
- **AND** 区域标题为"测点实时数据"
- **AND** 区域包含刷新按钮

#### Scenario: 测点数据加载中
- **WHEN** 测点数据正在加载
- **THEN** 显示loading动画
- **AND** 不影响基本信息展示

#### Scenario: 测点数据加载失败
- **WHEN** 测点数据加载失败
- **THEN** 显示错误提示信息
- **AND** 提供重试按钮

### Requirement: 页面布局调整
设备详情页 SHALL 调整页面布局以容纳测点实时数据区域。

#### Scenario: 基本信息Tab布局
- **WHEN** 用户查看基本信息Tab
- **THEN** 页面布局从上到下依次为：测点实时数据区域、基本信息区域
- **AND** 测点实时数据区域使用卡片网格布局展示测点
