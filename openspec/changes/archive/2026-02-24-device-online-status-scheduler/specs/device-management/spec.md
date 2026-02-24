## MODIFIED Requirements

### Requirement: Device Online Status Management
The system SHALL track and manage device online/offline status in real-time with Redis storage and scheduled timeout detection.

#### Scenario: Device comes online
- **WHEN** device connects to gateway and sends heartbeat
- **THEN** device status is updated to "Online" in database
- **AND** device status is stored in Redis with key `device:online:{deviceId}`
- **AND** last seen timestamp is updated
- **AND** onlineTime is recorded in Redis
- **AND** lastHeartbeat is recorded in Redis
- **AND** online event is recorded in Redis event list

#### Scenario: Device goes offline
- **WHEN** device heartbeat is not received within timeout period (configurable, default 60s)
- **THEN** device status is updated to "Offline" in database
- **AND** device status is updated to "offline" in Redis
- **AND** offlineTime is recorded in Redis
- **AND** onlineDuration is accumulated in Redis
- **AND** offline event is recorded in Redis event list with reason "timeout"
- **AND** offline alert is triggered if configured

#### Scenario: Device heartbeat updates
- **WHEN** online device sends heartbeat
- **THEN** lastHeartbeat is updated in Redis
- **AND** device lastSeenTime is updated in database

#### Scenario: Query device online status
- **WHEN** client requests device online status
- **THEN** system returns status from Redis (fast path)
- **AND** if Redis data not found, system falls back to database
