## 1. Infrastructure Setup

- [x] 1.1 Set up project directories (backend/, frontend/)
- [x] 1.2 Create backend parent POM with dependencies
- [x] 1.3 Create iot-common module (utilities, constants, exceptions)
- [x] 1.4 Configure MySQL database schema
- [x] 1.5 Configure InfluxDB bucket and retention policy
- [x] 1.6 Set up Kafka topics (iot.raw, iot.processed, iot.alert)
- [x] 1.7 Configure MQTT Broker (EMQX/Mosquitto)

## 2. Core Backend Modules

- [x] 2.1 Implement iot-api (API Gateway with Spring Cloud Gateway)
- [x] 2.2 Implement iot-auth (JWT authentication, RBAC)
- [x] 2.3 Implement iot-config (configuration center)
- [x] 2.4 Implement iot-audit (audit logging)

## 3. Device Management

- [x] 3.1 Create device_type table and CRUD API
- [x] 3.2 Create device table and CRUD API
- [x] 3.3 Implement device group management
- [x] 3.4 Implement device location management
- [x] 3.5 Implement device authentication (API Key)

## 4. Point Configuration

- [x] 4.1 Create device_type_point table
- [x] 4.2 Create device_point table (instance override)
- [x] 4.3 Implement point template CRUD API
- [x] 4.4 Implement point access control
- [x] 4.5 Implement point history tracking

## 5. Data Storage

- [x] 5.1 Implement InfluxDB client integration
- [x] 5.2 Implement telemetry data write API
- [x] 5.3 Implement data query API (latest, historical, aggregated)
- [x] 5.4 Configure data retention and downsampling
- [x] 5.5 Implement device shadow storage

## 6. IoT Gateway

- [x] 6.1 Implement MQTT client with Spring Integration
- [x] 6.2 Implement device connection management
- [x] 6.3 Implement topic subscription and message parsing
- [x] 6.4 Implement command delivery to devices
- [x] 6.5 Implement heartbeat processing

## 7. Protocol Adapter

- [x] 7.1 Create protocol adapter framework
- [x] 7.2 Implement HTTP protocol handler
- [x] 7.3 Implement WebSocket protocol handler
- [x] 7.4 Implement TCP/UDP protocol handlers

## 8. Monitoring & Alert

- [x] 8.1 Create alert_rule table and CRUD API
- [x] 8.2 Implement threshold alert evaluation
- [x] 8.3 Implement trend alert evaluation
- [x] 8.4 Implement offline alert detection
- [x] 8.5 Implement alert notification (email, SMS, webhook)
- [x] 8.6 Implement alert acknowledgment workflow
- [x] 8.7 Implement alert history and statistics

## 9. Data Forward

- [x] 9.1 Create forwarding_rule table
- [x] 9.2 Implement Kafka forwarder
- [x] 9.3 Implement HTTP webhook forwarder
- [x] 9.4 Implement data filtering
- [x] 9.5 Implement data transformation

## 10. Reporting

- [x] 10.1 Create report_template table
- [x] 10.2 Implement report generation engine
- [x] 10.3 Implement PDF export
- [x] 10.4 Implement Excel export
- [x] 10.5 Implement scheduled reports

## 11. Simulator

- [x] 11.1 Create simulator module
- [x] 11.2 Implement device template configuration
- [x] 11.3 Implement data pattern generators
- [x] 11.4 Implement event simulation (online/offline)
- [x] 11.5 Implement simulator control API

## 12. Frontend - Core

- [x] 12.1 Set up Vue 3 + Vite project
- [x] 12.2 Configure shadcn/ui components
- [x] 12.3 Set up Vue Router
- [x] 12.4 Set up Pinia state management
- [x] 12.5 Implement authentication pages (login, logout)
- [x] 12.6 Implement layout (sidebar, header, content)

## 13. Frontend - Device Management

- [x] 13.1 Device list page with search/filter
- [x] 13.2 Device detail page
- [x] 13.3 Device type management
- [x] 13.4 Device group management

## 14. Frontend - Dashboard

- [x] 14.1 Dashboard layout with widget grid
- [x] 14.2 Real-time line chart widget
- [x] 14.3 Gauge chart widget
- [x] 14.4 Table widget
- [x] 14.5 Map widget
- [x] 14.6 Dashboard sharing

## 15. Frontend - Alert

- [x] 15.1 Alert rule management page
- [x] 15.2 Active alerts page
- [x] 15.3 Alert history page
- [x] 15.4 Alert statistics page

## 16. Frontend - Report & Settings

- [x] 16.1 Report template management
- [x] 16.2 Report generation/download
- [x] 16.3 User management (admin)
- [x] 16.4 Role & permission management
- [x] 16.5 System settings

## 17. Testing & Deployment

- [x] 17.1 Write unit tests for core modules
- [x] 17.2 Write integration tests for APIs
- [x] 17.3 Create Docker Compose for local dev
- [x] 17.4 Create deployment configurations
- [x] 17.5 Performance testing
