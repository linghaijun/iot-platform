## Context

当前 IoT 平台的前端应用使用 Vue 3 + TypeScript + Tailwind CSS 技术栈，侧边菜单位于 [layout/index.vue](file:///Users/kris/Documents/code/trae/iot/frontend/iot-web/src/views/layout/index.vue) 中，固定宽度为 `w-64`（256px）。菜单包含：
- 顶部 Logo 区域（高度 64px）
- 中间导航菜单区域（可滚动）
- 底部用户信息区域

用户状态管理使用 Pinia store（`useUserStore`），目前没有专门用于 UI 状态的 store。

## Goals / Non-Goals

**Goals:**
- 实现侧边菜单的收缩/展开功能，收缩状态下仅显示图标
- 支持收缩状态的本地持久化，刷新页面后保持用户偏好
- 收缩状态下支持鼠标悬停临时展开
- 提供平滑的过渡动画效果
- 保持现有菜单功能和样式的一致性

**Non-Goals:**
- 不涉及移动端响应式适配（当前仅考虑桌面端）
- 不修改菜单项的权限控制逻辑
- 不改变现有的路由结构

## Decisions

### 1. 状态管理方案

**决定**: 使用 Vue Composition API 的 `ref` + `localStorage` 直接管理收缩状态，不创建独立的 Pinia store。

**理由**:
- 收缩状态仅影响 layout 组件，不需要跨组件共享
- 使用 `ref` + `watchEffect` 可以简化实现，避免引入额外复杂度
- 如果未来需要扩展 UI 状态管理，可以再迁移到 Pinia store

**替代方案**:
- 创建 `useLayoutStore` Pinia store：过度设计，当前需求不需要
- 使用 `provide/inject`：增加了组件间的耦合度

### 2. 收缩状态下的宽度

**决定**: 收缩状态下侧边菜单宽度为 `w-16`（64px），仅容纳图标。

**理由**:
- 标准图标尺寸为 20px（w-5 h-5），加上内边距和圆角，64px 足够显示
- 与展开状态 256px 形成明显对比，用户能清晰感知状态变化
- 符合常见侧边栏收缩设计的宽度比例

### 3. 悬停展开的实现方式

**决定**: 收缩状态下，鼠标悬停时使用 CSS `:hover` 伪类配合 `group` 类实现临时展开，不使用 JavaScript。

**理由**:
- 纯 CSS 实现性能更好，无需额外的状态管理
- Tailwind CSS 的 `group-hover:` 修饰符原生支持此功能
- 实现简单，代码量少

**实现方式**:
```html
<aside class="w-16 hover:w-64 transition-all duration-300 group">
  <!-- 收缩状态下 hover 时展开 -->
</aside>
```

### 4. 切换按钮位置和样式

**决定**: 切换按钮放置在侧边菜单底部，用户信息区域下方，使用双箭头图标。

**理由**:
- 底部位置不干扰顶部 Logo 和中间导航区域
- 与用户信息区域形成自然的视觉分组
- 双箭头图标（`«` / `»`）直观表示展开/收缩方向

### 5. 动画过渡方案

**决定**: 使用 CSS `transition-all` 配合 `duration-300`（300ms）实现平滑过渡。

**理由**:
- 300ms 是推荐的 UI 动画时长，既不会太快看不清，也不会太慢影响体验
- `transition-all` 确保宽度、内边距、透明度等属性同步过渡
- Tailwind CSS 原生支持，无需额外 CSS

### 6. localStorage 键名

**决定**: 使用 `iot-sidebar-collapsed` 作为 localStorage 键名。

**理由**:
- 明确的命名空间前缀 `iot-` 避免与其他应用冲突
- 语义清晰，便于调试和维护

## Risks / Trade-offs

### Risk 1: 悬停展开可能误触发

**风险**: 用户在收缩状态下操作主内容区域时，鼠标可能意外经过侧边菜单导致展开。

**缓解措施**:
- 设置合理的悬停延迟（如 100ms）再触发展开
- 展开动画使用 `ease-out` 缓动，让用户有时间反应

### Risk 2: localStorage 不可用

**风险**: 某些浏览器环境（如隐私模式）可能禁用 localStorage。

**缓解措施**:
- 使用 try-catch 包裹 localStorage 操作
- 如果 localStorage 不可用，回退到默认展开状态，不影响功能使用

### Risk 3: 过渡动画性能

**风险**: 在低性能设备上，动画可能导致卡顿。

**缓解措施**:
- 使用 CSS transform 和 opacity 进行动画，利用 GPU 加速
- 避免在动画过程中触发布局重排
- 可考虑添加 `@media (prefers-reduced-motion)` 媒体查询，为需要减少动画的用户禁用过渡效果

## Migration Plan

此功能为增量添加，无需数据迁移或服务端变更。

**部署步骤**:
1. 修改 `layout/index.vue`，添加收缩状态管理和相关样式
2. 测试展开/收缩切换功能
3. 测试 localStorage 持久化
4. 测试悬停展开功能
5. 验证不同浏览器兼容性

**回滚策略**:
- 如发现问题，可快速移除收缩相关代码，恢复固定宽度菜单
- localStorage 键名独立，不影响其他功能
