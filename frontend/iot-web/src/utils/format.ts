/**
 * 根据测点精度格式化数值显示
 * @param value - 要格式化的值
 * @param options - 格式化选项
 * @param options.dataType - 数据类型 (float, integer, boolean, string)
 * @param options.precision - 小数精度 (0-6)
 * @param options.unit - 单位
 * @returns 格式化后的字符串
 */
export interface FormatValueOptions {
  dataType?: string
  precision?: number
  unit?: string
}

export function formatValueByPrecision(
  value: unknown,
  options: FormatValueOptions = {}
): string {
  const { dataType, precision, unit } = options

  // 处理空值
  if (value === null || value === undefined) {
    return '-'
  }

  // 处理布尔类型
  if (dataType === 'boolean' || typeof value === 'boolean') {
    const boolValue = typeof value === 'boolean' ? value : value === 'true' || value === '1'
    return boolValue ? 'ON' : 'OFF'
  }

  // 处理字符串类型
  if (dataType === 'string' && typeof value === 'string') {
    const num = parseFloat(value)
    if (isNaN(num)) {
      return unit ? `${value} ${unit}` : value
    }
    // 如果字符串可以解析为数字，继续按数值处理
  }

  // 处理数值类型 (float, integer, 或未指定类型但值为数值)
  if (
    dataType === 'float' ||
    dataType === 'integer' ||
    dataType === 'double' ||
    typeof value === 'number'
  ) {
    const numValue = typeof value === 'number' ? value : parseFloat(String(value))

    if (isNaN(numValue)) {
      return unit ? `${value} ${unit}` : String(value)
    }

    // 确定精度：优先使用传入的精度，否则默认为 2
    const actualPrecision = precision !== undefined ? Math.max(0, Math.min(6, precision)) : 2

    // 格式化数值
    const formattedValue = numValue.toFixed(actualPrecision)

    return unit ? `${formattedValue} ${unit}` : formattedValue
  }

  // 默认情况：直接返回字符串形式
  const stringValue = String(value)
  return unit ? `${stringValue} ${unit}` : stringValue
}

/**
 * 格式化时间戳为本地时间字符串
 * @param time - 时间字符串或时间戳
 * @returns 格式化后的时间字符串
 */
export function formatTime(time: string | Date | number | null | undefined): string {
  if (!time) return '-'

  try {
    const date = new Date(time)
    if (isNaN(date.getTime())) return '-'

    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    })
  } catch {
    return '-'
  }
}

/**
 * 格式化数字（添加千分位分隔符）
 * @param num - 数字
 * @param precision - 小数精度
 * @returns 格式化后的字符串
 */
export function formatNumber(num: number, precision: number = 2): string {
  if (isNaN(num)) return '-'
  return num.toLocaleString('zh-CN', {
    minimumFractionDigits: precision,
    maximumFractionDigits: precision
  })
}
