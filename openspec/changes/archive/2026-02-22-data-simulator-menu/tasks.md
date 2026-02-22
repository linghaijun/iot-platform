## 1. API Layer

- [x] 1.1 Create `frontend/iot-web/src/api/simulator.ts` with TypeScript interfaces
- [x] 1.2 Implement API functions: configure, start, stop, pause, resume, getStatus
- [x] 1.3 Implement device control APIs: triggerOffline, triggerOnline, triggerAlert
- [x] 1.4 Add device type and point APIs: getAllDeviceTypes, getDeviceTypePoints

## 2. Router Configuration

- [x] 2.1 Add simulator route to `frontend/iot-web/src/router/index.ts`
- [x] 2.2 Configure route meta with title and icon

## 3. Layout Menu

- [x] 3.1 Add simulator menu item to `frontend/iot-web/src/views/layout/index.vue`
- [x] 3.2 Create SimulatorIcon SVG component
- [x] 3.3 Position menu between devices and alerts

## 4. Backend Configuration

- [x] 4.1 Add simulator route to API Gateway `application.yml`
- [x] 4.2 Fix SimulatorController API path format to `/api/v1/simulator`

## 5. Simulator Page

- [x] 5.1 Create `frontend/iot-web/src/views/simulator/index.vue`
- [x] 5.2 Implement status card component showing simulator state
- [x] 5.3 Implement configuration form with device count, frequency, device type
- [x] 5.4 Implement device type selection dropdown
- [x] 5.5 Implement point selection from device type points
- [x] 5.6 Implement point configuration section with remove button
- [x] 5.7 Implement control buttons (start/stop/pause/resume)
- [x] 5.8 Implement device list with status indicators
- [x] 5.9 Add device control buttons (offline/online/alert)
- [x] 5.10 Implement auto-refresh polling (5 second interval)

## 6. Integration & Testing

- [x] 6.1 Test menu navigation
- [x] 6.2 Test API integration with backend
- [x] 6.3 Test simulator control flow
- [x] 6.4 Test device type selection and point loading
- [x] 6.5 Test point selection and removal
- [x] 6.6 Verify responsive layout
