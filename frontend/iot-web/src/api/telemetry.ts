import request from '@/utils/request'
import type { AxiosPromise } from 'axios'

export interface TelemetryData {
  measurement: string
  deviceId: string
  pointId: string
  value: number | string
  timestamp?: number
}

export interface TelemetryQuery {
  measurement: string
  deviceId: string
  pointId?: string
  startTime: number
  endTime: number
}

export interface TelemetryAggregate {
  measurement: string
  deviceId: string
  pointId?: string
  aggregation?: string
  interval?: number
  startTime: number
  endTime: number
}

export interface TelemetryPoint {
  time: string
  value: number
}

export interface TelemetrySeries {
  name: string
  pointId: string
  unit?: string
  data: TelemetryPoint[]
}

export interface LatestTelemetry {
  deviceId: string
  pointId: string
  value: number | string
  timestamp: string
  unit?: string
}

export function writeTelemetry(data: TelemetryData): AxiosPromise<boolean> {
  return request({
    url: '/v1/telemetry',
    method: 'post',
    data
  })
}

export function writeTelemetryBatch(dataList: TelemetryData[]): AxiosPromise<boolean> {
  return request({
    url: '/v1/telemetry/batch',
    method: 'post',
    data: dataList
  })
}

export function getLatestTelemetry(
  measurement: string,
  deviceId: string,
  pointId: string
): AxiosPromise<LatestTelemetry> {
  return request({
    url: '/v1/telemetry/latest',
    method: 'get',
    params: { measurement, deviceId, pointId }
  })
}

export function getHistoricalTelemetry(params: TelemetryQuery): AxiosPromise<TelemetrySeries[]> {
  return request({
    url: '/v1/telemetry/history',
    method: 'get',
    params
  })
}

export function getAggregatedTelemetry(params: TelemetryAggregate): AxiosPromise<TelemetrySeries[]> {
  return request({
    url: '/v1/telemetry/aggregate',
    method: 'get',
    params: {
      ...params,
      aggregation: params.aggregation || 'mean',
      interval: params.interval || 3600000
    }
  })
}

export function getDashboardChartData(
  deviceId: string,
  points: string[],
  timeRange: '1h' | '6h' | '24h' | '7d' = '1h'
): AxiosPromise<TelemetrySeries[]> {
  const now = Date.now()
  const rangeMap = {
    '1h': 3600000,
    '6h': 21600000,
    '24h': 86400000,
    '7d': 604800000
  }
  const intervalMap = {
    '1h': 300000,
    '6h': 1800000,
    '24h': 3600000,
    '7d': 86400000
  }
  
  const startTime = now - rangeMap[timeRange]
  const interval = intervalMap[timeRange]
  
  return request({
    url: '/v1/telemetry/aggregate',
    method: 'get',
    params: {
      measurement: 'telemetry',
      deviceId,
      aggregation: 'mean',
      interval,
      startTime,
      endTime: now
    }
  })
}

export interface DeviceShadowData {
  [pointIdentifier: string]: {
    value: number | string | boolean | null
    timestamp?: string
  }
}

export function getDeviceShadow(deviceId: number): AxiosPromise<DeviceShadowData> {
  return request({
    url: `/v1/device-shadow/${deviceId}`,
    method: 'get'
  })
}

export function getDeviceShadowBatch(deviceIds: number[]): AxiosPromise<Record<number, DeviceShadowData>> {
  return request({
    url: '/v1/device-shadow/batch',
    method: 'post',
    data: { deviceIds }
  })
}

export interface TelemetryAggregateBatchRequest {
  measurement: string
  deviceId: string
  points: Array<{
    pointId: string
    aggregation?: string
  }>
  startTime: number
  endTime: number
  interval?: number
}

export interface TelemetryBatchDataPoint {
  time: string
  value: number | string | null
}

export interface TelemetryBatchSeries {
  pointId: string
  name: string
  unit?: string
  data: TelemetryBatchDataPoint[]
}

export function getTelemetryAggregateBatch(
  req: TelemetryAggregateBatchRequest
): AxiosPromise<TelemetryBatchSeries[]> {
  return request({
    url: '/v1/telemetry/aggregate-batch',
    method: 'post',
    data: req
  })
}

export function getDashboardChartDataBatch(
  deviceId: string,
  points: Array<{ pointId: string; aggregation: string }>,
  timeRange: '1h' | '6h' | '24h' | '7d' = '1h'
): AxiosPromise<TelemetryBatchSeries[]> {
  const now = Date.now()
  const rangeMap = {
    '1h': 3600000,
    '6h': 21600000,
    '24h': 86400000,
    '7d': 604800000
  }
  const intervalMap = {
    '1h': 300000,
    '6h': 1800000,
    '24h': 3600000,
    '7d': 86400000
  }
  
  return getTelemetryAggregateBatch({
    measurement: 'telemetry',
    deviceId,
    points,
    startTime: now - rangeMap[timeRange],
    endTime: now,
    interval: intervalMap[timeRange]
  })
}
