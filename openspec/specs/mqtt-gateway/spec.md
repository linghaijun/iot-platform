# mqtt-gateway Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: MQTT Broker Connection Management
The MQTT Gateway SHALL establish and maintain connection to the MQTT Broker using configurable broker address, port, username, and password.

#### Scenario: Successful broker connection
- **WHEN** system starts with valid MQTT broker configuration
- **THEN** Gateway connects to the broker and maintains persistent connection
- **AND** Connection status is reported as "Connected"

#### Scenario: Broker connection lost
- **WHEN** MQTT broker becomes unreachable
- **THEN** Gateway SHALL attempt reconnection with exponential backoff
- **AND** Connection status is reported as "Disconnected"
- **AND** Reconnection attempts continue until successful

### Requirement: Device MQTT Connection
The Gateway SHALL accept MQTT client connections from IoT devices using username/password authentication.

#### Scenario: Device connects with valid credentials
- **WHEN** device connects with valid client ID, username, and password
- **THEN** Gateway accepts the connection and registers device as online
- **AND** Device can publish messages to assigned topics

#### Scenario: Device connects with invalid credentials
- **WHEN** device connects with invalid username or password
- **THEN** Gateway rejects the connection
- **AND** Connection attempt is logged as failed

### Requirement: Device Data Reception
The Gateway SHALL receive telemetry data from devices via MQTT topics and forward to internal processing pipeline.

#### Scenario: Device publishes telemetry data
- **WHEN** device publishes JSON payload to topic `iot/{deviceId}/telemetry`
- **THEN** Gateway parses the payload
- **AND** Valid data is forwarded to Kafka topic `iot.raw`
- **AND** Invalid payload is logged with error details

#### Scenario: Device publishes heartbeat
- **WHEN** device publishes heartbeat message to topic `iot/{deviceId}/heartbeat`
- **THEN** Gateway updates device last seen timestamp
- **AND** Device remains marked as online

### Requirement: MQTT Topic Management
The Gateway SHALL support configurable MQTT topic patterns for device communication.

#### Scenario: Default topic pattern
- **WHEN** system uses default topic configuration
- **THEN** Telemetry topic pattern is `iot/{deviceId}/telemetry`
- **AND** Heartbeat topic pattern is `iot/{deviceId}/heartbeat`
- **AND** Command topic pattern is `iot/{deviceId}/command`

#### Scenario: Custom topic pattern
- **WHEN** administrator configures custom topic pattern
- **THEN** Gateway uses the custom pattern for all device communications
- **AND** Old pattern is deprecated but still supported during transition

### Requirement: Device Command Delivery
The Gateway SHALL deliver commands to devices via MQTT and receive acknowledgments.

#### Scenario: Send command to device
- **WHEN** backend sends command payload to device via API
- **THEN** Gateway publishes command to topic `iot/{deviceId}/command`
- **AND** Gateway subscribes to response topic `iot/{deviceId}/response`
- **AND** Command status is tracked until response received or timeout

#### Scenario: Command timeout
- **WHEN** device does not acknowledge command within configured timeout (default 30s)
- **THEN** Command is marked as failed
- **AND** Timeout event is logged

