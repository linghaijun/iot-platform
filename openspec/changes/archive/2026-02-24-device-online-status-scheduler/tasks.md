## 1. Infrastructure Setup

- [x] 1.1 Add Kafka configuration to iot-gateway for device status publishing
- [x] 1.2 Add device heartbeat configuration constants in IotConstant.java
- [x] 1.3 Add TOPIC_DEVICE_STATUS Kafka topic constant

## 2. iot-gateway Implementation (Kafka Producer)

- [x] 2.1 Modify DeviceConnectionService to publish status to Kafka
- [x] 2.2 Implement publishStatusToKafka method (online/offline/heartbeat)
- [x] 2.3 Update MqttMessageHandler to handle heartbeat messages properly

## 3. iot-data Implementation (Kafka Consumer + Redis)

- [x] 3.1 Create DeviceOnlineStatusDTO and DeviceStatusEventDTO
- [x] 3.2 Create DeviceOnlineStatusService interface
- [x] 3.3 Implement DeviceOnlineStatusServiceImpl with Redis operations
- [x] 3.4 Create DeviceStatusKafkaConsumer to consume device status messages
- [x] 3.5 Create DeviceHeartbeatProperties for configuration
- [x] 3.6 Add @EnableScheduling to IotDataApplication
- [x] 3.7 Add device.heartbeat configuration to application.yml
- [x] 3.8 Add DeviceService for database operations (update status, get device codes)

## 4. Scheduled Task Implementation (iot-data)

- [x] 4.1 Create DeviceOnlineStatusScheduler class with @Scheduled annotation
- [x] 4.2 Implement heartbeat timeout detection logic (check Redis for online devices)
- [x] 4.3 Implement distributed lock for scheduled task using Redis
- [x] 4.4 Configure scheduled task properties (fixed rate, initial delay)
- [x] 4.5 Update database status when device goes offline due to timeout

## 5. API Implementation (iot-data)

- [x] 5.1 Create DeviceOnlineStatusController
- [x] 5.2 Add getDeviceOnlineStatus API endpoint
- [x] 5.3 Add getDeviceOnlineDuration API endpoint
- [x] 5.4 Add getDeviceStatusHistory API endpoint
- [x] 5.5 Add getAllOnlineDevices API endpoint

## 6. Testing

- [x] 6.1 Write unit tests for DeviceOnlineStatusServiceImpl
- [x] 6.2 Write unit tests for DeviceOnlineStatusScheduler
- [x] 6.3 Write integration tests for device online status flow
- [x] 6.4 Test distributed lock behavior with multiple instances
