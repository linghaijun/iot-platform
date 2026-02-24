# device-point-config Delta Specification

## MODIFIED Requirements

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
