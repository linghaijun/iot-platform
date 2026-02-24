# device-online-status-scheduler Specification

## Purpose
Provides scheduled task for detecting device heartbeat timeout and updating device online/offline status with Redis-based distributed lock support.

## Requirements

### Requirement: Device Online Status Redis Storage
The system SHALL store device online status information in Redis for fast access and persistence.

#### Scenario: Store device online status on heartbeat
- **WHEN** device sends heartbeat or connects to gateway
- **THEN** system stores device status in Redis with key pattern `device:online:{deviceId}`
- **AND** stored data includes status, onlineTime, lastHeartbeat fields

#### Scenario: Update last heartbeat timestamp
- **WHEN** device sends heartbeat while online
- **THEN** system updates lastHeartbeat field in Redis
- **AND** other fields remain unchanged

#### Scenario: Store device offline status
- **WHEN** device goes offline (timeout or disconnect)
- **THEN** system updates status to "offline" in Redis
- **AND** system records offlineTime
- **AND** system calculates and accumulates onlineDuration

### Requirement: Device Online Status Scheduled Check
The system SHALL periodically check device heartbeat timeout and update offline status.

#### Scenario: Check for timeout devices
- **WHEN** scheduled task runs (every 30 seconds by default)
- **THEN** system scans all online devices in Redis
- **AND** system identifies devices with lastHeartbeat older than timeout threshold (60 seconds by default)

#### Scenario: Mark device as offline on timeout
- **WHEN** device heartbeat timeout is detected
- **THEN** system updates device status to "Offline" in database
- **AND** system updates status to "offline" in Redis
- **AND** system records offlineTime
- **AND** system records status change event

#### Scenario: Distributed lock for scheduled task
- **WHEN** multiple gateway instances are running
- **THEN** only one instance executes the scheduled check at a time
- **AND** system uses Redis distributed lock with key `device:status:check:lock`

### Requirement: Device Online Duration Statistics
The system SHALL track and provide device online duration statistics.

#### Scenario: Calculate current online duration
- **WHEN** device is currently online
- **THEN** total online duration = stored onlineDuration + (currentTime - onlineTime)

#### Scenario: Accumulate online duration on offline
- **WHEN** device goes offline
- **THEN** system calculates session duration = offlineTime - onlineTime
- **AND** system adds session duration to total onlineDuration

#### Scenario: Query device online duration
- **WHEN** client requests device online statistics
- **THEN** system returns total online duration in seconds
- **AND** system returns current session duration if online

### Requirement: Device Status Change Event Recording
The system SHALL record device status change events for audit and troubleshooting.

#### Scenario: Record online event
- **WHEN** device comes online
- **THEN** system records event with timestamp, status "online", and reason

#### Scenario: Record offline event
- **WHEN** device goes offline
- **THEN** system records event with timestamp, status "offline", and reason ("timeout" or "disconnect")

#### Scenario: Query status change events
- **WHEN** client requests device status history
- **THEN** system returns recent status change events (up to 100 records)

### Requirement: Configurable Heartbeat Timeout
The system SHALL support configurable heartbeat timeout and check interval.

#### Scenario: Configure timeout via application.yml
- **WHEN** administrator configures device.heartbeat.timeout in application.yml
- **THEN** system uses configured value for timeout detection
- **AND** default value is 60 seconds if not configured

#### Scenario: Configure check interval via application.yml
- **WHEN** administrator configures device.heartbeat.check-interval in application.yml
- **THEN** system runs scheduled task at configured interval
- **AND** default value is 30 seconds if not configured
