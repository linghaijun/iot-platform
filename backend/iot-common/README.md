# IoT Common - 公共模块

## 模块概述

`iot-common` 是 IoT 平台的公共基础模块，提供各微服务共享的基础组件和工具类。

## 核心功能

### 1. 常量定义 (constant)

`IotConstant` 类定义了平台全局常量：

| 常量类 | 说明 |
|--------|------|
| `Device` | 设备相关常量：MQTT Topic 模板、状态、心跳超时等 |
| `Kafka` | Kafka Topic 常量：原始数据、处理后数据、告警主题 |
| `InfluxDB` | InfluxDB 存储常量：Bucket、Measurement 名称 |
| `Alert` | 告警常量：严重程度、告警状态 |
| `Point` | 测点常量：数据类型、访问模式、数据质量 |

### 2. 异常处理 (exception)

- `BusinessException`：业务异常封装类，用于统一异常处理

### 3. 分页组件 (page)

- `PageRequest`：分页请求参数封装
- `PageResult`：分页结果封装

### 4. 统一响应 (result)

- `Result`：统一 API 响应封装，包含状态码、消息、数据

## 使用方式

其他模块通过 Maven 依赖引入：

```xml
<dependency>
    <groupId>com.iot</groupId>
    <artifactId>iot-common</artifactId>
</dependency>
```

## 技术栈

- Java 17
- Spring Boot 3.2.1
- Lombok
