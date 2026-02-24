import request from '@/utils/request'

export interface DeviceType {
  id: number
  typeName: string
  typeCode: string
  description?: string
}

export interface DeviceTypePoint {
  id: number
  deviceTypeId: number
  pointName: string
  pointIdentifier: string
  dataType: string
  unit: string
  accessMode: string
  defaultValue?: string
  description?: string
}

export interface PointConfig {
  pointId: string
  pointName: string
  dataType: string
  unit: string
  pattern: string
  minValue?: number
  maxValue?: number
  constantValue?: number
  waveFrequency?: number
  waveAmplitude?: number
  waveOffset?: number
  linearStep?: number
}

export interface RealDevice {
  id: number
  deviceName: string
  deviceCode: string
  serialNumber?: string
  deviceTypeId?: number
  status: string
  groupId?: number
  locationId?: number
  description?: string
}

export interface SimulatorConfigRequest {
  name?: string
  deviceCount?: number
  dataFrequencyMs?: number
  deviceTypeId?: number
  pointConfigs?: PointConfig[]
  deviceIds?: number[]
  configId?: number
}

export interface SavedSimulatorConfig {
  id: number
  name: string
  deviceCount: number
  dataFrequencyMs: number
  deviceTypeId?: number
  pointConfigs?: string
  deviceIds?: string
  status: string
  createTime: string
  updateTime: string
}

export type SimulatorStatus = 'RUNNING' | 'STOPPED' | 'PAUSED'

export interface SimulatedDevice {
  deviceId: string
  deviceCode: string
  deviceName: string
  status: 'ONLINE' | 'OFFLINE'
  points?: SimulatedPoint[]
  realDeviceId?: number
}

export interface SimulatedPoint {
  pointId: string
  pointName: string
  dataType: string
  unit: string
  currentValue?: number
}

export interface SimulatorStatusResponse {
  id: string
  name: string
  status: SimulatorStatus
  deviceCount: number
  dataFrequencyMs: number
  activeDeviceCount: number
  totalDataPointsGenerated: number
  startTime?: string
  lastDataTime?: string
  devices?: SimulatedDevice[]
  configId?: number
  deviceTypeId?: number
  pointConfigs?: PointConfig[]
  deviceIds?: number[]
}

export interface DeviceControlRequest {
  deviceId: string
  parameters?: Record<string, unknown>
}

export function configureSimulator(data: SimulatorConfigRequest) {
  return request.post<any, { data: SimulatorStatusResponse }>('/v1/simulator/configure', data)
}

export function saveSimulatorConfig(data: SimulatorConfigRequest) {
  return request.post<any, { data: number }>('/v1/simulator/save-config', data)
}

export function getSimulatorConfigs() {
  return request.get<any, { data: SavedSimulatorConfig[] }>('/v1/simulator/configs')
}

export function loadSimulatorConfig(configId: number) {
  return request.post<any, { data: SimulatorStatusResponse }>(`/v1/simulator/load-config/${configId}`)
}

export function deleteSimulatorConfig(configId: number) {
  return request.delete<any, { data: boolean }>(`/v1/simulator/configs/${configId}`)
}

export function getRealDevices() {
  return request.get<any, { data: RealDevice[] }>('/v1/simulator/devices')
}

export function startSimulator() {
  return request.post<any, { data: string }>('/v1/simulator/start')
}

export function stopSimulator() {
  return request.post<any, { data: string }>('/v1/simulator/stop')
}

export function pauseSimulator() {
  return request.post<any, { data: string }>('/v1/simulator/pause')
}

export function resumeSimulator() {
  return request.post<any, { data: string }>('/v1/simulator/resume')
}

export function getSimulatorStatus() {
  return request.get<any, { data: SimulatorStatusResponse }>('/v1/simulator/status')
}

export function triggerDeviceOffline(data: DeviceControlRequest) {
  return request.post<any, { data: string }>('/v1/simulator/device/offline', data)
}

export function triggerDeviceOnline(data: DeviceControlRequest) {
  return request.post<any, { data: string }>('/v1/simulator/device/online', data)
}

export function triggerAlert(data: DeviceControlRequest) {
  return request.post<any, { data: string }>('/v1/simulator/device/alert', data)
}

export function getAllDeviceTypes() {
  return request.get<any, { data: DeviceType[] }>('/v1/device-types/list')
}

export function getDeviceTypePoints(deviceTypeId: number) {
  return request.get<any, { data: DeviceTypePoint[] }>(`/v1/device-type-points/device-type/${deviceTypeId}`)
}
