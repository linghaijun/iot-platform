# kafka-influxdb-consumer Specification

## Purpose
Kafka 消费者服务，从指定 Topic 消费设备遥测数据并存储到 InfluxDB 时序数据库。

## ADDED Requirements

### Requirement: Kafka Consumer Configuration
The system SHALL establish Kafka consumer connection with configurable bootstrap servers, group ID, and topic subscription.

#### Scenario: Successful consumer startup
- **WHEN** system starts with valid Kafka configuration
- **THEN** consumer connects to Kafka brokers
- **AND** consumer subscribes to configured topic
- **AND** consumer joins the consumer group

#### Scenario: Consumer group rebalance
- **WHEN** a new consumer instance joins or leaves the consumer group
- **THEN** partitions are reassigned among group members
- **AND** each partition is consumed by exactly one consumer in the group

### Requirement: Telemetry Data Consumption
The system SHALL consume telemetry data messages from Kafka topic and parse them into TelemetryData objects.

#### Scenario: Consume single message
- **WHEN** a valid telemetry message is received from Kafka topic `iot.raw`
- **THEN** message is deserialized to List<TelemetryData>
- **AND** each TelemetryData contains deviceId, pointId, value, quality, and timestamp

#### Scenario: Consume batch messages
- **WHEN** multiple messages are available in Kafka
- **THEN** consumer fetches up to max-poll-records messages in one poll
- **AND** all messages are processed as a batch

#### Scenario: Handle invalid message format
- **WHEN** a message cannot be deserialized to TelemetryData
- **THEN** error is logged with message content
- **AND** message is skipped without blocking other messages

### Requirement: InfluxDB Data Persistence
The system SHALL write consumed telemetry data to InfluxDB using the existing InfluxDBService.

#### Scenario: Write telemetry to InfluxDB
- **WHEN** telemetry data is successfully parsed
- **THEN** data is written to InfluxDB via InfluxDBService.writePoints()
- **AND** write operation uses configured bucket and organization

#### Scenario: Batch write optimization
- **WHEN** multiple telemetry records are consumed in one batch
- **THEN** all records are written in a single batch request to InfluxDB
- **AND** batch write performance is logged

### Requirement: Error Handling and Retry
The system SHALL implement error handling with retry mechanism for transient failures.

#### Scenario: InfluxDB write failure retry
- **WHEN** InfluxDB write fails due to connection or timeout error
- **THEN** system retries the operation up to 3 times with exponential backoff
- **AND** if all retries fail, error is logged with full context

#### Scenario: Kafka consumer error
- **WHEN** Kafka consumer encounters an error
- **THEN** consumer attempts to reconnect
- **AND** error is logged for monitoring

### Requirement: Consumer Metrics and Monitoring
The system SHALL expose consumer metrics for monitoring and alerting.

#### Scenario: Consumer lag monitoring
- **WHEN** consumer is running
- **THEN** consumer lag is logged periodically
- **AND** lag exceeding threshold triggers warning log

#### Scenario: Processing metrics
- **WHEN** messages are processed
- **THEN** processing count and latency are recorded
- **AND** metrics are available for monitoring systems
