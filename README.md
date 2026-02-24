# IoT Platform

工业物联网平台 - 设备管理、数据采集、实时监控与告警系统

## 功能特性

### 核心功能

- **设备管理** - 支持设备类型、分组、位置管理，设备在线状态实时监控
- **测点配置** - 灵活的数据点模板和实例配置，支持数据精度设置
- **多协议接入** - MQTT、HTTP、WebSocket、TCP、UDP
- **时序数据存储** - InfluxDB 高效存储海量数据
- **实时告警** - 阈值/趋势/离线告警规则
- **数据转发** - Kafka、HTTP Webhook
- **报表生成** - PDF/Excel 导出
- **RBAC 权限** - 基于角色的访问控制

### 前端功能模块

| 模块 | 功能描述 |
|------|----------|
| 仪表盘 | 设备统计概览、实时数据监控、最新告警、在线设备列表 |
| 3D房屋监控 | 三维可视化房屋模型，传感器位置标注，实时数据悬浮显示 |
| 设备管理 | 设备列表、设备详情、设备分组、设备类型管理 |
| 数据模拟 | 多实例模拟器配置、设备数据模拟、MQTT数据发布 |
| 告警管理 | 告警规则配置、告警记录查询、告警统计分析 |
| 报表管理 | 数据报表生成、导出PDF/Excel |
| 系统设置 | 用户管理、角色权限、系统配置 |

## 系统截图

### 仪表盘

![仪表盘](./images/仪表盘.png)

仪表盘展示设备统计概览，包括：
- 设备总数、在线数、离线数、告警数统计卡片
- 3D房屋模型实时监控预览
- 设备状态分布饼图
- 最新告警列表
- 在线设备列表

### 3D房屋监控

![3D房屋](./images/3d房屋.png)

3D可视化房屋监控功能：
- 三维房屋模型展示，支持旋转、缩放
- 传感器位置标注，不同类型传感器图标区分
- 悬浮显示传感器实时数据
- 区域划分（客厅、卧室、厨房、卫生间）
- 设备在线/离线/告警状态颜色标识
- 全屏模式支持

### 设备管理

![设备管理](./images/设备管理.png)

设备管理功能：
- 设备列表展示，支持搜索、筛选
- 设备状态实时更新
- 设备分组管理
- 设备类型配置

### 设备详情

![设备详情1](./images/设备详情1.png)

![设备详情2](./images/设备详情2.png)

设备详情页面功能：
- 设备基本信息展示
- 测点配置管理
- 实时数据卡片
- 历史数据图表
- 数据精度格式化显示

## 技术栈

### 后端
- Java 17 + Spring Boot 3.2
- Spring Cloud Gateway
- MyBatis-Plus
- InfluxDB 2.7
- Kafka 3.6
- EMQX MQTT Broker
- MySQL 8.0

### 前端
- Vue 3 + TypeScript
- Vite
- Tailwind CSS
- ECharts
- Pinia
- TresJS (Three.js Vue封装)

## 快速开始

### 前置要求

- JDK 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose

### 1. 启动基础设施服务

```bash
cd iot
docker-compose up -d
```

服务启动后会创建：
- MySQL: `localhost:3306` (root/root123456)
- InfluxDB: `localhost:8086` (admin/admin123456)
- Kafka: `localhost:9092`
- MQTT: `localhost:1883` (emqx/public)
- Redis: `localhost:6379`

### 2. 初始化数据库

MySQL 容器启动时会自动执行 `backend/sql/iot-platform.sql`

或手动执行：
```bash
mysql -h localhost -u root -proot123456 < backend/sql/iot-platform.sql
```

### 3. 编译后端

```bash
cd backend
mvn clean install -DskipTests
```

### 4. 启动后端服务

```bash
# 启动 API Gateway
cd iot-api
java -jar target/iot-api-1.0.0-SNAPSHOT.jar

# 启动设备服务 (新终端)
cd iot-device
java -jar target/iot-device-1.0.0-SNAPSHOT.jar

# 启动数据服务 (新终端)
cd iot-data
java -jar target/iot-data-1.0.0-SNAPSHOT.jar
```

### 5. 安装前端依赖

```bash
cd frontend/iot-web
npm install
```

### 6. 启动前端

```bash
npm run dev
```

访问 `http://localhost:3000`

默认账号：`admin` / `admin123`

## 服务端口

| 服务 | 端口 |
|------|------|
| API Gateway | 8080 |
| 设备服务 | 8081 |
| 数据服务 | 8082 |
| 告警服务 | 8087 |
| 前端 | 3000 |
| MySQL | 3306 |
| InfluxDB | 8086 |
| Kafka | 9092 |
| MQTT | 1883 |
| Redis | 6379 |

## 项目结构

```
backend/
├── iot-parent/           # 父 POM
├── iot-common/          # 公共模块
├── iot-api/             # API 网关
├── iot-auth/            # 认证服务
├── iot-device/          # 设备管理、测点配置
├── iot-data/            # 数据存储
├── iot-gateway/         # IoT 网关
├── iot-alert/           # 告警服务
├── iot-forward/          # 数据转发
├── iot-report/          # 报表服务
├── iot-simulator/       # 数据模拟器
└── sql/                 # 数据库脚本

frontend/iot-web/         # Vue 3 前端
├── src/
│   ├── api/             # API 接口
│   ├── router/          # 路由配置
│   ├── stores/          # Pinia 状态管理
│   ├── views/           # 页面组件
│   │   ├── dashboard/   # 仪表盘
│   │   │   └── house3d/ # 3D房屋监控
│   │   ├── devices/     # 设备管理
│   │   ├── simulator/   # 数据模拟
│   │   ├── alerts/      # 告警管理
│   │   ├── reports/     # 报表管理
│   │   └── settings/    # 系统设置
│   └── utils/           # 工具函数

deployments/
└── kubernetes/          # K8s 部署配置

docker-compose.yml       # 本地开发环境
```

## MQTT 主题

- 遥测数据: `iot/{deviceId}/telemetry`
- 心跳: `iot/{deviceId}/heartbeat`
- 命令下发: `iot/{deviceId}/command`
- 命令响应: `iot/{deviceId}/response`

## API 示例

### 设备注册
```bash
curl -X POST http://localhost:8080/api/v1/devices \
  -H "Content-Type: application/json" \
  -d '{
    "deviceName": "温度传感器-A01",
    "deviceCode": "TEMP-001",
    "deviceTypeId": 1
  }'
```

### 上报数据
```bash
curl -X POST http://localhost:8080/api/v1/telemetry \
  -H "Content-Type: application/json" \
  -d '{
    "deviceId": "1",
    "deviceCode": "TEMP-001",
    "pointId": "temperature",
    "value": 25.6,
    "timestamp": 1705312200000
  }'
```

## 开发

```bash
# 运行所有单元测试
mvn test

# 运行特定模块测试
mvn test -pl iot-device
```

## 部署

### Docker Compose (生产)

```bash
docker-compose -f docker-compose.yml up -d --build
```

### Kubernetes

```bash
kubectl apply -f deployments/kubernetes/
```

## 许可证

MIT License
