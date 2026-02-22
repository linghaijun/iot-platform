## 1. Configuration

- [x] 1.1 Add Kafka consumer configuration properties to application.yml
- [x] 1.2 Create KafkaConsumerConfig.java with consumer factory and container factory beans

## 2. Core Implementation

- [x] 2.1 Create TelemetryKafkaConsumer.java with @KafkaListener for iot.raw topic
- [x] 2.2 Implement message deserialization and TelemetryData list extraction
- [x] 2.3 Integrate with existing InfluxDBService for batch write

## 3. Error Handling

- [x] 3.1 Configure DefaultErrorHandler with retry policy (3 retries, exponential backoff)
- [x] 3.2 Add error logging and monitoring for failed messages

## 4. Testing

- [x] 4.1 Write unit tests for TelemetryKafkaConsumer
- [x] 4.2 Write integration tests with embedded Kafka
- [x] 4.3 Verify batch consumption and write behavior
