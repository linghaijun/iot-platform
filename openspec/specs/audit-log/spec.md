# audit-log Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Audit Log Recording
The system SHALL record all significant operations for audit purposes.

#### Scenario: Log device operation
- **WHEN** administrator creates, updates, or deletes a device
- **AND** operation is logged with user, action, target, timestamp, IP

#### Scenario: Log configuration change
- **WHEN** administrator modifies system configuration
- **AND** change is logged with old value, new value, user

#### Scenario: Log user authentication
- **WHEN** user logs in, logs out, or fails authentication
- **AND** event is logged with user, IP, result

### Requirement: Audit Log Query
The system SHALL provide API for querying audit logs.

#### Scenario: Query audit logs
- **WHEN** administrator queries audit logs with filters (user, action, time range)
- **THEN** matching logs are returned with pagination

#### Scenario: Export audit logs
- **WHEN** administrator exports audit logs
- **THEN** logs are exported in CSV format

### Requirement: Audit Log Retention
The system SHALL maintain audit logs for configured retention period.

#### Scenario: Configure retention period
- **WHEN** administrator sets audit log retention (default 1 year)
- **AND** logs older than retention are automatically purged

### Requirement: Sensitive Data Masking
The system SHALL mask sensitive data in audit logs.

#### Scenario: Mask password
- **WHEN** password is logged during authentication
- **THEN** password is masked before storage

