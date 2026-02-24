# data-simulator Delta Specification

## MODIFIED Requirements

### Requirement: Simulator Control
The simulator SHALL provide start, stop, and pause controls for each configuration independently.

#### Scenario: Start simulation
- **WHEN** user starts simulator for a specific configId
- **THEN** the simulator instance for that configId begins generating data
- **AND** other simulator instances are not affected

#### Scenario: Stop simulation
- **WHEN** user stops simulator for a specific configId
- **THEN** the simulator instance for that configId stops generating data
- **AND** system state is preserved
- **AND** other running instances continue

#### Scenario: Pause simulation
- **WHEN** user pauses simulator for a specific configId
- **THEN** data generation is suspended for that instance
- **AND** can be resumed from same state

### Requirement: Simulator Control UI
The frontend SHALL provide controls to start, stop, pause, and resume each simulator configuration independently.

#### Scenario: Start simulator
- **WHEN** user clicks the start button for a configuration
- **THEN** start API is called with the configId
- **AND** that configuration's status changes to running
- **AND** start button for that config is disabled, stop and pause buttons are enabled

#### Scenario: Stop simulator
- **WHEN** user clicks the stop button for a configuration
- **THEN** stop API is called with the configId
- **AND** that configuration's status changes to stopped
- **AND** stop and pause buttons for that config are disabled, start button is enabled

#### Scenario: Pause simulator
- **WHEN** user clicks the pause button while a configuration is running
- **THEN** pause API is called with the configId
- **AND** that configuration's status changes to paused
- **AND** pause button changes to resume button

#### Scenario: Resume simulator
- **WHEN** user clicks the resume button while a configuration is paused
- **THEN** resume API is called with the configId
- **AND** that configuration's status changes to running
- **AND** resume button changes to pause button

### Requirement: Simulator Status Display
The frontend SHALL display the current status for each simulator configuration.

#### Scenario: View configuration status
- **WHEN** user views the simulator page
- **THEN** each saved configuration shows its current status (running/stopped/paused)
- **AND** the device count for each configuration is shown
- **AND** the active device count for each configuration is shown

#### Scenario: Status auto-refresh
- **WHEN** any simulator is running
- **THEN** all statuses are refreshed every 5 seconds
- **AND** the UI reflects the latest state for each configuration

## REMOVED Requirements

### Requirement: Load Configuration Restriction
**Reason**: Multi-instance architecture allows loading any configuration at any time
**Migration**: The restriction "Cannot load config while simulator is running" is removed. Users can load and start any configuration independently.
