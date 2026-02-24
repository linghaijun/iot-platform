## 1. Backend API Enhancement

- [x] 1.1 Add deviceTypeId and typeCode fields to HouseViewDeviceDTO
- [x] 1.2 Update DeviceMapper to JOIN with device_type table for house view query
- [x] 1.3 Test house view API returns device type information

## 2. Frontend Type Definitions

- [x] 2.1 Update HouseViewDevice interface in device.ts to include deviceTypeId and typeCode
- [x] 2.2 Create sensor type icon mapping configuration (typeCode to 3D shape)

## 3. Sensor Type Icons Implementation

- [x] 3.1 Create type icon geometry components (temperature, humidity, door, window, smoke, motion)
- [x] 3.2 Update SensorMarker.vue to render different shapes based on typeCode
- [x] 3.3 Add fallback to default cylinder for unknown types

## 4. Status Color Enhancement

- [x] 4.1 Increase LED sphere size and emissive intensity for Online/Alert states
- [x] 4.2 Add reduced opacity for Offline state sensors
- [x] 4.3 Implement pulsing animation for Alert state LED

## 5. Hover Card Component

- [x] 5.1 Create SensorHoverCard.vue component with device info and point values
- [x] 5.2 Implement TresJS event-based hover detection (pointerenter/pointerleave)
- [x] 5.3 Add 300ms delay before showing hover card
- [x] 5.4 Position hover card to avoid viewport boundaries
- [x] 5.5 Use computed to get real-time device data from devices array

## 6. House Zone Layout

- [x] 6.1 Update HouseModel.vue with larger dimensions (40x32x4m)
- [x] 6.2 Add zone floor colors for Living Room, Bedroom, Kitchen, Bathroom
- [x] 6.3 Add zone labels using TresJS Html component with 3D position
- [x] 6.4 Update camera initial position [35, 25, 35]
- [x] 6.5 Update position presets in SensorConfigPanel.vue (13 presets per room)
- [x] 6.6 Disable OrbitControls auto-reset with `:enable-reset="false"`

## 7. Silent Data Refresh

- [x] 7.1 Remove loading state binding from auto-refresh in house3d/index.vue
- [x] 7.2 Keep loading animation only for manual refresh button click
- [x] 7.3 Add silent error handling for background refresh
- [x] 7.4 Separate shadow data storage (shadowDataMap) from devices
- [x] 7.5 Use v-memo directive to prevent SensorMarker re-rendering
- [x] 7.6 Use computed to merge shadow data for card components

## 8. Z-index and Layering

- [x] 8.1 Zone labels z-index range [1, 100] to stay below popups
- [x] 8.2 SensorConfigPanel z-index: 10005
- [x] 8.3 SensorPopup/SensorHoverCard z-index: 10000
- [x] 8.4 ElMessage z-index: 99999

## 9. Testing and Verification

- [x] 9.1 Verify all sensor types display correct icons
- [x] 9.2 Verify status colors are prominent and distinguishable
- [x] 9.3 Verify hover card appears and positions correctly
- [x] 9.4 Verify zone layout and labels display correctly
- [x] 9.5 Verify data refreshes silently in background
- [x] 9.6 Verify 3D scene does not reset on data refresh
- [x] 9.7 Verify zone labels stay below config panel
