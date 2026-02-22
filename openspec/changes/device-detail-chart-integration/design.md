## Context

当前设备详情页面的遥测数据标签页存在以下问题：
1. 只显示简单的数值卡片，缺乏数据可视化
2. 图表区域是占位符，提示"需要集成图表库如ECharts"
3. 所有测点使用固定的平均值聚合，无法根据业务需求调整
4. 字符串类型测点没有合适的展示方式

项目技术栈：
- 前端：Vue 3 + TypeScript + Vite + TailwindCSS
- 后端：Spring Boot + InfluxDB
- 现有 API：`/v1/telemetry/aggregate` 支持 mean/sum/max/min 聚合

## Goals / Non-Goals

**Goals:**
- 集成 ECharts 图表库，为数值测点提供时序折线图
- 支持用户为每个测点配置独立的聚合方式
- 为字符串测点提供表格展示（每个测点一个 Tab）
- 保持现有的时间范围切换功能（1h/6h/24h/7d）

**Non-Goals:**
- 不实现图表导出功能
- 不实现多设备对比图表
- 不实现实时推送更新（保持手动刷新）
- 不实现自定义时间范围选择

## Decisions

### 1. 图表库选择：ECharts

**选择 ECharts 的原因：**
- 功能丰富，支持多种图表类型
- 中文文档完善，社区活跃
- 性能优秀，适合大数据量展示
- 与 Vue 3 集成良好（vue-echarts）

**备选方案：**
- Chart.js：轻量但功能较少
- D3.js：灵活但学习曲线陡峭

### 2. 聚合配置存储方案：扩展 device_point 表

**选择扩展现有表的原因：**
- 配置与测点一对一关系，无需新建表
- 减少数据库复杂度
- 查询简单，无需 JOIN

**字段设计：**
```sql
ALTER TABLE device_point ADD COLUMN aggregation_type VARCHAR(10) DEFAULT 'mean';
```

**备选方案：**
- 新建 device_point_chart_config 表：更灵活但增加复杂度
- 前端本地存储：无法跨设备/用户共享

### 3. 字符串数据展示：Tab 切换表格

**选择 Tab 方式的原因：**
- 字符串数据通常不需要图表展示
- 每个测点独立 Tab，避免表格过宽
- 与数值测点图表区域分离，布局清晰

### 4. API 设计：批量查询支持不同聚合方式

**接口设计：**
```
POST /v1/telemetry/aggregate-batch
Request:
{
  "deviceId": "123",
  "points": [
    { "pointId": "temp", "aggregation": "mean" },
    { "pointId": "energy", "aggregation": "sum" },
    { "pointId": "pressure", "aggregation": "max" }
  ],
  "startTime": 1234567890000,
  "endTime": 1234567890000,
  "interval": 300000
}
```

**选择新增接口的原因：**
- 避免修改现有接口导致兼容性问题
- 支持一次性获取所有测点数据，减少请求次数

## Risks / Trade-offs

### 风险 1：大量测点导致图表性能问题
**风险**：设备可能有几十个测点，同时渲染多个图表可能卡顿
**缓解措施**：
- 初始只显示前 6 个测点的图表
- 提供"显示更多"按钮，按需加载
- 图表使用懒加载

### 风险 2：字符串测点数据量大
**风险**：长时间范围的字符串数据可能很多
**缓解措施**：
- 字符串数据限制返回条数（最近 100 条）
- 表格支持分页

### 风险 3：聚合配置迁移
**风险**：现有测点没有 aggregation_type 字段
**缓解措施**：
- 数据库字段设置默认值 'mean'
- 前端兼容空值，默认使用 mean

## Migration Plan

1. **数据库迁移**：执行 ALTER TABLE 添加 aggregation_type 字段
2. **后端部署**：新增 API 接口，向后兼容
3. **前端部署**：安装 ECharts，更新组件

**回滚策略**：
- 前端可独立回滚，不影响后端
- 后端新接口可禁用，不影响现有功能
- 数据库字段可保留（有默认值）
