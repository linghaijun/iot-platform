# dashboard-3d-view Specification

## Purpose
Dashboard 主页面的嵌入式 3D 房屋视图，提供传感器空间分布的快速预览功能。

## Requirements

### Requirement: 3D Scene Rendering
The system SHALL render a 3D house scene in the dashboard monitoring area.

#### Scenario: Initialize 3D scene
- **WHEN** dashboard page loads
- **THEN** system initializes TresCanvas with house model
- **AND** displays sensor markers at their configured positions
- **AND** shows zone labels for each room

#### Scenario: 3D scene dimensions
- **WHEN** 3D view is displayed
- **THEN** scene height is 320px (matching chart container)
- **AND** scene width fills the container
- **AND** scene is responsive to container resize

#### Scenario: Resource cleanup
- **WHEN** user navigates away from dashboard
- **THEN** system disposes 3D scene and releases WebGL resources
- **AND** clears sensor data references

### Requirement: Sensor Display
The system SHALL display sensor markers with status colors in the embedded 3D view.

#### Scenario: Display sensors
- **WHEN** 3D view is active
- **THEN** system displays sensor markers for devices with configured positions
- **AND** each marker shows status color (green=online, gray=offline, red=alert)
- **AND** markers are clickable

#### Scenario: Sensor count limit
- **WHEN** there are more than 20 sensors with positions
- **THEN** system displays only the first 20 sensors
- **AND** shows a message indicating total count

### Requirement: Sensor Interaction
The system SHALL provide basic sensor interaction in the embedded 3D view.

#### Scenario: Hover on sensor
- **WHEN** user hovers over a sensor marker
- **THEN** system displays hover card with sensor name and primary value
- **AND** hover card follows mouse position
- **AND** hover card appears after 300ms delay

#### Scenario: Click sensor
- **WHEN** user clicks on a sensor marker
- **THEN** system navigates to the full 3D house page
- **AND** highlights the clicked sensor

#### Scenario: Scene interaction
- **WHEN** user interacts with 3D scene
- **THEN** system supports orbit rotation via mouse drag
- **AND** supports zoom via mouse wheel
- **AND** does NOT support panning (to keep view focused)

### Requirement: Data Integration
The system SHALL integrate 3D house data with dashboard data refresh cycle.

#### Scenario: Load sensor data
- **WHEN** dashboard page loads
- **THEN** system fetches house view devices from API
- **AND** fetches shadow data for real-time values
- **AND** displays loading indicator during fetch

#### Scenario: Auto refresh
- **WHEN** dashboard auto-refresh triggers (every 30 seconds)
- **THEN** system refreshes sensor shadow data silently
- **AND** updates sensor values without scene reset

### Requirement: Navigation to Full View
The system SHALL provide navigation from embedded view to full 3D house page.

#### Scenario: Navigate via button
- **WHEN** user clicks "完整视图" button in 3D view header
- **THEN** system navigates to /dashboard/house3d route
- **AND** opens full 3D house monitoring page

#### Scenario: Navigate via sensor click
- **WHEN** user clicks on a sensor marker
- **THEN** system navigates to /dashboard/house3d route
- **AND** passes sensor ID as query parameter
