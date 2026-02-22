# dashboard-api-integration Specification

## Purpose
Dashboard前端API集成服务，封装设备、遥测、告警等后端接口调用，为dashboard页面提供统一的数据访问层。

## ADDED Requirements

### Requirement: Device Statistics API
The system SHALL provide API methods to fetch device statistics including total count, online count, offline count, and alert count.

#### Scenario: Fetch device statistics successfully
- **WHEN** dashboard component calls getDeviceStatistics API
- **THEN** system returns statistics object with total, online, offline, and alert counts
- **AND** response includes comparison data from yesterday

#### Scenario: Handle device statistics API failure
- **WHEN** device statistics API call fails
- **THEN** system displays error message to user
- **AND** dashboard shows empty or last known statistics

### Requirement: Telemetry Data API
The system SHALL provide API methods to query real-time and historical telemetry data from InfluxDB.

#### Scenario: Query latest telemetry data
- **WHEN** dashboard requests latest telemetry for a device and point
- **THEN** system returns the most recent value with timestamp
- **AND** response includes device metadata

#### Scenario: Query historical telemetry data
- **WHEN** dashboard requests historical data with time range (1h, 6h, 24h, 7d)
- **THEN** system returns aggregated data points within the range
- **AND** data is grouped by configurable interval

#### Scenario: Query multiple telemetry series
- **WHEN** dashboard requests multiple telemetry points for chart
- **THEN** system returns data for all requested points
- **AND** each series is labeled with point name and unit

### Requirement: Alert List API
The system SHALL provide API methods to fetch recent alerts for dashboard display.

#### Scenario: Fetch recent alerts
- **WHEN** dashboard requests recent alerts with limit parameter
- **THEN** system returns list of most recent alerts sorted by time
- **AND** each alert includes severity, message, device name, and timestamp

#### Scenario: Handle empty alert list
- **WHEN** no alerts exist in the system
- **THEN** system returns empty list
- **AND** dashboard displays "No alerts" message

### Requirement: Online Devices API
The system SHALL provide API methods to fetch list of online devices with their current values.

#### Scenario: Fetch online devices list
- **WHEN** dashboard requests online devices
- **THEN** system returns list of devices with online status
- **AND** each device includes name, type, latest value, and unit

#### Scenario: Filter devices by status
- **WHEN** dashboard requests devices filtered by status
- **THEN** system returns only devices matching the status filter
- **AND** filter supports Online, Offline, and Alert statuses

### Requirement: Device Location API
The system SHALL provide API methods to fetch device location data for map display.

#### Scenario: Fetch device locations
- **WHEN** dashboard map component requests device locations
- **THEN** system returns list of devices with coordinates and status
- **AND** each device includes name, x/y position, and current status

#### Scenario: Fetch devices by region
- **WHEN** dashboard requests devices grouped by region
- **THEN** system returns device count per region
- **AND** regions are ordered by device count

### Requirement: API Error Handling
The system SHALL handle API errors gracefully and provide user feedback.

#### Scenario: Network error handling
- **WHEN** API call fails due to network error
- **THEN** system displays network error message
- **AND** provides retry button

#### Scenario: Authentication error handling
- **WHEN** API returns 401 unauthorized error
- **THEN** system redirects to login page
- **AND** clears stored authentication tokens

#### Scenario: Server error handling
- **WHEN** API returns 500 server error
- **THEN** system displays server error message
- **AND** logs error details for debugging

### Requirement: Data Refresh Mechanism
The system SHALL support automatic and manual data refresh for dashboard components.

#### Scenario: Automatic refresh enabled
- **WHEN** dashboard component is mounted
- **THEN** system starts automatic refresh timer
- **AND** refresh interval is configurable per component

#### Scenario: Manual refresh triggered
- **WHEN** user clicks refresh button
- **THEN** system immediately fetches latest data
- **AND** displays loading indicator during fetch

#### Scenario: Component unmounted
- **WHEN** dashboard component is unmounted
- **THEN** system stops automatic refresh timer
- **AND** cancels any pending API requests
