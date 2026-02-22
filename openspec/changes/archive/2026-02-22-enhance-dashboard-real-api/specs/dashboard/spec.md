# dashboard Specification (Delta)

## MODIFIED Requirements

### Requirement: Real-time Data Display
The dashboard SHALL display real-time device data with automatic refresh using actual backend API endpoints.

#### Scenario: Real-time chart update
- **WHEN** device sends new telemetry data
- **AND** chart widget is configured for that device and point
- **THEN** chart is updated with new data point fetched from telemetry API
- **AND** smooth animation transition is applied

#### Scenario: Auto-refresh configuration
- **WHEN** user sets widget refresh interval (5s, 10s, 30s, 1m)
- **THEN** widget automatically fetches new data from backend API at specified interval
- **AND** loading indicator is shown during data fetch

#### Scenario: API data fetch failure
- **WHEN** real-time data fetch fails
- **THEN** system displays error message
- **AND** chart retains last successfully loaded data
- **AND** retry mechanism is available

### Requirement: Chart Types
The system SHALL support multiple visualization chart types with data from backend APIs.

#### Scenario: Line chart
- **WHEN** user configures line chart widget
- **THEN** data is fetched from telemetry API and displayed as time series line chart
- **AND** supports multiple series with legend
- **AND** time range selector (1h, 6h, 24h, 7d) is available

#### Scenario: Area chart
- **WHEN** user configures area chart widget
- **THEN** data is fetched from telemetry API and displayed as filled area under line
- **AND** supports aggregation by configurable intervals

#### Scenario: Gauge chart
- **WHEN** user configures gauge widget
- **THEN** current value is fetched from telemetry API and displayed as gauge with min/max range
- **AND** color zones can be configured
- **AND** value updates automatically based on refresh interval

#### Scenario: Table view
- **WHEN** user configures table widget
- **THEN** data is fetched from device or telemetry API and displayed in tabular format
- **AND** supports sorting and filtering
- **AND** pagination is available for large datasets

#### Scenario: Map view
- **WHEN** user configures map widget
- **THEN** devices are fetched from device location API and displayed on map with status indicators
- **AND** clicking device shows details popup with real-time data
- **AND** device status is updated based on actual device state

## ADDED Requirements

### Requirement: Dashboard Statistics Display
The dashboard SHALL display real-time statistics cards with data from backend APIs.

#### Scenario: Display device statistics
- **WHEN** dashboard loads
- **THEN** system fetches and displays total device count from device API
- **AND** displays online device count with percentage change
- **AND** displays alert count with severity breakdown
- **AND** displays data collection metrics from telemetry API

#### Scenario: Statistics auto-refresh
- **WHEN** dashboard is active
- **THEN** statistics are refreshed every 30 seconds
- **AND** loading indicator is shown during refresh
- **AND** error handling displays appropriate message on failure

### Requirement: Alert List Display
The dashboard SHALL display recent alerts fetched from alert management API.

#### Scenario: Display recent alerts
- **WHEN** dashboard loads
- **THEN** system fetches recent alerts from alert API
- **AND** displays alerts sorted by time with severity indicators
- **AND** each alert shows device name, message, and timestamp

#### Scenario: Navigate to alert details
- **WHEN** user clicks on an alert
- **THEN** system navigates to alert detail page
- **AND** alert detail page shows full alert information

### Requirement: Online Devices Display
The dashboard SHALL display list of online devices with current telemetry values.

#### Scenario: Display online devices
- **WHEN** dashboard loads
- **THEN** system fetches online devices from device API
- **AND** displays device name, type, and current value
- **AND** shows online status indicator

#### Scenario: Navigate to device details
- **WHEN** user clicks on a device
- **THEN** system navigates to device detail page
- **AND** device detail page shows full device information and telemetry history
