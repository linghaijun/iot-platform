## ADDED Requirements

### Requirement: Frontend Menu Integration
The system SHALL provide a menu entry for the data simulator in the frontend navigation.

#### Scenario: Display simulator menu
- **WHEN** user logs into the IoT platform
- **THEN** a "数据模拟" menu item is visible in the sidebar
- **AND** the menu item is located between "设备管理" and "告警管理"

#### Scenario: Navigate to simulator page
- **WHEN** user clicks the "数据模拟" menu item
- **THEN** the simulator management page is displayed
- **AND** the page URL is /simulator

### Requirement: Simulator Status Display
The frontend SHALL display the current simulator status and statistics.

#### Scenario: View simulator status
- **WHEN** user opens the simulator page
- **THEN** the current status (running/stopped/paused) is displayed
- **AND** the device count and active device count are shown
- **AND** the total data points generated is displayed
- **AND** the start time and last data time are shown

#### Scenario: Status auto-refresh
- **WHEN** simulator is running
- **THEN** the status is refreshed every 5 seconds
- **AND** the UI reflects the latest state

### Requirement: Device Type Selection
The frontend SHALL allow users to select a device type for simulation.

#### Scenario: Select device type
- **WHEN** user selects a device type from the dropdown
- **THEN** the device type points are loaded from backend
- **AND** point configurations are auto-populated based on device type

#### Scenario: Simulation based on device type
- **WHEN** user configures simulator with a device type
- **THEN** simulated devices are created based on the device type template
- **AND** each device has points defined in the device type

### Requirement: Point Selection
The frontend SHALL allow users to select which points to simulate from device type points.

#### Scenario: View available points
- **WHEN** user selects a device type
- **THEN** a dropdown shows all available points from the device type
- **AND** already added points are excluded from the dropdown

#### Scenario: Add point to simulation
- **WHEN** user selects a point from the dropdown and clicks add
- **THEN** the point is added to the simulation configuration
- **AND** the point is removed from the available points dropdown

#### Scenario: Remove point from simulation
- **WHEN** user clicks the remove button on a configured point
- **THEN** the point is removed from the simulation configuration
- **AND** the point becomes available in the dropdown again

### Requirement: Simulator Configuration UI
The frontend SHALL provide a form to configure the simulator parameters.

#### Scenario: Configure basic parameters
- **WHEN** user enters configuration values
- **THEN** user can set simulator name
- **AND** user can set device count
- **AND** user can set data frequency in milliseconds
- **AND** user can select device type template

#### Scenario: Configure point values
- **WHEN** user configures a point
- **THEN** user can set point ID and name
- **AND** user can select value pattern (constant/random/sine/linear)
- **AND** user can set min/max values for random pattern
- **AND** user can set constant value for constant pattern
- **AND** user can set wave parameters for sine pattern

#### Scenario: Save configuration
- **WHEN** user submits the configuration form
- **THEN** configuration is sent to backend API
- **AND** success or error message is displayed

### Requirement: Simulator Control UI
The frontend SHALL provide controls to start, stop, pause, and resume the simulator.

#### Scenario: Start simulator
- **WHEN** user clicks the start button
- **THEN** start API is called
- **AND** simulator status changes to running
- **AND** start button is disabled, stop and pause buttons are enabled

#### Scenario: Stop simulator
- **WHEN** user clicks the stop button
- **THEN** stop API is called
- **AND** simulator status changes to stopped
- **AND** stop and pause buttons are disabled, start button is enabled

#### Scenario: Pause simulator
- **WHEN** user clicks the pause button while simulator is running
- **THEN** pause API is called
- **AND** simulator status changes to paused
- **AND** pause button changes to resume button

#### Scenario: Resume simulator
- **WHEN** user clicks the resume button while simulator is paused
- **THEN** resume API is called
- **AND** simulator status changes to running
- **AND** resume button changes to pause button

### Requirement: Device List Display
The frontend SHALL display the list of simulated devices and their status.

#### Scenario: View device list
- **WHEN** user views the simulator page
- **THEN** a list of simulated devices is displayed
- **AND** each device shows its ID, name, and online/offline status

#### Scenario: Trigger device offline
- **WHEN** user clicks offline button for a device
- **THEN** device offline API is called
- **AND** device status changes to offline

#### Scenario: Trigger device online
- **WHEN** user clicks online button for a device
- **THEN** device online API is called
- **AND** device status changes to online

#### Scenario: Trigger device alert
- **WHEN** user clicks alert button for a device
- **THEN** alert trigger API is called
- **AND** alert is generated in the system
