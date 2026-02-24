# sensor-hover-card Specification

## Purpose
在鼠标悬停传感器时显示测点数据预览卡片，提升交互效率，无需点击即可查看关键数据。

## Requirements

### Requirement: Hover Card Display
The system SHALL display a data preview card when user hovers over a sensor marker.

#### Scenario: Show hover card on hover
- **WHEN** user hovers over a sensor marker for 300ms
- **THEN** system displays hover card near cursor position
- **AND** card shows device name and status
- **AND** card shows up to 3 visible points with values

#### Scenario: Hide hover card on leave
- **WHEN** user moves cursor away from sensor marker
- **THEN** system hides hover card immediately
- **AND** no card is displayed

#### Scenario: Quick hover dismiss
- **WHEN** user hovers over sensor for less than 300ms
- **THEN** hover card is NOT displayed
- **AND** prevents flickering during quick cursor movement

### Requirement: Hover Card Content
The hover card SHALL display key device information and point values.

#### Scenario: Display device info
- **WHEN** hover card is displayed
- **THEN** card shows device name as title
- **AND** card shows status indicator with color
- **AND** card shows device code in subtitle

#### Scenario: Display point values
- **WHEN** hover card is displayed
- **THEN** card shows points with showInHouse=true
- **AND** each point shows name, value, and unit
- **AND** points are sorted by displayOrder
- **AND** values update every 5 seconds from shadow data

#### Scenario: Limit displayed points
- **WHEN** device has more than 3 visible points
- **THEN** card shows only first 3 points
- **AND** card shows "+N more" indicator if additional points exist

#### Scenario: No visible points
- **WHEN** device has no points with showInHouse=true
- **THEN** card shows "暂无测点数据" message
- **AND** card still displays device name and status

### Requirement: Hover Card Positioning
The hover card SHALL be positioned to avoid screen boundaries.

#### Scenario: Position within viewport
- **WHEN** hover card would extend beyond viewport edge
- **THEN** card is repositioned to stay within viewport
- **AND** card maintains small offset from cursor

#### Scenario: Position follows cursor
- **WHEN** user moves cursor while hovering
- **THEN** card position updates to follow cursor
- **AND** card maintains consistent offset

### Requirement: Real-time Data Updates
The hover card SHALL display real-time data that updates automatically.

#### Scenario: Data refreshes from shadow map
- **WHEN** shadow data is refreshed (every 5 seconds)
- **THEN** hover card shows updated values
- **AND** device reference is looked up by ID from devices array
- **AND** shadow data is merged with device data for display
