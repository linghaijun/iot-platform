# data-forward Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Forwarding Rule Configuration
The system SHALL allow administrators to configure data forwarding rules.

#### Scenario: Create Kafka forwarding rule
- **WHEN** administrator creates forwarding rule with type "Kafka", topic, and bootstrap servers
- **THEN** rule is saved and activated
- **AND** matching data is forwarded to Kafka topic

#### Scenario: Create HTTP webhook forwarding rule
- **WHEN** administrator creates forwarding rule with type "HTTP", URL, method, headers, and body template
- **THEN** rule is saved and activated
- **AND** matching data is sent as HTTP request

### Requirement: Data Filtering
The system SHALL support filtering data before forwarding based on conditions.

#### Scenario: Filter by device
- **WHEN** forwarding rule specifies device filter
- **THEN** only data from matching devices is forwarded

#### Scenario: Filter by point
- **WHEN** forwarding rule specifies point filter
- **THEN** only specified points are included in forwarded data

#### Scenario: Filter by value condition
- **WHEN** forwarding rule specifies value condition
- **AND** data point value meets condition
- **THEN** data is forwarded

### Requirement: Forwarding Transformation
The system SHALL support data transformation before forwarding.

#### Scenario: JSON transformation
- **WHEN** forwarding rule specifies JSON transformation template
- **AND** data is transformed according to template
- **AND** transformed data is sent to destination

### Requirement: Forwarding Status Monitoring
The system SHALL monitor forwarding status and report failures.

#### Scenario: Forwarding failure
- **WHEN** forwarding destination is unreachable
- **THEN** failed messages are queued for retry
- **AND** failure is logged and reported in monitoring

#### Scenario: Forwarding recovery
- **WHEN** forwarding destination becomes available
- **THEN** queued messages are retried
- **AND** success status is reported

