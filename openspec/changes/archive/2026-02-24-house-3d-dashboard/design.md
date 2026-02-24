## 技术方案

### 技术选型

#### 3D渲染引擎
选择 **TresJS** (Vue 3的Three.js封装) 作为3D渲染引擎：
- 与现有Vue 3技术栈完美集成
- 提供声明式的3D场景编写方式
- 支持Three.js的全部功能
- 社区活跃，文档完善

相关依赖：
- `@tresjs/core` - TresJS核心库
- `@tresjs/cientos` - TresJS官方工具集（包含OrbitControls等）
- `three` - Three.js底层库

#### 房屋模型方案
采用程序化生成房屋模型：
- 使用Three.js的几何体API构建房屋结构
- 支持墙壁、地板、屋顶等基本元素
- 可配置房间布局
- 轻量级，无需加载外部模型文件

### 架构设计

#### 前端组件结构

```
src/views/dashboard/
├── house3d/
│   ├── index.vue                    # 3D房屋布局主页面
│   ├── components/
│   │   ├── HouseScene.vue           # 3D场景组件
│   │   ├── HouseModel.vue           # 房屋模型组件
│   │   ├── SensorMarker.vue         # 传感器标记组件
│   │   ├── SensorPopup.vue          # 传感器弹窗组件
│   │   ├── SensorConfigPanel.vue    # 传感器配置面板
│   │   └── FullscreenToggle.vue     # 全屏切换组件
│   └── composables/
│       ├── useHouseScene.ts         # 场景控制逻辑
│       ├── useSensorPosition.ts     # 传感器位置管理
│       └── useRealtimeData.ts       # 实时数据订阅
```

#### 数据模型扩展

**Device实体扩展**：
```typescript
interface Device {
  id: number;
  deviceName: string;
  deviceCode: string;
  // ... 现有字段
  positionX: number | null;    // 3D空间X坐标
  positionY: number | null;    // 3D空间Y坐标
  positionZ: number | null;    // 3D空间Z坐标
  showInHouse: boolean;        // 是否在房屋视图中展示
}
```

**DevicePoint扩展**：
```typescript
interface DevicePoint {
  id: number;
  deviceId: number;
  pointIdentifier: string;
  pointName: string;
  // ... 现有字段
  showInHouse: boolean;        // 是否在房屋视图中展示
  displayOrder: number;        // 展示顺序
}
```

### API设计

#### 新增API端点

| 方法 | 端点 | 描述 |
|------|------|------|
| PUT | `/v1/devices/{id}/position` | 更新设备位置 |
| PUT | `/v1/devices/{id}/house-display` | 更新设备房屋展示配置 |
| PUT | `/v1/device-points/{id}/house-display` | 更新测点房屋展示配置 |
| GET | `/v1/devices/house-view` | 获取房屋视图中的所有设备及其测点数据 |

### 实时数据方案

复用现有的WebSocket连接：
- 通过Device Shadow获取设备最新状态
- 定时轮询更新（30秒间隔）
- 未来可扩展为WebSocket推送

### 交互设计

#### 3D场景交互
- **旋转**：鼠标左键拖拽
- **缩放**：鼠标滚轮
- **平移**：鼠标右键拖拽
- **重置视角**：双击或按钮

#### 传感器交互
- **悬停**：显示传感器名称和主要数据
- **点击**：展开详细数据面板
- **拖拽**：配置模式下可调整位置

#### 全屏模式
- 点击全屏按钮进入全屏
- ESC键退出全屏
- 全屏模式下隐藏其他UI元素

### 数据库变更

#### device表新增字段
```sql
ALTER TABLE device ADD COLUMN position_x DECIMAL(10,2) DEFAULT NULL;
ALTER TABLE device ADD COLUMN position_y DECIMAL(10,2) DEFAULT NULL;
ALTER TABLE device ADD COLUMN position_z DECIMAL(10,2) DEFAULT NULL;
ALTER TABLE device ADD COLUMN show_in_house TINYINT(1) DEFAULT 1;
```

#### device_point表新增字段
```sql
ALTER TABLE device_point ADD COLUMN show_in_house TINYINT(1) DEFAULT 1;
ALTER TABLE device_point ADD COLUMN display_order INT DEFAULT 0;
```

### 实现步骤

1. **Phase 1: 基础设施**
   - 安装TresJS依赖
   - 创建基础3D场景组件
   - 实现房屋模型渲染

2. **Phase 2: 传感器展示**
   - 实现传感器标记组件
   - 集成实时数据展示
   - 实现交互弹窗

3. **Phase 3: 配置功能**
   - 实现位置配置功能
   - 实现测点展示配置
   - 后端API开发

4. **Phase 4: 优化完善**
   - 全屏模式实现
   - 性能优化
   - 用户体验优化
