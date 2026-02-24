## MODIFIED Requirements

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
- **AND** loading indicator is NOT shown during auto-refresh (silent update)
- **AND** error handling logs error silently without displaying message on auto-refresh failure

#### Scenario: Initial load with loading indicator
- **WHEN** dashboard first loads
- **THEN** loading indicator is shown during data fetch
- **AND** error message is displayed if fetch fails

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
- **AND** loading indicator is NOT shown during auto-refresh (silent update)

#### Scenario: API data fetch failure
- **WHEN** real-time data fetch fails during auto-refresh
- **THEN** system logs error silently without displaying message
- **AND** chart retains last successfully loaded data
- **AND** retry mechanism continues on next interval

#### Scenario: Initial load failure
- **WHEN** initial data fetch fails
- **THEN** system displays error message
- **AND** retry mechanism is available
