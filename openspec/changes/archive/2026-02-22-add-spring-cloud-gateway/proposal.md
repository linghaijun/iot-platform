## Why

当前项目缺少统一的 API 网关服务，前端需要直接访问各个后端微服务，存在以下问题：
- 前端需要配置多个服务地址，管理复杂
- 缺少统一的认证入口，每个服务需要单独处理 JWT 验证
- 缺少统一的限流、熔断、日志等治理能力
- 跨域问题需要在每个服务单独配置

现有的 `iot-gateway` 模块是设备协议适配网关（处理 MQTT、TCP、UDP 等设备连接），不是 API 网关。需要新增一个 Spring Cloud Gateway 服务作为统一的后端 API 入口。

## What Changes

- 新增 `iot-api-gateway` Spring Cloud Gateway 服务模块
- 配置路由规则，代理所有后端微服务接口
- 集成 JWT 认证过滤器，统一处理认证逻辑
- 配置 CORS 全局设置
- 配置限流和熔断策略
- 前端请求统一通过 API 网关转发

## Capabilities

### New Capabilities
- `spring-cloud-gateway`: Spring Cloud Gateway API 网关服务，提供统一的后端接口代理、认证、限流、熔断等能力

### Modified Capabilities
- `api-gateway`: 更新现有规范，明确实现方式为 Spring Cloud Gateway

## Impact

- **新增模块**: `backend/iot-api-gateway/`
- **修改文件**: `backend/pom.xml` 添加新模块
- **服务端口**: API 网关默认端口 9000
- **路由配置**:
  - `/api/auth/**` -> iot-auth (8085)
  - `/api/device/**` -> iot-device (8081)
  - `/api/data/**` -> iot-data (8082)
  - `/api/alert/**` -> iot-alert (8087)
  - `/api/point/**` -> iot-point (8083)
- **前端配置**: 更新 VITE_API_BASE_URL 指向 API 网关地址
