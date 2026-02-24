# dashboard Specification

## Purpose
IoT 平台仪表盘，提供设备数据可视化、实时监控和统计展示功能。

## Requirements
### Requirement: Dashboard Layout Management
The system SHALL allow users to create and customize dashboard layouts.

#### Scenario: Create dashboard
- **WHEN** user creates a new dashboard with name and description
- **THEN** dashboard is saved with empty layout
- **AND** user can add widgets to the dashboard

#### Scenario: Add widget to dashboard
- **WHEN** user adds a widget (chart, table, gauge, map) to dashboard
- **THEN** widget is placed in specified position
- **AND** widget configuration is saved

#### Scenario: Arrange widgets
- **WHEN** user drags and resizes widgets on dashboard
- **AND** layout is saved automatically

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

### Requirement: Dashboard Sharing
The system SHALL support sharing dashboards with other users.

#### Scenario: Share dashboard
- **WHEN** user shares dashboard with specific users or roles
- **AND** shared users can view the dashboard
- **AND** owner can revoke sharing

#### Scenario: Public dashboard link
- **WHEN** user enables public access for dashboard
- **THEN** anyone with link can view dashboard
- **AND** access is read-only

### Requirement: Dashboard Export
The system SHALL support exporting dashboards.

#### Scenario: Export dashboard as image
- **WHEN** user exports dashboard as PNG image
- **THEN** complete dashboard is rendered as image
- **AND** file is downloadable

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

### Requirement: 3D House View Integration
The dashboard SHALL display a 3D house view in the real-time monitoring area.

#### Scenario: Display 3D house view
- **WHEN** dashboard page loads
- **THEN** system displays 3D house view with sensor markers
- **AND** shows sensor status statistics (online/offline/alert counts)

#### Scenario: 3D scene initialization
- **WHEN** dashboard page loads
- **THEN** system fetches house view devices from API
- **AND** initializes TresCanvas with house model
- **AND** displays sensor markers at their configured positions

#### Scenario: Resource management
- **WHEN** user navigates away from dashboard
- **THEN** system disposes 3D scene and releases WebGL resources

#### Scenario: Auto refresh without loading
- **WHEN** 30-second refresh interval triggers
- **THEN** system fetches new sensor shadow data in background
- **AND** no loading spinner or animation is displayed
- **AND** UI updates seamlessly when data arrives
- **AND** 3D scene does not reset or re-render

#### Scenario: Manual refresh shows loading
- **WHEN** user clicks refresh button
- **THEN** loading animation is displayed on button
- **AND** button is disabled during fetch
- **AND** animation stops when fetch completes

#### Scenario: Refresh error handling
- **WHEN** background refresh fails
- **THEN** error is logged to console
- **AND** current data remains displayed
- **AND** no error toast is shown (silent failure)

### Requirement: Sensor Status Color Enhancement
The 3D house view SHALL display more prominent status colors on sensor markers.

#### Scenario: Online status appearance
- **WHEN** sensor status is "Online"
- **THEN** LED sphere color is #10b981 (green)
- **AND** LED emissive intensity is 2.0
- **AND** base platform shows green tint

#### Scenario: Offline status appearance
- **WHEN** sensor status is "Offline"
- **THEN** LED sphere color is #64748b (gray)
- **AND** LED emissive intensity is 0.5
- **AND** entire marker has reduced opacity (0.7)

#### Scenario: Alert status appearance
- **WHEN** sensor status is "Alert"
- **THEN** LED sphere color is #ef4444 (red)
- **AND** LED emissive intensity is 3.0
- **AND** LED has pulsing animation effect
