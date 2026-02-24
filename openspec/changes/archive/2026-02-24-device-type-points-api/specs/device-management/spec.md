## ADDED Requirements

### Requirement: Device Type Point Management
The system SHALL provide CRUD operations for device type point configurations.

#### Scenario: List points by device type
- **WHEN** client requests points for a specific device type ID
- **THEN** system returns all points associated with that device type
- **AND** response includes point ID, name, identifier, data type, unit

#### Scenario: Create device type point
- **WHEN** administrator creates a point with name, identifier, data type, unit for a device type
- **THEN** point is saved to database
- **AND** point is associated with the device type

#### Scenario: Update device type point
- **WHEN** administrator updates point configuration
- **THEN** changes are saved
- **AND** existing devices using this point type are not affected

#### Scenario: Delete device type point
- **WHEN** administrator deletes a point
- **THEN** point is removed from database
- **AND** system validates no active devices are using this point

### Requirement: Device Type Point Query API
The system SHALL provide API for querying device type points.

#### Scenario: Get points by device type ID
- **WHEN** client sends GET request to `/api/v1/device-type-points/device-type/{deviceTypeId}`
- **THEN** system returns list of points for that device type
- **AND** response is in JSON format with point details

#### Scenario: Paginated query
- **WHEN** client requests paginated list with page number and size
- **THEN** system returns paginated results
- **AND** response includes total count

#### Scenario: Filter by device type
- **WHEN** client queries points with device type ID filter
- **THEN** only points for that device type are returned
- **AND** results can be further filtered by point name
