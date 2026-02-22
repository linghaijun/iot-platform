# monitoring-alert Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Alert Rule Management
The system SHALL allow administrators to create and manage alert rules.

#### Scenario: Create threshold alert rule
- **WHEN** administrator creates alert rule with condition type "threshold", point, operator (>, <, =, >=, <=), and threshold value
- **THEN** rule is saved and activated
- **AND** rule is evaluated when new data arrives

#### Scenario: Create trend alert rule
- **WHEN** administrator creates alert rule with condition type "trend", point, change rate, and time window
- **THEN** rule is saved and scheduled for periodic evaluation

#### Scenario: Create offline alert rule
- **WHEN** administrator creates alert rule for device offline detection
- **THEN** rule monitors device heartbeat
- **AND** alert is triggered when heartbeat timeout is exceeded

### Requirement: Alert Evaluation
The system SHALL evaluate incoming data against active alert rules and trigger alerts when conditions are met.

#### Scenario: Threshold violation detected
- **WHEN** incoming data point value crosses configured threshold
- **THEN** alert is created with severity (Info, Warning, Critical)
- **AND** alert status is set to "Triggered"
- **AND** notification is sent to configured channels

#### Scenario: Alert deduplication
- **WHEN** same alert condition remains true for multiple consecutive evaluations
- **THEN** subsequent triggers are suppressed within configured duration (default 5 minutes)
- **AND** alert is marked as "Ongoing"

#### Scenario: Alert recovery
- **WHEN** alert condition is no longer met (value returns to normal)
- **AND** recovery condition is satisfied (value stable for configured duration)
- **THEN** alert status is updated to "Recovered"
- **AND** recovery notification is sent

### Requirement: Alert Notification
The system SHALL send alert notifications through configured channels.

#### Scenario: Send email notification
- **WHEN** alert is triggered and email channel is configured
- **THEN** email is sent to configured recipients
- **AND** email includes device info, point, value, threshold, and timestamp

#### Scenario: Send SMS notification
- **WHEN** alert is triggered and SMS channel is configured
- **AND** severity is Warning or Critical
- **THEN** SMS is sent to configured phone numbers

#### Scenario: Send webhook notification
- **WHEN** alert is triggered and webhook is configured
- **THEN** HTTP POST request is sent to webhook URL
- **AND** payload includes alert details in JSON format

### Requirement: Alert Acknowledgment
The system SHALL allow operators to acknowledge and manage active alerts.

#### Scenario: Acknowledge alert
- **WHEN** operator acknowledges an active alert
- **THEN** alert status is updated to "Acknowledged"
- **AND** acknowledgment is recorded with operator ID and timestamp

#### Scenario: Manual alert closure
- **WHEN** operator manually closes an alert
- **AND** alert status is updated to "Closed"
- **AND** closure is recorded with reason

### Requirement: Alert History and Statistics
The system SHALL maintain alert history and provide statistics.

#### Scenario: Query alert history
- **WHEN** client requests alert history with filters (device, time range, status)
- **THEN** system returns paginated alert records
- **AND** each record includes trigger time, recovery time, acknowledge info

#### Scenario: Alert statistics dashboard
- **WHEN** client requests alert statistics
- **THEN** system returns counts by severity, status, device type
- **AND** trends over time are calculated

