# simulator-multi-instance Specification

## Purpose
多实例模拟器管理能力，支持同时运行多个模拟器配置，每个配置独立控制。

## Requirements

### Requirement: Multi-Instance Management
The system SHALL support running multiple simulator instances simultaneously.

#### Scenario: Start multiple instances
- **WHEN** user starts simulator for config A and config B
- **THEN** both instances run independently
- **AND** each instance has its own devices and data generation

#### Scenario: Stop one instance while others running
- **WHEN** user stops simulator for config A
- **THEN** config A instance stops
- **AND** config B instance continues running

### Requirement: Instance Isolation
Each simulator instance SHALL be completely isolated from others.

#### Scenario: Independent device lists
- **WHEN** config A has 5 devices and config B has 3 devices
- **THEN** each instance manages its own device list
- **AND** device IDs do not conflict

#### Scenario: Independent data generation
- **WHEN** config A generates data at 1000ms frequency
- **AND** config B generates data at 500ms frequency
- **THEN** each instance generates data at its own frequency
- **AND** value generators are independent

### Requirement: Instance Lifecycle
The system SHALL manage the complete lifecycle of simulator instances.

#### Scenario: Create instance on configure
- **WHEN** user configures simulator with a configId
- **THEN** a new instance is created if not exists
- **OR** existing instance is updated

#### Scenario: Remove instance on config delete
- **WHEN** user deletes a configuration
- **THEN** the associated instance is stopped and removed
- **AND** all resources are cleaned up

### Requirement: API with ConfigId
All simulator control APIs SHALL accept a configId parameter.

#### Scenario: Start with configId
- **WHEN** user calls start API with configId=1
- **THEN** simulator instance for config 1 starts
- **AND** other instances are not affected

#### Scenario: Stop with configId
- **WHEN** user calls stop API with configId=1
- **THEN** simulator instance for config 1 stops
- **AND** other instances continue running

#### Scenario: Get status with configId
- **WHEN** user calls status API with configId=1
- **THEN** status for config 1 instance is returned

#### Scenario: Get all statuses
- **WHEN** user calls status API without configId
- **THEN** statuses for all instances are returned

### Requirement: Device Control with ConfigId
Device control operations SHALL accept configId to identify the target instance.

#### Scenario: Trigger device offline with configId
- **WHEN** user triggers offline for device X in config 1
- **THEN** device X in instance 1 goes offline
- **AND** device X in other instances is not affected

#### Scenario: Trigger device online with configId
- **WHEN** user triggers online for device X in config 1
- **THEN** device X in instance 1 goes online

#### Scenario: Trigger alert with configId
- **WHEN** user triggers alert for device X in config 1
- **THEN** alert is triggered in instance 1
- **AND** alert event is published to MQTT
