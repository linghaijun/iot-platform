# sensor-type-icons Specification

## Purpose
根据设备类型在 3D 房屋视图中展示不同的传感器图标形状，提升设备类型辨识度。

## Requirements

### Requirement: Sensor Type Icon Mapping
The system SHALL display different 3D icon shapes for sensors based on their device type.

#### Scenario: Temperature sensor icon
- **WHEN** device type code is "temperature"
- **THEN** system displays thermometer-shaped 3D icon
- **AND** icon consists of cylinder body with red sphere on top
- **AND** LED indicator sphere is positioned above the thermometer

#### Scenario: Humidity sensor icon
- **WHEN** device type code is "humidity"
- **THEN** system displays water-drop-shaped 3D icon
- **AND** icon consists of sphere with elongated bottom
- **AND** icon uses blue color (#3b82f6)

#### Scenario: Door sensor icon
- **WHEN** device type code is "door"
- **THEN** system displays door-shaped flat rectangular 3D icon
- **AND** icon shows door frame with handle sphere
- **AND** icon uses dark gray color (#1e293b)

#### Scenario: Window sensor icon
- **WHEN** device type code is "window"
- **THEN** system displays window-shaped 3D icon with grid pattern
- **AND** icon shows window frame with cross pattern
- **AND** icon uses dark gray color (#1e293b)

#### Scenario: Smoke detector icon
- **WHEN** device type code is "smoke"
- **THEN** system displays flat disk-shaped 3D icon
- **AND** icon resembles ceiling-mounted smoke detector
- **AND** icon uses white/light gray color (#f8fafc)

#### Scenario: Motion sensor icon
- **WHEN** device type code is "motion"
- **THEN** system displays small sphere 3D icon
- **AND** icon has wider detection ring on hover
- **AND** icon uses dark gray color (#1e293b)

#### Scenario: Default sensor icon
- **WHEN** device type code is not in the mapping table
- **THEN** system displays default cylinder-shaped 3D icon
- **AND** icon matches current sensor marker appearance
- **AND** icon has LED sphere on top

### Requirement: Device Type Data in House View API
The system SHALL include device type information in the house view devices API response.

#### Scenario: API returns device type
- **WHEN** client requests GET /v1/devices/house-view
- **THEN** response includes deviceTypeId field for each device
- **AND** response includes typeCode field for each device
- **AND** typeCode maps to device_type.type_code from database

#### Scenario: Device without type
- **WHEN** device has no deviceTypeId assigned
- **THEN** typeCode field is null
- **AND** frontend displays default icon

### Requirement: Icon Hover Effects
The system SHALL provide visual feedback when hovering over sensor icons.

#### Scenario: Hover scale effect
- **WHEN** user hovers over any sensor icon
- **THEN** icon scales up to 1.4x size
- **AND** transition is smooth with CSS animation

#### Scenario: Hover ring effect
- **WHEN** user hovers over sensor icon
- **THEN** glowing ring appears around icon base
- **AND** ring color matches device status color
- **AND** ring has 60% opacity
