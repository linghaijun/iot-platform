# protocol-adapter Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Protocol Adapter Framework
The system SHALL provide a unified protocol adapter framework that abstracts device communication protocols.

#### Scenario: Adapter registration
- **WHEN** system starts with a new protocol adapter implementation
- **THEN** adapter is automatically registered and available for device connections
- **AND** adapter configuration is loaded from config center

#### Scenario: Protocol selection
- **WHEN** device connects specifying protocol type
- **THEN** system routes connection to appropriate protocol adapter
- **AND** adapter handles all protocol-specific parsing and encoding

### Requirement: TCP Protocol Support
The Gateway SHALL support device connections via raw TCP protocol.

#### Scenario: TCP device connection
- **WHEN** device establishes TCP connection and sends data in specified format
- **THEN** Gateway parses the data according to protocol specification
- **AND** Valid data is forwarded to internal pipeline
- **AND** Invalid data triggers error response

### Requirement: HTTP Protocol Support
The Gateway SHALL support device data submission via HTTP REST API.

#### Scenario: HTTP POST telemetry
- **WHEN** device sends POST request to `/api/device/{deviceId}/telemetry` with JSON body
- **THEN** Gateway validates and processes the data
- **AND** Success response (200) is returned
- **AND** Data is forwarded to processing pipeline

#### Scenario: HTTP invalid payload
- **WHEN** device sends malformed JSON to telemetry endpoint
- **THEN** Gateway returns 400 Bad Request
- **AND** Error message describes the validation failure

### Requirement: WebSocket Protocol Support
The Gateway SHALL support bidirectional WebSocket connections for devices.

#### Scenario: WebSocket connection
- **WHEN** device establishes WebSocket connection to `/ws/device/{deviceId}`
- **THEN** Gateway maintains persistent connection
- **AND** Bidirectional message exchange is supported

### Requirement: UDP Protocol Support
The Gateway SHALL support device data reception via UDP datagrams.

#### Scenario: UDP data reception
- **WHEN** device sends UDP datagram to configured port
- **THEN** Gateway receives and parses the data
- **AND** Valid data is forwarded to processing pipeline
- **AND** Invalid data is logged and discarded

