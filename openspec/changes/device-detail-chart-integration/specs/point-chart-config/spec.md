# point-chart-config Specification

## Purpose
管理设备测点的图表展示配置，支持为每个测点配置独立的聚合方式。

## ADDED Requirements

### Requirement: Aggregation Type Configuration
The system SHALL allow users to configure aggregation type for each device point.

#### Scenario: Set aggregation type
- **WHEN** user selects aggregation type (mean/sum/min/max) for a point
- **THEN** system saves the configuration
- **AND** configuration is persisted in database
- **AND** default value is "mean" if not configured

#### Scenario: Get aggregation configuration
- **WHEN** client requests chart configuration for a device
- **THEN** system returns all points with their aggregation settings
- **AND** includes point identifier, name, data type, and aggregation type

#### Scenario: Update aggregation type
- **WHEN** user changes aggregation type for an existing point
- **THEN** system updates the configuration
- **AND** subsequent chart queries use the new aggregation type

### Requirement: Aggregation Type Validation
The system SHALL validate aggregation type values.

#### Scenario: Valid aggregation type
- **WHEN** user sets aggregation type to "mean", "sum", "min", or "max"
- **THEN** system accepts the value
- **AND** configuration is saved successfully

#### Scenario: Invalid aggregation type
- **WHEN** user sets aggregation type to an unsupported value
- **THEN** system rejects the request
- **AND** returns error message listing valid values

### Requirement: Data Type Compatibility
The system SHALL only allow aggregation configuration for numeric data types.

#### Scenario: Numeric point configuration
- **WHEN** user configures aggregation for integer or float type point
- **THEN** system accepts the configuration

#### Scenario: String point configuration
- **WHEN** user attempts to configure aggregation for string type point
- **THEN** system rejects the request
- **AND** returns error indicating aggregation is not applicable to string data
