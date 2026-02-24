## 1. 状态管理

- [x] 1.1 在 layout/index.vue 中添加收缩状态 ref 变量 `isCollapsed`
- [x] 1.2 实现 localStorage 读取逻辑，从 `iot-sidebar-collapsed` 键恢复状态
- [x] 1.3 实现 localStorage 写入逻辑，使用 watchEffect 监听状态变化并持久化
- [x] 1.4 添加 localStorage 操作的 try-catch 错误处理

## 2. 样式调整

- [x] 2.1 修改 aside 元素，添加动态宽度类（展开 w-64 / 收缩 w-16）
- [x] 2.2 添加过渡动画类 `transition-all duration-300`
- [x] 2.3 实现收缩状态下菜单文字标签的隐藏（opacity-0 / overflow-hidden）
- [x] 2.4 添加 group 类支持悬停展开效果

## 3. 切换按钮

- [x] 3.1 在侧边菜单底部添加切换按钮
- [x] 3.2 实现双箭头图标（展开时显示 « 收缩时显示 »）
- [x] 3.3 添加按钮点击事件处理函数 `toggleSidebar`
- [x] 3.4 添加按钮悬停样式和过渡效果
- [x] 3.5 确保按钮支持键盘访问（tabindex 和键盘事件）

## 4. 悬停展开

- [x] 4.1 实现收缩状态下鼠标悬停临时展开功能（使用 Tailwind group-hover）
- [x] 4.2 确保悬停展开时菜单内容完整显示
- [x] 4.3 确保鼠标移出后恢复收缩状态

## 5. 细节优化

- [x] 5.1 调整 Logo 区域在收缩状态下的显示（仅显示图标）
- [x] 5.2 调整用户信息区域在收缩状态下的显示（仅显示头像）
- [x] 5.3 确保菜单项图标在收缩状态下居中显示
- [x] 5.4 添加 `prefers-reduced-motion` 媒体查询支持

## 6. 测试验证

- [x] 6.1 测试展开/收缩切换功能正常工作
- [x] 6.2 测试刷新页面后状态保持
- [x] 6.3 测试悬停展开功能
- [x] 6.4 测试键盘可访问性
- [x] 6.5 测试不同浏览器兼容性（Chrome、Firefox、Safari）
