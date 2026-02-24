# dashboard Delta Specification

## ADDED Requirements

### Requirement: Silent Data Refresh
The 3D house view SHALL refresh device data silently without showing loading indicators.

#### Scenario: Auto refresh without loading
- **WHEN** 30-second refresh interval triggers
- **THEN** system fetches new device data in background
- **AND** no loading spinner or animation is displayed
- **AND** UI updates seamlessly when data arrives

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
