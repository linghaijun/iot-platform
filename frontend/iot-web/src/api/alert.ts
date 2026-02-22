import request from '@/utils/request'
import type { AxiosPromise } from 'axios'

export interface Alert {
  id: number
  ruleId?: number
  deviceId: number
  deviceName?: string
  pointIdentifier?: string
  triggerValue?: number
  thresholdValue?: number
  severity: string
  status: string
  triggerTime: string
  acknowledgeTime?: string
  acknowledgeBy?: number
  recoverTime?: string
  closeTime?: string
  description: string
  createTime?: string
  updateTime?: string
}

export interface AlertStatistics {
  total: number
  critical: number
  warning: number
  info: number
  unacknowledged: number
}

export interface AlertQueryParams {
  pageNum?: number
  pageSize?: number
  deviceId?: number
  severity?: string
  status?: string
  startTime?: string
  endTime?: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export function getAlertList(params?: AlertQueryParams): AxiosPromise<PageResult<Alert>> {
  return request({
    url: '/v1/alerts',
    method: 'get',
    params
  })
}

export function getRecentAlerts(limit: number = 10): AxiosPromise<Alert[]> {
  return request({
    url: '/v1/alerts/recent',
    method: 'get',
    params: { limit }
  })
}

export function getAlertById(id: number): AxiosPromise<Alert> {
  return request({
    url: `/v1/alerts/${id}`,
    method: 'get'
  })
}

export function acknowledgeAlert(id: number): AxiosPromise<boolean> {
  return request({
    url: `/v1/alerts/${id}/acknowledge`,
    method: 'put'
  })
}

export function closeAlert(id: number): AxiosPromise<boolean> {
  return request({
    url: `/v1/alerts/${id}/close`,
    method: 'put'
  })
}

export function getAlertStatistics(): AxiosPromise<AlertStatistics> {
  return request({
    url: '/v1/alerts/statistics',
    method: 'get'
  })
}
