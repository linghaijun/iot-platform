# device-management Delta Specification

## ADDED Requirements

### Requirement: House View Device Type Information
The system SHALL include device type information in house view device data.

#### Scenario: Return device type in house view
- **WHEN** client requests GET /v1/devices/house-view
- **THEN** each device in response includes deviceTypeId field
- **AND** each device includes typeCode field from device_type table
- **AND** typeCode is null if device has no type assigned

#### Scenario: HouseViewDeviceDTO extension
- **WHEN** backend builds HouseViewDeviceDTO
- **THEN** DTO includes deviceTypeId field (Long)
- **AND** DTO includes typeCode field (String)
- **AND** typeCode is fetched via JOIN with device_type table
