# sensor-type-icons Specification

## Purpose
根据设备类型在 3D 房屋视图中展示不同的传感器图标形状，提升设备类型辨识度。

## Requirements

### Requirement: Sensor Type Icon Mapping
The system SHALL display different 3D icon shapes for sensors based on their device type.

#### Scenario: Temperature sensor icon
- **WHEN** device type code is "temperature"
- **THEN** system displays thermometer-shaped 3D icon
- **AND** icon consists of cylinder body with sphere on top

#### Scenario: Humidity sensor icon
- **WHEN** device type code is "humidity"
- **THEN** system displays water-drop-shaped 3D icon
- **AND** icon consists of elongated sphere

#### Scenario: Door sensor icon
- **WHEN** device type code is "door"
- **THEN** system displays door-shaped flat rectangular 3D icon
- **AND** icon shows door frame outline

#### Scenario: Window sensor icon
- **WHEN** device type code is "window"
- **THEN** system displays window-shaped 3D icon with grid pattern
- **AND** icon shows window frame with cross pattern

#### Scenario: Smoke detector icon
- **WHEN** device type code is "smoke"
- **THEN** system displays flat disk-shaped 3D icon
- **AND** icon resembles ceiling-mounted smoke detector

#### Scenario: Motion sensor icon
- **WHEN** device type code is "motion"
- **THEN** system displays small sphere 3D icon
- **AND** icon has wider detection ring on hover

#### Scenario: Default sensor icon
- **WHEN** device type code is not in the mapping table
- **THEN** system displays default cylinder-shaped 3D icon
- **AND** icon matches current sensor marker appearance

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
