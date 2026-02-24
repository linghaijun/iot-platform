## MODIFIED Requirements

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
- **AND** device count field is read-only and displays the calculated value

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
