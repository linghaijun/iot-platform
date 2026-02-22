## Context

当前 IoT 平台采用微服务架构，包含以下后端服务：
- `iot-auth` (8085): 认证授权服务
- `iot-device` (8081): 设备管理服务
- `iot-data` (8082): 数据服务
- `iot-alert` (8087): 告警服务
- `iot-point` (8083): 测点配置服务

前端目前直接访问各服务接口，缺少统一的 API 入口。现有的 `iot-gateway` 是设备协议适配网关（处理 MQTT、TCP、UDP），不是 API 网关。

项目已使用 Spring Boot 3.2.1 和 Spring Cloud 2023.0.0，可直接使用 Spring Cloud Gateway。

## Goals / Non-Goals

**Goals:**
- 新增 Spring Cloud Gateway 服务作为统一 API 入口
- 配置路由规则代理所有后端微服务
- 集成 JWT 认证过滤器
- 配置全局 CORS
- 配置限流策略

**Non-Goals:**
- 不实现服务注册发现（Nacos/Eureka），使用固定地址配置
- 不实现灰度发布、金丝雀部署等高级功能
- 不修改现有后端服务的认证逻辑

## Decisions

### 1. 使用 Spring Cloud Gateway 而非 Zuul

**选择**: Spring Cloud Gateway

**理由**:
- Spring Cloud Zuul 已进入维护模式，不再推荐使用
- Spring Cloud Gateway 基于 Spring WebFlux，性能更好
- 与现有 Spring Boot 3.x + Spring Cloud 2023.x 版本兼容

### 2. 认证过滤器实现方式

**选择**: 自定义 GatewayFilter

**理由**:
- 需要解析 JWT 并传递用户信息到后端服务
- 复用 iot-auth 中的 JWT 配置和工具类
- 白名单路径（登录、注册等）不需要认证

**白名单路径**:
- `/api/auth/login` - 登录
- `/api/auth/register` - 注册
- `/api/auth/refresh` - 刷新令牌
- `/actuator/**` - 健康检查

### 3. 限流策略

**选择**: 基于 IP 的令牌桶限流

**理由**:
- Spring Cloud Gateway 内置 RequestRateLimiter
- 使用 Redis 存储限流计数器
- 默认配置: 每秒 100 请求，突发 200 请求

### 4. 路由配置方式

**选择**: YAML 配置文件

**理由**:
- 项目规模较小，服务数量有限
- 配置文件方式简单直观
- 后续可扩展为动态配置

### 5. 端口选择

**选择**: 9000

**理由**:
- 避免与现有服务端口冲突（8080-8087 已被占用）
- 9000 是常用的 API 网关端口

## Risks / Trade-offs

| 风险 | 缓解措施 |
|------|----------|
| 单点故障 | 可部署多实例 + Nginx 负载均衡 |
| 网关性能瓶颈 | Spring WebFlux 非阻塞模型，支持高并发 |
| JWT 密钥同步 | 网关与 auth 服务使用相同密钥配置 |
| 服务地址变更 | 后续可引入 Nacos 服务发现 |

## Migration Plan

1. 部署 iot-api-gateway 服务
2. 前端配置 VITE_API_BASE_URL 指向网关地址
3. 验证各接口路由正常
4. 逐步下线前端对各服务的直接访问

## Open Questions

- 是否需要引入 Nacos 作为服务注册中心？（当前使用固定地址，后续可扩展）
- 是否需要网关层面的权限校验？（当前只做认证，权限由各服务处理）
