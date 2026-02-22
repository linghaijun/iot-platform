## 1. Database Migration

- [x] 1.1 Add aggregation_type column to device_point table
- [x] 1.2 Update DevicePoint entity with aggregationType field

## 2. Backend API Implementation

- [x] 2.1 Create PointChartConfigDTO for chart configuration
- [x] 2.2 Add GET /v1/device-points/{deviceId}/chart-config endpoint
- [x] 2.3 Add PUT /v1/device-points/{pointId}/chart-config endpoint
- [x] 2.4 Create TelemetryAggregateBatchRequest/Response DTOs
- [x] 2.5 Implement POST /v1/telemetry/aggregate-batch endpoint in TelemetryController
- [x] 2.6 Extend InfluxDBService with queryAggregatedDataBatch method
- [x] 2.7 Implement batch aggregation query in InfluxDBServiceImpl

## 3. Frontend Dependencies

- [x] 3.1 Install echarts and vue-echarts packages
- [x] 3.2 Configure ECharts in Vue app

## 4. Frontend API Layer

- [x] 4.1 Add getPointChartConfig API function in device.ts
- [x] 4.2 Add updatePointChartConfig API function in device.ts
- [x] 4.3 Add getTelemetryAggregateBatch API function in telemetry.ts
- [x] 4.4 Add TypeScript interfaces for new API types

## 5. Frontend Components

- [x] 5.1 Create PointChart.vue component for numeric point charts
- [x] 5.2 Create StringDataTable.vue component for string point tables
- [x] 5.3 Create AggregationSelector.vue dropdown component
- [x] 5.4 Create PointChartsGrid.vue for chart grid layout

## 6. Frontend Page Integration

- [x] 6.1 Update detail.vue telemetry tab with chart grid
- [x] 6.2 Add string point tabs section
- [x] 6.3 Integrate aggregation selector with charts
- [x] 6.4 Add show more/less functionality for charts
- [x] 6.5 Connect time range selector with batch API

## 7. Testing

- [x] 7.1 Test aggregation configuration API endpoints
- [x] 7.2 Test batch aggregation query API
- [x] 7.3 Test chart rendering with different aggregation types
- [x] 7.4 Test string point table display
- [x] 7.5 Test time range switching
