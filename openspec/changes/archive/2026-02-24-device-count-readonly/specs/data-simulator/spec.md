## MODIFIED Requirements

### Requirement: Simulator Configuration UI
The frontend SHALL provide a form to configure the simulator parameters.

#### Scenario: Device count auto-calculation
- **WHEN** user selects real devices for simulation
- **THEN** device count is automatically set to the number of selected devices
- **AND** device count field is displayed as a disabled input
- **AND** device count defaults to 0 when no devices are selected
