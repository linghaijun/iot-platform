# data-precision-formatting Specification

## Purpose
定义基于测点精度配置进行数值格式化显示的能力，确保前端显示的数据精度与测点配置一致。

## Requirements

### Requirement: Precision-based Value Formatting
The system SHALL format numeric values according to the configured precision of the point.

#### Scenario: Format float value with precision
- **WHEN** a float value is displayed and the point has precision configured as 2
- **THEN** the value is formatted with exactly 2 decimal places
- **AND** trailing zeros are preserved (e.g., 123.40 not 123.4)

#### Scenario: Format float value with zero precision
- **WHEN** a float value is displayed and the point has precision configured as 0
- **THEN** the value is formatted as an integer without decimal places
- **AND** the value is rounded to the nearest integer

#### Scenario: Format integer value with precision
- **WHEN** an integer value is displayed and the point has precision configured as 1
- **THEN** the value is formatted with 1 decimal place
- **AND** the decimal part is .0 (e.g., 100 becomes 100.0)

### Requirement: Non-numeric Value Handling
The system SHALL handle non-numeric values without applying precision formatting.

#### Scenario: Display boolean value
- **WHEN** a boolean value is displayed
- **THEN** the value is shown as "ON" for true and "OFF" for false
- **AND** precision setting is ignored

#### Scenario: Display string value
- **WHEN** a string value is displayed
- **THEN** the value is shown as-is without formatting
- **AND** precision setting is ignored

#### Scenario: Display null or undefined value
- **WHEN** a null or undefined value is displayed
- **THEN** the value is shown as "-" placeholder
- **AND** no error is thrown

### Requirement: Unit Display
The system SHALL append the unit to the formatted value when a unit is configured.

#### Scenario: Display value with unit
- **WHEN** a value is formatted and the point has a unit configured
- **THEN** the unit is appended after the formatted value
- **AND** there is a single space between value and unit

#### Scenario: Display value without unit
- **WHEN** a value is formatted and the point has no unit configured
- **THEN** only the formatted value is displayed
- **AND** no extra space is added

### Requirement: Default Precision Behavior
The system SHALL use a default precision of 2 when no precision is configured.

#### Scenario: Display value with default precision
- **WHEN** a numeric value is displayed and no precision is configured
- **THEN** the value is formatted with 2 decimal places
- **AND** behavior matches existing toFixed(2) implementation

### Requirement: Precision Range Validation
The system SHALL validate that precision values are within the allowed range.

#### Scenario: Valid precision value
- **WHEN** precision is configured with a value between 0 and 6
- **THEN** the precision is accepted and used for formatting

#### Scenario: Precision value out of range
- **WHEN** precision is configured with a value outside 0-6 range
- **THEN** the system uses the closest valid value (0 for negative, 6 for values above 6)
- **AND** no error is thrown during formatting
