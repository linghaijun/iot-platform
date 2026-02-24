## ADDED Requirements

### Requirement: Data Type Mapping
The frontend SHALL map backend data types to frontend dropdown options.

#### Scenario: Map integer and float types
- **WHEN** backend returns data type as "integer" or "float"
- **THEN** frontend displays "number" in the data type dropdown
- **AND** the dropdown shows the correct selected value

#### Scenario: Map boolean and string types
- **WHEN** backend returns data type as "boolean" or "string"
- **THEN** frontend displays the same value in the dropdown
- **AND** the dropdown shows the correct selected value

#### Scenario: Handle undefined data type
- **WHEN** backend returns no data type
- **THEN** frontend defaults to "number"
