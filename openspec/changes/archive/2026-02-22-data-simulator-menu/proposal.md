## Why

IoT 平台后端已实现数据模拟器功能（iot-simulator 模块），但前端尚未集成。用户无法通过 Web 界面操作模拟器，需要在前端添加数据模拟器菜单和页面，实现模拟器的可视化管理。

## What Changes

- 在前端侧边栏添加「数据模拟」菜单项
- 创建数据模拟器管理页面，包含：
  - 模拟器状态展示（运行/停止）
  - 设备类型选择，按设备类型进行模拟
  - 点位选择器，从设备类型点位中选择要模拟的点位
  - 模拟参数配置（设备数量、数据频率、点位值范围）
  - 启动/停止/暂停控制按钮
  - 模拟设备列表及状态
- 创建前端 API 接口对接后端模拟器服务
- 配置 API 网关路由

## Capabilities

### New Capabilities

无新增 capability。

### Modified Capabilities

- `data-simulator`: 扩展需求，增加前端界面集成相关的要求。原有 spec 仅描述后端功能，现需补充前端交互界面的需求。

## Impact

- **前端代码**：
  - `frontend/iot-web/src/router/index.ts` - 添加模拟器路由
  - `frontend/iot-web/src/views/layout/index.vue` - 添加侧边栏菜单项
  - `frontend/iot-web/src/views/simulator/index.vue` - 新建模拟器管理页面
  - `frontend/iot-web/src/api/simulator.ts` - 新建模拟器 API 接口
- **后端代码**：
  - `backend/iot-api-gateway/src/main/resources/application.yml` - 添加模拟器服务路由
  - `backend/iot-simulator/src/main/java/com/iot/simulator/controller/SimulatorController.java` - 修正 API 路径格式
- **依赖**：无新增依赖
