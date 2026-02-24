# data-simulator Specification

## Purpose
IoT 平台数据模拟器，用于生成测试数据，支持设备模拟、数据生成和前端菜单集成。

## Requirements
### Requirement: Simulator Configuration
The system SHALL provide a simulator tool for generating test data.

#### Scenario: Configure simulator
- **WHEN** user configures simulator with device count, data frequency, and point value ranges
- **THEN** configuration is saved and simulator is ready to run

#### Scenario: Device template selection
- **WHEN** user selects device type template for simulation
- **THEN** simulator creates virtual devices based on template
- **AND** each device has points defined in template

### Requirement: Data Generation
The simulator SHALL generate realistic telemetry data according to configuration.

#### Scenario: Generate continuous data
- **WHEN** simulator is running
- **THEN** devices generate data at configured frequency
- **AND** values follow configured patterns (random, sine wave, step)

#### Scenario: Value pattern configuration
- **WHEN** user configures value pattern for a point
- **THEN** generated values follow specified pattern
- **AND** patterns include: constant, random range, sine wave, linear trend

### Requirement: Event Simulation
The simulator SHALL support simulating events like device online/offline.

#### Scenario: Simulate device offline
- **WHEN** user triggers offline event for simulated device
- **AND** device stops sending data
- **AND** offline status is reflected in system

#### Scenario: Simulate alert conditions
- **WHEN** user configures alert condition trigger
- **AND** simulator generates data that violates threshold
- **THEN** alert is triggered in the system

### Requirement: Simulator Control
The simulator SHALL provide start, stop, and pause controls.

#### Scenario: Start simulation
- **WHEN** user starts simulator
- **THEN** all configured virtual devices begin generating data

#### Scenario: Stop simulation
- **WHEN** user stops simulator
- **THEN** all devices stop generating data
- **AND** system state is preserved

#### Scenario: Pause simulation
- **WHEN** user pauses simulator
- **THEN** data generation is suspended
- **AND** can be resumed from same state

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
- **AND** user can set data frequency in milliseconds
- **AND** user can select device type template
- **AND** device count is automatically calculated based on selected devices

#### Scenario: Device count auto-calculation
- **WHEN** user selects real devices for simulation
- **THEN** device count is automatically set to the number of selected devices
- **AND** device count field is displayed as a disabled input
- **AND** device count defaults to 0 when no devices are selected

#### Scenario: Configure point values
- **WHEN** user configures a point
- **THEN** user can set point ID and name
- **AND** user can select value pattern (constant/random/sine/linear)
- **AND** user can set min/max values for random pattern
- **AND** user can set constant value for constant pattern
- **AND** user can set wave parameters for sine pattern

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

#### Scenario: Save configuration
- **WHEN** user submits the configuration form
- **THEN** configuration is sent to backend API
- **AND** success or error message is displayed

### Requirement: Saved Configuration Management
The system SHALL allow users to manage saved simulator configurations.

#### Scenario: View saved configurations
- **WHEN** user opens the simulator page
- **THEN** a configuration selector is displayed prominently above the configuration form
- **AND** all saved configurations are listed with name and device count

#### Scenario: Load saved configuration
- **WHEN** user selects a saved configuration from the dropdown
- **THEN** all configuration fields are populated with saved values
- **AND** device type is restored
- **AND** point configurations are restored
- **AND** selected device IDs are restored
- **AND** simulator name and data frequency are restored

#### Scenario: Update existing configuration
- **WHEN** user selects a saved configuration and modifies it
- **AND** user clicks save configuration button
- **THEN** the existing configuration is updated
- **AND** no new configuration is created

#### Scenario: Delete saved configuration
- **WHEN** user clicks delete button for a selected configuration
- **THEN** the configuration is removed from the list
- **AND** the form is cleared

#### Scenario: Save as new configuration
- **WHEN** user has no configuration selected
- **AND** user clicks save configuration button
- **THEN** a new configuration is created
- **AND** the new configuration becomes the selected configuration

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
