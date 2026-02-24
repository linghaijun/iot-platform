export type SensorTypeCode = 
  | 'temperature' 
  | 'humidity' 
  | 'door' 
  | 'window' 
  | 'smoke' 
  | 'motion'
  | 'default'

export interface SensorTypeConfig {
  typeCode: SensorTypeCode
  name: string
  nameZh: string
}

export const SENSOR_TYPE_CONFIG: Record<string, SensorTypeConfig> = {
  temperature: {
    typeCode: 'temperature',
    name: 'Temperature',
    nameZh: '温度传感器'
  },
  humidity: {
    typeCode: 'humidity',
    name: 'Humidity',
    nameZh: '湿度传感器'
  },
  door: {
    typeCode: 'door',
    name: 'Door',
    nameZh: '门磁传感器'
  },
  window: {
    typeCode: 'window',
    name: 'Window',
    nameZh: '窗户传感器'
  },
  smoke: {
    typeCode: 'smoke',
    name: 'Smoke',
    nameZh: '烟雾探测器'
  },
  motion: {
    typeCode: 'motion',
    name: 'Motion',
    nameZh: '人体感应'
  },
  default: {
    typeCode: 'default',
    name: 'Default',
    nameZh: '通用传感器'
  }
}

export function getSensorTypeConfig(typeCode?: string): SensorTypeConfig {
  if (!typeCode) return SENSOR_TYPE_CONFIG.default
  return SENSOR_TYPE_CONFIG[typeCode] || SENSOR_TYPE_CONFIG.default
}
