# house-zone-layout Specification

## Purpose
扩大房屋尺寸并划分功能区域，使 3D 房屋视图更接近真实家庭空间布局。

## Requirements

### Requirement: House Size Expansion
The system SHALL display a larger house model with realistic proportions.

#### Scenario: Default house dimensions
- **WHEN** 3D house view loads
- **THEN** house width is 40 meters
- **AND** house depth is 32 meters
- **AND** house height is 4 meters
- **AND** wall thickness is 0.15 meters

#### Scenario: Camera initial position
- **WHEN** 3D house view loads
- **THEN** camera is positioned at [35, 25, 35]
- **AND** camera looks at center [0, 0, 0]
- **AND** camera FOV is 50 degrees

### Requirement: Zone Division
The system SHALL divide the house into functional zones with visual indicators.

#### Scenario: Zone layout
- **WHEN** 3D house view loads
- **THEN** house is divided into 4 zones
- **AND** zones are: Living Room (客厅), Bedroom (卧室), Kitchen (厨房), Bathroom (卫生间)
- **AND** each zone is 16x12 meters
- **AND** each zone has distinct floor color

#### Scenario: Zone floor colors
- **WHEN** zone is displayed
- **THEN** Living Room has cyan-tinted floor (#06b6d4 with 35% opacity)
- **AND** Bedroom has purple-tinted floor (#8b5cf6 with 35% opacity)
- **AND** Kitchen has orange-tinted floor (#f59e0b with 35% opacity)
- **AND** Bathroom has blue-tinted floor (#3b82f6 with 35% opacity)

### Requirement: Zone Labels
The system SHALL display zone labels in 3D space that follow camera movement.

#### Scenario: Show zone labels
- **WHEN** 3D house view loads
- **THEN** each zone displays floating text label
- **AND** label shows zone name in Chinese
- **AND** label is positioned at zone center at height 0.5m

#### Scenario: Label layering
- **WHEN** config panel or popup is displayed
- **THEN** zone labels have z-index below popups (range [1, 100])
- **AND** labels do not interfere with UI interactions

### Requirement: Zone Position Presets
The system SHALL provide zone-based position presets for sensor placement.

#### Scenario: Position presets in config panel
- **WHEN** user opens sensor config panel
- **THEN** preset buttons include zone names
- **AND** presets include: 客厅-中心, 客厅-角落1, 客厅-角落2, etc.
- **AND** each room has 3 position presets
- **AND** total of 13 presets available

### Requirement: Camera Control
The system SHALL prevent automatic camera reset during data refresh.

#### Scenario: Disable auto reset
- **WHEN** data refreshes in background
- **THEN** camera position remains unchanged
- **AND** OrbitControls enable-reset is false
- **AND** user's view is preserved
