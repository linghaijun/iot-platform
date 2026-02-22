# dashboard Specification (Delta)

## Purpose
扩展仪表盘规格，增加设备详情页面的图表展示需求。

## ADDED Requirements

### Requirement: Device Detail Chart Display
The system SHALL display time-series charts for numeric device points in device detail page.

#### Scenario: Display numeric point chart
- **WHEN** user views telemetry tab in device detail page
- **AND** device has numeric type points (integer, float)
- **THEN** system displays line chart for each numeric point
- **AND** chart shows data for selected time range (1h/6h/24h/7d)
- **AND** chart uses configured aggregation type (default: mean)

#### Scenario: Multiple numeric points display
- **WHEN** device has multiple numeric points
- **THEN** system displays charts in grid layout
- **AND** initially shows up to 6 charts
- **AND** provides "show more" option for additional points

#### Scenario: No numeric data available
- **WHEN** device has no telemetry data for selected time range
- **THEN** system displays empty chart with "No data" message
- **AND** chart axes are still visible

### Requirement: String Point Table Display
The system SHALL display string type points in tabular format with tab navigation.

#### Scenario: Display string point table
- **WHEN** device has string type points
- **THEN** system displays tab for each string point
- **AND** each tab contains a table with time and value columns
- **AND** table shows most recent 100 records

#### Scenario: String point tab selection
- **WHEN** user clicks on a string point tab
- **THEN** system displays that point's data table
- **AND** highlights selected tab

#### Scenario: No string points
- **WHEN** device has no string type points
- **THEN** system does not display string data section

### Requirement: Chart Aggregation Control
The system SHALL allow users to change aggregation type for individual point charts.

#### Scenario: Change aggregation from chart
- **WHEN** user clicks aggregation selector on a chart
- **THEN** system displays dropdown with options (mean/sum/min/max)
- **AND** user can select different aggregation type
- **AND** chart refreshes with new aggregation

#### Scenario: Aggregation change persistence
- **WHEN** user changes aggregation type for a point
- **THEN** system saves the preference
- **AND** preference applies to future visits

### Requirement: Time Range Selection
The system SHALL support time range selection for chart data.

#### Scenario: Select time range
- **WHEN** user selects time range (1h/6h/24h/7d)
- **THEN** system fetches data for selected range
- **AND** all charts update simultaneously
- **AND** selected range is highlighted

#### Scenario: Default time range
- **WHEN** user opens telemetry tab
- **THEN** system defaults to 1 hour time range
- **AND** displays last 1 hour of data

### Requirement: Batch Aggregation Query API
The system SHALL provide API endpoint for querying multiple points with different aggregation types.

#### Scenario: Batch query request
- **WHEN** client requests POST /v1/telemetry/aggregate-batch
- **AND** request includes multiple points with different aggregations
- **THEN** system returns data for each point with its specified aggregation
- **AND** response includes point ID, name, unit, and data array

#### Scenario: Batch query with default aggregation
- **WHEN** client omits aggregation type for a point in batch request
- **THEN** system uses "mean" as default aggregation
