## 1. 项目初始化

- [x] 1.1 创建 iot-api-gateway 模块目录结构
- [x] 1.2 创建 pom.xml 配置文件
- [x] 1.3 更新父 pom.xml 添加新模块
- [x] 1.4 创建 application.yml 配置文件

## 2. 核心功能实现

- [x] 2.1 创建 IotApiGatewayApplication 启动类
- [x] 2.2 配置路由规则（auth, device, data, alert, point）
- [x] 2.3 实现 JWT 认证过滤器
- [x] 2.4 配置认证白名单路径
- [x] 2.5 配置全局 CORS

## 3. 限流与监控

- [x] 3.1 配置基于 IP 的限流策略
- [x] 3.2 配置 Redis 限流存储
- [x] 3.3 配置请求日志过滤器
- [x] 3.4 配置 Actuator 健康检查端点

## 4. 测试与验证

- [x] 4.1 验证路由转发功能
- [x] 4.2 验证 JWT 认证功能
- [x] 4.3 验证限流功能
- [x] 4.4 验证 CORS 配置
