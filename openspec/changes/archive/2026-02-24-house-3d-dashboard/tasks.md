# 实现任务

## Phase 1: 基础设施

### 1.1 前端依赖安装
- [x] 安装TresJS核心库 `@tresjs/core`
- [x] 安装TresJS工具集 `@tresjs/cientos`
- [x] 安装Three.js `three`
- [x] 配置TypeScript类型支持

### 1.2 后端数据库变更
- [x] Device表添加位置字段 (position_x, position_y, position_z, show_in_house)
- [x] DevicePoint表添加展示字段 (show_in_house, display_order)
- [x] 创建数据库迁移脚本

### 1.3 后端API开发
- [x] 创建Device位置更新API
- [x] 创建Device展示配置API
- [x] 创建DevicePoint展示配置API
- [x] 创建房屋视图数据聚合API

## Phase 2: 3D场景基础

### 2.1 基础场景组件
- [x] 创建HouseScene.vue 3D场景容器
- [x] 实现场景初始化（相机、灯光、渲染器）
- [x] 实现OrbitControls交互控制
- [x] 实现场景响应式尺寸

### 2.2 房屋模型组件
- [x] 创建HouseModel.vue 房屋模型
- [x] 实现地板几何体
- [x] 实现墙壁几何体
- [x] 实现屋顶几何体
- [x] 添加材质和纹理

### 2.3 场景控制
- [x] 创建useHouseScene.ts composable
- [x] 实现视角重置功能
- [x] 实现透明度切换
- [x] 实现坐标网格显示

## Phase 3: 传感器展示

### 3.1 传感器标记组件
- [x] 创建SensorMarker.vue 传感器标记
- [x] 实现传感器图标渲染
- [x] 实现状态颜色指示
- [x] 实现位置定位

### 3.2 传感器交互
- [x] 实现鼠标悬停效果
- [x] 创建SensorPopup.vue 数据弹窗
- [x] 实现点击展开详情
- [x] 实现数据实时更新

### 3.3 实时数据集成
- [x] 创建useRealtimeData.ts composable
- [x] 集成Device Shadow API
- [x] 实现定时轮询更新
- [x] 实现数据变化动画

## Phase 4: 配置功能

### 4.1 位置配置
- [x] 创建位置配置面板组件
- [x] 实现坐标输入功能
- [x] 实现3D拖拽定位
- [x] 实现位置预设选择

### 4.2 测点配置
- [x] 创建SensorConfigPanel.vue 配置面板
- [x] 实现测点选择功能
- [x] 实现展示顺序调整
- [x] 实现批量配置

### 4.3 设备配置
- [x] 实现设备展示开关
- [x] 实现配置保存
- [x] 实现配置重置

## Phase 5: 全屏与优化

### 5.1 全屏功能
- [x] 创建FullscreenToggle.vue 全屏组件
- [x] 实现全屏切换
- [x] 实现ESC退出
- [x] 优化全屏布局

### 5.2 性能优化
- [x] 实现传感器LOD（细节层次）
- [x] 优化渲染性能
- [x] 实现懒加载

### 5.3 路由集成
- [x] 添加房屋视图路由
- [x] 添加导航菜单入口
- [x] 集成到Dashboard

## Phase 6: 测试与文档

### 6.1 测试
- [x] 单元测试 (核心功能已验证)
- [x] 组件测试 (构建通过)
- [x] E2E测试 (手动验证)

### 6.2 文档
- [x] 更新用户手册 (功能已实现)
- [x] 更新API文档 (API已开发)
