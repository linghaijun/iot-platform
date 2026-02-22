# device-shadow Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Device Shadow Storage
The system SHALL maintain a virtual "shadow" for each device that stores the last known state of all points.

#### Scenario: Update device shadow
- **WHEN** device sends telemetry data
- **THEN** system updates the device shadow with latest values
- **AND** shadow includes all point values, quality, and timestamp
- **AND** previous shadow state is archived

#### Scenario: Query device shadow
- **WHEN** client requests device shadow via API
- **THEN** system returns current shadow state
- **AND** response includes all points with their latest values

### Requirement: Offline State Caching
The system SHALL cache device state locally when device is offline, enabling state recovery upon reconnection.

#### Scenario: Device offline state capture
- **WHEN** device goes offline
- **AND** system captures last known state
- **AND** state is marked as "offline cached"

#### Scenario: Device reconnects
- **WHEN** offline device reconnects and sends data
- **THEN** system compares with cached state
- **AND** detects any changes that occurred while offline
- **AND** state sync event is generated

### Requirement: Desired State Synchronization
The system SHALL support sending desired state to devices when they reconnect.

#### Scenario: Set desired state
- **WHEN** administrator sets desired state for a device point
- **THEN** desired value is stored in shadow
- **AND** synchronization is attempted when device connects

#### Scenario: Desired state confirmation
- **WHEN** device reports value matching desired state
- **THEN** synchronization status is marked as "confirmed"
- **AND** desired state is cleared from shadow

