# device-point-config Specification

## Purpose
TBD - created by archiving change iot-system. Update Purpose after archive.
## Requirements
### Requirement: Device Type Management
The system SHALL allow administrators to create and manage device types with associated metadata.

#### Scenario: Create device type
- **WHEN** administrator creates a new device type with name, code, description, and icon
- **THEN** device type is saved to MySQL
- **AND** device type is available for device registration

#### Scenario: Update device type
- **WHEN** administrator modifies device type information
- **THEN** changes are saved
- **AND** existing devices of this type are not affected

#### Scenario: Delete device type
- **WHEN** administrator attempts to delete a device type
- **THEN** system checks if any devices are associated
- **AND** If no devices exist, device type is deleted
- **AND** If devices exist, deletion is rejected with warning

### Requirement: Point Template Configuration
The system SHALL allow administrators to define point templates for each device type.

#### Scenario: Create point template
- **WHEN** administrator creates a point template with name, identifier, data type, unit, and access mode
- **THEN** point template is associated with device type
- **AND** all devices of this type inherit this point template

#### Scenario: Point identifier uniqueness
- **WHEN** administrator creates point with duplicate identifier within same device type
- **THEN** system rejects the operation
- **AND** error message indicates duplicate identifier

#### Scenario: Point data type validation
- **WHEN** administrator defines point with data type (integer, float, boolean, string)
- **THEN** system validates incoming data matches declared type
- **AND** Invalid type data is marked as quality=bad

### Requirement: Device Instance Point Configuration
The system SHALL allow device instances to inherit or override point configurations from device type.

#### Scenario: Device inherits type points
- **WHEN** device is created with device type
- **THEN** device automatically inherits all point templates from the type
- **AND** inherited points are read-only unless explicitly overridden

#### Scenario: Override point configuration
- **WHEN** administrator overrides specific point for a device instance
- **THEN** device instance uses custom configuration
- **AND** type template remains unchanged

#### Scenario: Add custom point to device
- **WHEN** administrator adds custom point to specific device
- **THEN** point is available only for that device
- **AND** point is not part of device type template

### Requirement: Point Access Control
The system SHALL enforce read/write permissions on points based on access mode configuration.

#### Scenario: Read-only point
- **WHEN** device sends data to a read-only point
- **THEN** data is accepted but logged as warning
- **AND** point value is not updated

#### Scenario: Write-only point
- **WHEN** client attempts to read a write-only point via API
- **THEN** system returns 403 Forbidden
- **AND** error message indicates write-only access

### Requirement: Point History
The system SHALL maintain historical record of point configuration changes.

#### Scenario: Configuration change history
- **WHEN** administrator modifies point configuration
- **THEN** change is recorded with timestamp and operator
- **AND** history is queryable via API

#### Scenario: Rollback point configuration
- **WHEN** administrator requests to rollback to previous configuration
- **THEN** system restores the point to previous state
- **AND** rollback action is logged in history

