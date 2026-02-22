# device-management Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Device Registration
The system SHALL allow administrators to register new IoT devices with unique identification.

#### Scenario: Register new device
- **WHEN** administrator provides device name, device type, serial number, and optional location
- **THEN** system creates device record with unique device ID
- **AND** system generates unique authentication credentials (API Key)
- **AND** device is marked as "Registered" status

#### Scenario: Duplicate serial number
- **WHEN** administrator attempts to register device with existing serial number
- **THEN** system rejects the registration
- **AND** error message indicates duplicate serial number

### Requirement: Device Online Status Management
The system SHALL track and manage device online/offline status in real-time.

#### Scenario: Device comes online
- **WHEN** device connects to gateway and sends heartbeat
- **THEN** device status is updated to "Online"
- **AND** last seen timestamp is updated
- **AND** online event is logged

#### Scenario: Device goes offline
- **WHEN** device heartbeat is not received within timeout period (configurable, default 60s)
- **THEN** device status is updated to "Offline"
- **AND** offline event is logged
- **AND** offline alert is triggered if configured

### Requirement: Device Group Management
The system SHALL support organizing devices into hierarchical groups.

#### Scenario: Create device group
- **WHEN** administrator creates a device group with name, parent group (optional), and description
- **THEN** group is saved to database
- **AND** group can contain devices and subgroups

#### Scenario: Assign device to group
- **WHEN** administrator assigns device to a group
- **AND** device is associated with the group
- **AND** device inherits group-level configurations

### Requirement: Device Location Management
The system SHALL support assigning and managing device locations.

#### Scenario: Assign location to device
- **WHEN** administrator assigns location (region, building, floor, room) to device
- **AND** location is saved with device record
- **AND** location is used for filtering in dashboard

#### Scenario: Update device location
- **WHEN** administrator updates device location
- **AND** previous location is retained in history
- **AND** new location is effective immediately

### Requirement: Device Search and List
The system SHALL provide API for searching and listing devices with filtering and pagination.

#### Scenario: List all devices
- **WHEN** client requests device list with pagination (page, size)
- **THEN** system returns paginated device list
- **AND** response includes total count for pagination

#### Scenario: Search devices by criteria
- **WHEN** client searches devices by name, type, group, status, or location
- **THEN** system returns matching devices
- **AND** results are sorted by last seen timestamp descending

#### Scenario: Get device details
- **WHEN** client requests details for specific device ID
- **THEN** system returns complete device information
- **AND** response includes points, groups, location, status

### Requirement: Device Authentication
The system SHALL authenticate devices using API Key and optionally MQTT credentials.

#### Scenario: Device authenticates with API Key
- **WHEN** device provides valid API Key in request header
- **THEN** request is processed
- **AND** device identity is associated with the request

#### Scenario: Device authenticates with invalid API Key
- **WHEN** device provides invalid API Key
- **THEN** request is rejected with 401 Unauthorized
- **AND** failed attempt is logged

### Requirement: Device Deactivation
The system SHALL allow administrators to deactivate devices without deleting them.

#### Scenario: Deactivate device
- **WHEN** administrator deactivates a device
- **AND** device status is set to "Disabled"
- **AND** device cannot connect or send data
- **AND** historical data is preserved

#### Scenario: Reactivate device
- **WHEN** administrator reactivates a disabled device
- **AND** device can reconnect and send data
- **AND** previous configuration is restored

