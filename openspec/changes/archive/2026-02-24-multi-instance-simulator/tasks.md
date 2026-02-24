# Tasks: Multi-Instance Simulator

## 1. Backend Core Implementation

- [x] 1.1 Create SimulatorInstance entity class with device management and scheduling
- [x] 1.2 Create SimulatorInstanceManager service for managing multiple instances
- [x] 1.3 Refactor SimulatorControlService to support multi-instance operations
- [x] 1.4 Add updateConfig method to SimulatorConfigServiceImpl
- [x] 1.5 Update MqttDataPublisher to accept external ValueGenerator parameter

## 2. Backend API Updates

- [x] 2.1 Update SimulatorController start endpoint to accept configId parameter
- [x] 2.2 Update SimulatorController stop endpoint to accept configId parameter
- [x] 2.3 Update SimulatorController pause endpoint to accept configId parameter
- [x] 2.4 Update SimulatorController resume endpoint to accept configId parameter
- [x] 2.5 Update SimulatorController status endpoint to support configId and return all statuses
- [x] 2.6 Update SimulatorController device control endpoints to accept configId parameter
- [x] 2.7 Update SimulatorController configure endpoint to accept configId parameter

## 3. Frontend API Updates

- [x] 3.1 Update simulator.ts API definitions to include configId parameters
- [x] 3.2 Add getAllStatuses API function for fetching all instance statuses

## 4. Frontend UI Refactoring

- [x] 4.1 Refactor simulator page to display configuration list with status
- [x] 4.2 Add independent control buttons for each configuration
- [x] 4.3 Update status polling to fetch all instance statuses
- [x] 4.4 Update device control to include configId parameter
- [x] 4.5 Remove single-instance status display section

## 5. Testing and Verification

- [ ] 5.1 Test starting multiple simulator instances simultaneously
- [ ] 5.2 Test stopping one instance while others continue running
- [ ] 5.3 Test device control with configId isolation
- [ ] 5.4 Verify MQTT data publishing from multiple instances
- [ ] 5.5 Test configuration deletion with running instance cleanup
