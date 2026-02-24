## 1. 组件开发

- [x] 1.1 创建 `House3DMini.vue` 组件，包含精简版 3D 场景
- [x] 1.2 在 `House3DMini.vue` 中复用 `HouseModel.vue` 组件
- [x] 1.3 在 `House3DMini.vue` 中复用 `SensorMarker.vue` 组件
- [x] 1.4 在 `House3DMini.vue` 中复用 `SensorHoverCard.vue` 组件
- [x] 1.5 实现传感器点击跳转到完整 3D 页面功能

## 2. Dashboard 页面修改

- [x] 2.1 在 `dashboard/index.vue` 添加视图切换状态管理
- [x] 2.2 在实时数据监控区域标题栏添加 Tab 切换按钮
- [x] 2.3 实现折线图视图和 3D 视图的切换逻辑
- [x] 2.4 集成 `House3DMini.vue` 组件到 dashboard 页面
- [x] 2.5 添加"查看完整视图"导航按钮

## 3. 数据集成

- [x] 3.1 在 dashboard 中添加 3D 房屋数据获取逻辑
- [x] 3.2 实现 3D 视图切换时的懒加载数据获取
- [x] 3.3 集成 30 秒自动刷新机制到 3D 视图
- [x] 3.4 实现切换回折线图时释放 3D 资源

## 4. 测试验证

- [x] 4.1 测试视图切换功能正常工作
- [x] 4.2 测试 3D 场景渲染和交互
- [x] 4.3 测试传感器悬停和点击功能
- [x] 4.4 测试自动刷新数据更新
- [x] 4.5 测试资源释放和内存管理
