# device-point-config Specification

## Purpose
定义设备类型测点和设备实例测点的配置管理能力，包括精度设置。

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
The system SHALL allow administrators to define point templates for each device type with precision settings.

#### Scenario: Create point template with precision
- **WHEN** administrator creates a point template with name, identifier, data type, unit, access mode, and precision
- **THEN** point template is associated with device type
- **AND** all devices of this type inherit this point template with precision setting

#### Scenario: Point identifier uniqueness
- **WHEN** administrator creates point with duplicate identifier within same device type
- **THEN** system rejects the operation
- **AND** error message indicates duplicate identifier

#### Scenario: Point data type validation
- **WHEN** administrator defines point with data type (integer, float, boolean, string)
- **THEN** system validates incoming data matches declared type
- **AND** Invalid type data is marked as quality=bad

#### Scenario: Point precision validation
- **WHEN** administrator sets precision for a point
- **THEN** system validates precision is between 0 and 6
- **AND** if precision is invalid, default value of 2 is used

### Requirement: Device Instance Point Configuration
The system SHALL allow device instances to inherit or override point configurations including precision from device type.

#### Scenario: Device inherits type points with precision
- **WHEN** device is created with device type
- **THEN** device automatically inherits all point templates from the type
- **AND** inherited points include precision settings from type template

#### Scenario: Override point precision
- **WHEN** administrator overrides precision for a specific point on a device instance
- **THEN** device instance uses custom precision for display
- **AND** type template precision remains unchanged

#### Scenario: Add custom point to device with precision
- **WHEN** administrator adds custom point to specific device with precision setting
- **THEN** point is available only for that device
- **AND** point uses the specified precision for display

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
