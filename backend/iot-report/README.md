# IoT Report - 报表模块

## 模块概述

`iot-report` 是 IoT 平台的报表模块，负责数据报表生成、导出和定时推送。

## 核心功能

### 1. 报表模板管理

基于数据库表 `report_template` 管理报表模板：

| 字段 | 类型 | 说明 |
|------|------|------|
| templateName | String | 模板名称 |
| templateType | String | 模板类型 |
| dataSource | JSON | 数据源配置 |
| timeRange | String | 时间范围 |
| aggregation | JSON | 聚合配置 |
| layout | JSON | 布局配置 |
| outputFormat | String | 输出格式：pdf/excel/csv |
| scheduleCron | String | 调度Cron表达式 |
| recipients | JSON | 接收人列表 |
| enabled | Boolean | 是否启用 |

### 2. 报表类型

| 类型 | 说明 | 应用场景 |
|------|------|----------|
| realtime | 实时报表 | 当前状态展示、实时监控 |
| trend | 趋势报表 | 历史数据分析、趋势预测 |
| alarm | 告警报表 | 告警统计、问题分析 |

### 3. 输出格式

| 格式 | 说明 | 依赖 |
|------|------|------|
| PDF | PDF文档 | iText 5.5.13 |
| Excel | Excel表格 | EasyExcel 3.3.4 |
| CSV | CSV文件 | 内置 |

### 4. 数据聚合

- **时间聚合**：按小时/天/周/月聚合
- **统计聚合**：平均值/最大值/最小值/求和
- **分组聚合**：按设备/分组/类型聚合

### 5. 定时调度

支持 Cron 表达式配置定时任务：
- 定时生成报表
- 自动发送邮件
- 报表归档存储

### 6. 报表分发

- 邮件发送
- 文件存储
- API 下载

## 技术栈

- Java 17
- Spring Boot 3.2.1
- EasyExcel 3.3.4
- iText 5.5.13
