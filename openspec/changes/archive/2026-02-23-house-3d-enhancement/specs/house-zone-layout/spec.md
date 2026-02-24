# house-zone-layout Specification

## Purpose
扩大房屋尺寸并划分功能区域，使 3D 房屋视图更接近真实家庭空间布局。

## Requirements

### Requirement: House Size Expansion
The system SHALL display a larger house model with realistic proportions.

#### Scenario: Default house dimensions
- **WHEN** 3D house view loads
- **THEN** house width is 20 meters
- **AND** house depth is 16 meters
- **AND** house height is 4 meters
- **AND** wall thickness is 0.15 meters

#### Scenario: Camera initial position
- **WHEN** 3D house view loads
- **THEN** camera is positioned to show entire house
- **AND** camera distance is adjusted for larger house size

### Requirement: Zone Division
The system SHALL divide the house into functional zones with visual indicators.

#### Scenario: Zone layout
- **WHEN** 3D house view loads
- **THEN** house is divided into 4 zones
- **AND** zones are: Living Room (客厅), Bedroom (卧室), Kitchen (厨房), Bathroom (卫生间)
- **AND** each zone has distinct floor color

#### Scenario: Zone floor colors
- **WHEN** zone is displayed
- **THEN** Living Room has cyan-tinted floor (#06b6d4 with opacity)
- **AND** Bedroom has purple-tinted floor (#8b5cf6 with opacity)
- **AND** Kitchen has orange-tinted floor (#f59e0b with opacity)
- **AND** Bathroom has blue-tinted floor (#3b82f6 with opacity)

### Requirement: Zone Labels
The system SHALL display zone labels in 3D space.

#### Scenario: Show zone labels
- **WHEN** 3D house view loads
- **THEN** each zone displays floating text label
- **AND** label shows zone name in Chinese
- **AND** label is positioned at zone center above floor

#### Scenario: Label visibility
- **WHEN** user rotates camera
- **THEN** zone labels remain readable
- **AND** labels face camera (billboard behavior)

### Requirement: Zone Position Presets
The system SHALL provide zone-based position presets for sensor placement.

#### Scenario: Position presets in config panel
- **WHEN** user opens sensor config panel
- **THEN** preset buttons include zone names
- **AND** presets are: 客厅, 卧室, 厨房, 卫生间, 门口
- **AND** each preset sets coordinates to zone center
