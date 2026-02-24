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
  precision?: number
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

export type SimulatorStatus = 'RUNNING' | 'STOPPED' | 'PAUSED' | 'IDLE'

export interface SimulatedDevice {
  deviceId: string
  deviceCode: string
  deviceName: string
  status: 'ONLINE' | 'OFFLINE' | 'ALERT'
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

// 配置模拟器
export function configureSimulator(configId: number | null, data: SimulatorConfigRequest) {
  const params = configId ? { configId } : {}
  return request.post<any, { data: SimulatorStatusResponse }>('/v1/simulator/configure', data, { params })
}

// 保存模拟器配置
export function saveSimulatorConfig(data: SimulatorConfigRequest) {
  return request.post<any, { data: number }>('/v1/simulator/save-config', data)
}

// 获取所有模拟器配置
export function getSimulatorConfigs() {
  return request.get<any, { data: SavedSimulatorConfig[] }>('/v1/simulator/configs')
}

// 加载模拟器配置
export function loadSimulatorConfig(configId: number) {
  return request.post<any, { data: SimulatorStatusResponse }>(`/v1/simulator/load-config/${configId}`)
}

// 删除模拟器配置
export function deleteSimulatorConfig(configId: number) {
  return request.delete<any, { data: boolean }>(`/v1/simulator/configs/${configId}`)
}

// 获取所有真实设备
export function getRealDevices() {
  return request.get<any, { data: RealDevice[] }>('/v1/simulator/devices')
}

// 启动模拟器
export function startSimulator(configId: number) {
  return request.post<any, { data: string }>(`/v1/simulator/start?configId=${configId}`)
}

// 停止模拟器
export function stopSimulator(configId: number) {
  return request.post<any, { data: string }>(`/v1/simulator/stop?configId=${configId}`)
}

// 暂停模拟器
export function pauseSimulator(configId: number) {
  return request.post<any, { data: string }>(`/v1/simulator/pause?configId=${configId}`)
}

// 恢复模拟器
export function resumeSimulator(configId: number) {
  return request.post<any, { data: string }>(`/v1/simulator/resume?configId=${configId}`)
}

// 获取单个模拟器状态
export function getSimulatorStatus(configId: number) {
  return request.get<any, { data: SimulatorStatusResponse }>(`/v1/simulator/status?configId=${configId}`)
}

// 获取所有模拟器状态
export function getAllSimulatorStatus() {
  return request.get<any, { data: SimulatorStatusResponse[] }>('/v1/simulator/status')
}

// 触发设备离线
export function triggerDeviceOffline(configId: number, data: DeviceControlRequest) {
  return request.post<any, { data: string }>(`/v1/simulator/device/offline?configId=${configId}`, data)
}

// 触发设备上线
export function triggerDeviceOnline(configId: number, data: DeviceControlRequest) {
  return request.post<any, { data: string }>(`/v1/simulator/device/online?configId=${configId}`, data)
}

// 触发告警
export function triggerAlert(configId: number, data: DeviceControlRequest) {
  return request.post<any, { data: string }>(`/v1/simulator/device/alert?configId=${configId}`, data)
}

// 获取所有设备类型
export function getAllDeviceTypes() {
  return request.get<any, { data: DeviceType[] }>('/v1/device-types/list')
}

// 获取设备类型点位
export function getDeviceTypePoints(deviceTypeId: number) {
  return request.get<any, { data: DeviceTypePoint[] }>(`/v1/device-type-points/device-type/${deviceTypeId}`)
}
