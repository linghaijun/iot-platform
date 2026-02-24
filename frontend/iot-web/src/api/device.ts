import request from '@/utils/request'
import type { AxiosPromise } from 'axios'

export interface Device {
  id: number
  deviceName: string
  deviceCode: string
  serialNumber?: string
  deviceTypeId?: number
  apiKey?: string
  status: string
  groupId?: number
  locationId?: number
  lastSeenTime?: string
  description?: string
  createTime?: string
  updateTime?: string
  positionX?: number | null
  positionY?: number | null
  positionZ?: number | null
  showInHouse?: boolean
}

export interface DeviceStatistics {
  total: number
  online: number
  offline: number
  alert: number
  totalChange?: string
  onlineChange?: string
  offlineChange?: string
  alertChange?: string
}

export interface DeviceLocation {
  id: number
  name: string
  x: number
  y: number
  status: string
  type?: string
}

export interface RegionStatistics {
  name: string
  count: number
  percent: number
}

export interface PageParams {
  pageNum?: number
  pageSize?: number
  deviceName?: string
  deviceCode?: string
  status?: string
  groupId?: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export function getDeviceList(params?: PageParams): AxiosPromise<PageResult<Device>> {
  return request({
    url: '/v1/devices',
    method: 'get',
    params
  })
}

export function getAllDevices(): AxiosPromise<Device[]> {
  return request({
    url: '/v1/devices/list',
    method: 'get'
  })
}

export function getDeviceById(id: number): AxiosPromise<Device> {
  return request({
    url: `/v1/devices/${id}`,
    method: 'get'
  })
}

export function getDeviceByCode(deviceCode: string): AxiosPromise<Device> {
  return request({
    url: `/v1/devices/code/${deviceCode}`,
    method: 'get'
  })
}

export function createDevice(data: Device): AxiosPromise<boolean> {
  return request({
    url: '/v1/devices',
    method: 'post',
    data
  })
}

export function updateDevice(data: Device): AxiosPromise<boolean> {
  return request({
    url: '/v1/devices',
    method: 'put',
    data
  })
}

export function deleteDevice(id: number): AxiosPromise<boolean> {
  return request({
    url: `/v1/devices/${id}`,
    method: 'delete'
  })
}

export function updateDeviceStatus(id: number, status: string): AxiosPromise<boolean> {
  return request({
    url: `/v1/devices/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function getDeviceStatistics(): AxiosPromise<DeviceStatistics> {
  return request({
    url: '/v1/devices/statistics',
    method: 'get'
  })
}

export function getDeviceLocations(): AxiosPromise<DeviceLocation[]> {
  return request({
    url: '/v1/devices/locations',
    method: 'get'
  })
}

export function getRegionStatistics(): AxiosPromise<RegionStatistics[]> {
  return request({
    url: '/v1/devices/regions',
    method: 'get'
  })
}

export interface DeviceGroup {
  id: number
  groupName: string
  parentId?: number
  description?: string
  sortOrder?: number
  children?: DeviceGroup[]
  deviceCount?: number
  createTime?: string
  updateTime?: string
}

export interface DeviceGroupPageParams {
  pageNum?: number
  pageSize?: number
  groupName?: string
}

export function getDeviceGroupList(params?: DeviceGroupPageParams): AxiosPromise<PageResult<DeviceGroup>> {
  return request({
    url: '/v1/device-groups',
    method: 'get',
    params
  })
}

export function getDeviceGroupTree(): AxiosPromise<DeviceGroup[]> {
  return request({
    url: '/v1/device-groups/tree',
    method: 'get'
  })
}

export function getDeviceGroupById(id: number): AxiosPromise<DeviceGroup> {
  return request({
    url: `/v1/device-groups/${id}`,
    method: 'get'
  })
}

export function createDeviceGroup(data: DeviceGroup): AxiosPromise<boolean> {
  return request({
    url: '/v1/device-groups',
    method: 'post',
    data
  })
}

export function updateDeviceGroup(data: DeviceGroup): AxiosPromise<boolean> {
  return request({
    url: '/v1/device-groups',
    method: 'put',
    data
  })
}

export function deleteDeviceGroup(id: number): AxiosPromise<boolean> {
  return request({
    url: `/v1/device-groups/${id}`,
    method: 'delete'
  })
}

export interface DeviceType {
  id: number
  typeName: string
  typeCode: string
  description?: string
  icon?: string
  manufacturer?: string
  model?: string
  deviceCount?: number
  createTime?: string
  updateTime?: string
}

export interface DeviceTypePageParams {
  pageNum?: number
  pageSize?: number
  typeName?: string
  typeCode?: string
}

export function getDeviceTypeList(params?: DeviceTypePageParams): AxiosPromise<PageResult<DeviceType>> {
  return request({
    url: '/v1/device-types',
    method: 'get',
    params
  })
}

export function getAllDeviceTypes(): AxiosPromise<DeviceType[]> {
  return request({
    url: '/v1/device-types/list',
    method: 'get'
  })
}

export function getDeviceTypeById(id: number): AxiosPromise<DeviceType> {
  return request({
    url: `/v1/device-types/${id}`,
    method: 'get'
  })
}

export function createDeviceType(data: DeviceType): AxiosPromise<boolean> {
  return request({
    url: '/v1/device-types',
    method: 'post',
    data
  })
}

export function updateDeviceType(data: DeviceType): AxiosPromise<boolean> {
  return request({
    url: '/v1/device-types',
    method: 'put',
    data
  })
}

export function deleteDeviceType(id: number): AxiosPromise<boolean> {
  return request({
    url: `/v1/device-types/${id}`,
    method: 'delete'
  })
}

export interface DevicePoint {
  id: number
  deviceId: number
  pointIdentifier: string
  pointName: string
  dataType: string
  precision?: number
  unit?: string
  accessMode: string
  customValue?: string
  description?: string
  createTime?: string
  updateTime?: string
  aggregationType?: string
  showInHouse?: boolean
  displayOrder?: number
}

export interface DevicePosition {
  positionX: number | null
  positionY: number | null
  positionZ: number | null
}

export interface HouseViewPoint {
  id: number
  pointIdentifier: string
  pointName: string
  dataType: string
  precision?: number
  unit?: string
  showInHouse: boolean
  displayOrder: number
  latestValue?: unknown
  updateTime?: string
}

export interface HouseViewDevice {
  id: number
  deviceName: string
  deviceCode: string
  status: string
  deviceTypeId?: number
  typeCode?: string
  positionX: number | null
  positionY: number | null
  positionZ: number | null
  showInHouse: boolean
  points: HouseViewPoint[]
}

export interface PointDisplayConfig {
  pointId: number
  showInHouse?: boolean
  displayOrder?: number
  precision?: number
}

export interface PointChartConfig {
  id: number
  deviceId: number
  pointIdentifier: string
  pointName: string
  dataType: string
  precision?: number
  unit?: string
  aggregationType: string
}

export function getDevicePoints(deviceId: number): AxiosPromise<DevicePoint[]> {
  return request({
    url: `/v1/device-points/device/${deviceId}`,
    method: 'get'
  })
}

export function getPointChartConfig(deviceId: number): AxiosPromise<PointChartConfig[]> {
  return request({
    url: `/v1/device-points/chart-config/${deviceId}`,
    method: 'get'
  })
}

export function updatePointChartConfig(pointId: number, aggregationType: string): AxiosPromise<boolean> {
  return request({
    url: `/v1/device-points/chart-config/${pointId}`,
    method: 'put',
    params: { aggregationType }
  })
}

export function updateDevicePosition(id: number, position: DevicePosition): AxiosPromise<boolean> {
  return request({
    url: `/v1/devices/${id}/position`,
    method: 'put',
    data: position
  })
}

export function updateDeviceHouseDisplay(id: number, showInHouse: boolean): AxiosPromise<boolean> {
  return request({
    url: `/v1/devices/${id}/house-display`,
    method: 'put',
    params: { showInHouse }
  })
}

export function getHouseViewDevices(): AxiosPromise<HouseViewDevice[]> {
  return request({
    url: '/v1/devices/house-view',
    method: 'get'
  })
}

export function updatePointHouseDisplay(id: number, config: PointDisplayConfig): AxiosPromise<boolean> {
  return request({
    url: `/v1/device-points/${id}/house-display`,
    method: 'put',
    data: config
  })
}

export function batchUpdatePointHouseDisplay(configs: PointDisplayConfig[]): AxiosPromise<boolean> {
  return request({
    url: '/v1/device-points/house-display/batch',
    method: 'put',
    data: configs
  })
}
