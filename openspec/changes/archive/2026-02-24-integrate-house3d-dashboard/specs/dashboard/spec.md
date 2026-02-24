# dashboard Delta Specification

## ADDED Requirements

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
