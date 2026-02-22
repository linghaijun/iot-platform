<template>
  <div>
    <div class="mb-6">
      <button @click="goBack" class="flex items-center text-iot-muted hover:text-white">
        <svg class="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
        返回设备列表
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-8">
      <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-iot-primary"></div>
    </div>

    <div v-else-if="error" class="text-center py-8">
      <p class="text-iot-danger mb-4">{{ error }}</p>
      <button @click="fetchDevice" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg">
        重试
      </button>
    </div>

    <div v-else-if="device">
      <div class="glass-card p-6 mb-6">
        <div class="flex items-center justify-between">
          <div class="flex items-center">
            <div class="w-14 h-14 rounded-xl bg-iot-primary/20 flex items-center justify-center mr-4">
              <svg class="w-7 h-7 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
              </svg>
            </div>
            <div>
              <h1 class="text-2xl font-bold text-white">{{ device.deviceName }}</h1>
              <p class="text-iot-muted">{{ device.deviceCode }}</p>
            </div>
          </div>
          <span class="px-3 py-1 text-sm rounded-full" :class="getStatusClass(device.status)">
            {{ getStatusText(device.status) }}
          </span>
        </div>
      </div>

      <div class="glass-card overflow-hidden">
        <div class="flex border-b border-iot-border">
          <button 
            v-for="tab in tabs" 
            :key="tab.key"
            @click="activeTab = tab.key"
            class="px-6 py-4 text-sm font-medium transition-colors"
            :class="activeTab === tab.key ? 'text-iot-primary border-b-2 border-iot-primary' : 'text-iot-muted hover:text-white'"
          >
            {{ tab.label }}
          </button>
        </div>

        <div class="p-6">
          <div v-if="activeTab === 'info'">
            <div class="mb-6">
              <div class="flex items-center justify-between mb-4">
                <h3 class="text-lg font-medium text-white">测点实时数据</h3>
                <div class="flex items-center space-x-2">
                  <span v-if="pointsLoading" class="text-sm text-iot-muted">刷新中...</span>
                  <button 
                    @click="fetchRealtimeData" 
                    :disabled="pointsLoading"
                    class="px-3 py-1 text-sm bg-iot-primary/20 text-iot-primary rounded hover:bg-iot-primary/30 disabled:opacity-50"
                  >
                    刷新
                  </button>
                </div>
              </div>

              <div v-if="pointsLoading && pointRealtimeData.length === 0" class="flex justify-center py-8">
                <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-iot-primary"></div>
              </div>

              <div v-else-if="pointsError" class="text-center py-8">
                <p class="text-iot-danger mb-4">{{ pointsError }}</p>
                <button @click="fetchRealtimeData" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg">
                  重试
                </button>
              </div>

              <div v-else-if="pointRealtimeData.length > 0">
                <div class="grid grid-cols-4 gap-4">
                  <PointRealtimeCard
                    v-for="point in displayedPoints"
                    :key="point.pointIdentifier"
                    :point="point"
                    :value="shadowData[point.pointIdentifier]"
                  />
                </div>
                <div v-if="pointRealtimeData.length > maxDisplayPoints" class="mt-4 text-center">
                  <button 
                    @click="showAllPoints = !showAllPoints"
                    class="text-iot-primary text-sm hover:underline"
                  >
                    {{ showAllPoints ? '收起' : `查看更多 (${pointRealtimeData.length - maxDisplayPoints}个)` }}
                  </button>
                </div>
              </div>

              <div v-else class="text-center py-8 text-iot-muted">
                暂无测点配置
              </div>
            </div>

            <div class="grid grid-cols-2 gap-6">
              <div class="space-y-4">
                <div>
                  <label class="text-sm text-iot-muted">设备编码</label>
                  <p class="text-white">{{ device.deviceCode }}</p>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">设备类型</label>
                  <p class="text-white">{{ typeName }}</p>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">所属分组</label>
                  <p class="text-white">{{ groupName || '-' }}</p>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">序列号</label>
                  <p class="text-white">{{ device.serialNumber || '-' }}</p>
                </div>
              </div>
              <div class="space-y-4">
                <div>
                  <label class="text-sm text-iot-muted">API Key</label>
                  <div class="flex items-center">
                    <p class="text-white font-mono">{{ showApiKey ? device.apiKey : '••••••••••••••••' }}</p>
                    <button @click="showApiKey = !showApiKey" class="ml-2 text-iot-primary text-sm">
                      {{ showApiKey ? '隐藏' : '显示' }}
                    </button>
                    <button @click="copyApiKey" class="ml-2 text-iot-primary text-sm">复制</button>
                  </div>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">最后在线时间</label>
                  <p class="text-white">{{ formatTime(device.lastSeenTime) }}</p>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">创建时间</label>
                  <p class="text-white">{{ formatTime(device.createTime) }}</p>
                </div>
                <div>
                  <label class="text-sm text-iot-muted">更新时间</label>
                  <p class="text-white">{{ formatTime(device.updateTime) }}</p>
                </div>
              </div>
            </div>
            <div class="mt-6">
              <label class="text-sm text-iot-muted">描述</label>
              <p class="text-white">{{ device.description || '暂无描述' }}</p>
            </div>
          </div>

          <div v-else-if="activeTab === 'telemetry'">
            <div class="flex items-center justify-between mb-4">
              <h3 class="text-lg font-medium text-white">历史遥测数据</h3>
              <div class="flex items-center space-x-2">
                <button 
                  v-for="range in timeRanges" 
                  :key="range.value"
                  @click="onTimeRangeChange(range.value)"
                  class="px-3 py-1 text-sm rounded"
                  :class="timeRange === range.value ? 'bg-iot-primary text-white' : 'bg-iot-dark text-iot-muted'"
                >
                  {{ range.label }}
                </button>
                <button @click="fetchTelemetryData" class="px-3 py-1 text-sm bg-iot-primary/20 text-iot-primary rounded">
                  刷新
                </button>
              </div>
            </div>

            <div v-if="telemetryLoading" class="flex justify-center py-8">
              <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-iot-primary"></div>
            </div>

            <div v-else-if="numericPoints.length === 0 && stringPoints.length === 0" class="text-center py-8 text-iot-muted">
              暂无测点数据
            </div>

            <div v-else>
              <div v-if="numericPoints.length > 0" class="mb-6">
                <h4 class="text-sm font-medium text-iot-muted mb-3">数值测点图表</h4>
                <PointChartsGrid
                  :numeric-points="numericPoints"
                  :chart-data="chartDataMap"
                  :loading="telemetryLoading"
                  @aggregation-change="onAggregationChange"
                />
              </div>

              <div v-if="stringPoints.length > 0">
                <h4 class="text-sm font-medium text-iot-muted mb-3">字符串测点数据</h4>
                <div class="flex border-b border-iot-border mb-4">
                  <button
                    v-for="point in stringPoints"
                    :key="point.pointIdentifier"
                    @click="activeStringPoint = point.pointIdentifier"
                    class="px-4 py-2 text-sm transition-colors"
                    :class="activeStringPoint === point.pointIdentifier ? 'text-iot-primary border-b-2 border-iot-primary' : 'text-iot-muted hover:text-white'"
                  >
                    {{ point.pointName }}
                  </button>
                </div>
                <StringDataTable
                  :point-name="activeStringPointData?.pointName || ''"
                  :data="stringDataList"
                  :loading="telemetryLoading"
                />
              </div>
            </div>
          </div>

          <div v-else-if="activeTab === 'alerts'">
            <div v-if="alertsLoading" class="flex justify-center py-8">
              <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-iot-primary"></div>
            </div>

            <div v-else-if="alerts.length > 0">
              <table class="w-full">
                <thead>
                  <tr class="text-left text-iot-muted text-sm">
                    <th class="pb-3">告警时间</th>
                    <th class="pb-3">告警级别</th>
                    <th class="pb-3">告警内容</th>
                    <th class="pb-3">状态</th>
                  </tr>
                </thead>
                <tbody class="divide-y divide-iot-border">
                  <tr v-for="alert in alerts" :key="alert.id">
                    <td class="py-3 text-white">{{ formatTime(alert.createTime) }}</td>
                    <td class="py-3">
                      <span class="px-2 py-1 text-xs rounded" :class="getAlertLevelClass(alert.level)">
                        {{ alert.level }}
                      </span>
                    </td>
                    <td class="py-3 text-iot-muted">{{ alert.content }}</td>
                    <td class="py-3">
                      <span class="px-2 py-1 text-xs rounded" :class="alert.status === 'Resolved' ? 'bg-iot-success/20 text-iot-success' : 'bg-iot-warning/20 text-iot-warning'">
                        {{ alert.status === 'Resolved' ? '已处理' : '未处理' }}
                      </span>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div v-else class="text-center py-8 text-iot-muted">
              暂无告警记录
            </div>
          </div>

          <div v-else-if="activeTab === 'logs'">
            <div class="text-center py-8 text-iot-muted">
              操作日志功能开发中...
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { 
  getDeviceById, 
  getAllDeviceTypes, 
  getDeviceGroupTree,
  getDevicePoints,
  getPointChartConfig,
  updatePointChartConfig,
  type Device, 
  type DeviceType, 
  type DeviceGroup,
  type DevicePoint,
  type PointChartConfig
} from '@/api/device'
import { 
  getDashboardChartDataBatch,
  getDeviceShadow, 
  type TelemetryBatchDataPoint,
  type DeviceShadowData 
} from '@/api/telemetry'
import { getAlertList, type Alert } from '@/api/alert'
import PointRealtimeCard from './components/PointRealtimeCard.vue'
import PointChartsGrid from './components/PointChartsGrid.vue'
import StringDataTable from './components/StringDataTable.vue'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const error = ref('')
const device = ref<Device | null>(null)
const types = ref<DeviceType[]>([])
const groups = ref<DeviceGroup[]>([])

const activeTab = ref('info')
const tabs = [
  { key: 'info', label: '基本信息' },
  { key: 'telemetry', label: '遥测数据' },
  { key: 'alerts', label: '告警历史' },
  { key: 'logs', label: '操作日志' }
]

const showApiKey = ref(false)

const timeRange = ref<'1h' | '6h' | '24h' | '7d'>('1h')
const timeRanges = [
  { value: '1h', label: '1小时' },
  { value: '6h', label: '6小时' },
  { value: '24h', label: '24小时' },
  { value: '7d', label: '7天' }
]
const telemetryLoading = ref(false)
const chartConfigs = ref<PointChartConfig[]>([])
const chartDataMap = ref<Map<string, TelemetryBatchDataPoint[]>>(new Map())

const alertsLoading = ref(false)
const alerts = ref<Alert[]>([])

const pointsLoading = ref(false)
const pointsError = ref('')
const devicePoints = ref<DevicePoint[]>([])
const shadowData = ref<DeviceShadowData>({})
const showAllPoints = ref(false)
const maxDisplayPoints = 20
let refreshInterval: ReturnType<typeof setInterval> | null = null

const activeStringPoint = ref('')

const pointRealtimeData = computed(() => devicePoints.value)

const displayedPoints = computed(() => {
  if (showAllPoints.value) {
    return pointRealtimeData.value
  }
  return pointRealtimeData.value.slice(0, maxDisplayPoints)
})

const numericPoints = computed(() => {
  return chartConfigs.value
    .filter(c => c.dataType === 'integer' || c.dataType === 'float')
    .map(c => ({
      pointId: c.pointIdentifier,
      pointName: c.pointName,
      unit: c.unit,
      aggregation: c.aggregationType || 'mean',
      pointConfigId: c.id
    }))
})

const stringPoints = computed(() => {
  return chartConfigs.value.filter(c => c.dataType === 'string')
})

const activeStringPointData = computed(() => {
  return stringPoints.value.find(p => p.pointIdentifier === activeStringPoint.value)
})

const stringDataList = computed(() => {
  if (!activeStringPoint.value) return []
  return chartDataMap.value.get(activeStringPoint.value) || []
})

const typeName = computed(() => {
  if (!device.value?.deviceTypeId) return '-'
  const type = types.value.find(t => t.id === device.value?.deviceTypeId)
  return type?.typeName || '-'
})

const groupName = computed(() => {
  if (!device.value?.groupId) return null
  const findGroup = (items: DeviceGroup[]): DeviceGroup | null => {
    for (const item of items) {
      if (item.id === device.value?.groupId) return item
      if (item.children) {
        const found = findGroup(item.children)
        if (found) return found
      }
    }
    return null
  }
  const group = findGroup(groups.value)
  return group?.groupName || null
})

const fetchDevice = async () => {
  const id = route.params.id as string
  if (!id) return

  loading.value = true
  error.value = ''
  try {
    const res = await getDeviceById(Number(id))
    device.value = res.data
  } catch (e: any) {
    error.value = e.response?.data?.message || '加载失败'
    if (e.response?.status === 401) {
      router.push('/login')
    }
  } finally {
    loading.value = false
  }
}

const fetchTypes = async () => {
  try {
    const res = await getAllDeviceTypes()
    types.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch types:', e)
  }
}

const fetchGroups = async () => {
  try {
    const res = await getDeviceGroupTree()
    groups.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch groups:', e)
  }
}

const fetchRealtimeData = async () => {
  if (!device.value) return
  
  pointsLoading.value = true
  pointsError.value = ''
  
  try {
    const [pointsRes, shadowRes] = await Promise.all([
      getDevicePoints(device.value.id),
      getDeviceShadow(device.value.id)
    ])
    devicePoints.value = pointsRes.data || []
    shadowData.value = shadowRes.data || {}
  } catch (e: any) {
    console.error('Failed to fetch realtime data:', e)
    pointsError.value = '加载测点数据失败'
  } finally {
    pointsLoading.value = false
  }
}

const fetchChartConfigs = async () => {
  if (!device.value) return
  
  try {
    const res = await getPointChartConfig(device.value.id)
    chartConfigs.value = res.data || []
    
    if (stringPoints.value.length > 0 && !activeStringPoint.value) {
      activeStringPoint.value = stringPoints.value[0].pointIdentifier
    }
  } catch (e) {
    console.error('Failed to fetch chart configs:', e)
    chartConfigs.value = []
  }
}

const fetchTelemetryData = async () => {
  if (!device.value || chartConfigs.value.length === 0) return
  
  telemetryLoading.value = true
  chartDataMap.value.clear()
  
  try {
    const numericPointConfigs = numericPoints.value.map(p => ({
      pointId: p.pointId,
      aggregation: p.aggregation
    }))
    
    if (numericPointConfigs.length > 0) {
      const res = await getDashboardChartDataBatch(
        String(device.value.id),
        numericPointConfigs,
        timeRange.value
      )
      
      const dataMap = new Map<string, TelemetryBatchDataPoint[]>()
      ;(res.data || []).forEach(series => {
        dataMap.set(series.pointId, series.data || [])
      })
      chartDataMap.value = dataMap
    }
  } catch (e) {
    console.error('Failed to fetch telemetry:', e)
  } finally {
    telemetryLoading.value = false
  }
}

const onTimeRangeChange = (range: '1h' | '6h' | '24h' | '7d') => {
  timeRange.value = range
  fetchTelemetryData()
}

const onAggregationChange = async (pointId: string, aggregation: string) => {
  const config = chartConfigs.value.find(c => c.pointIdentifier === pointId)
  if (!config) return
  
  try {
    await updatePointChartConfig(config.id, aggregation)
    config.aggregationType = aggregation
    fetchTelemetryData()
  } catch (e) {
    console.error('Failed to update aggregation:', e)
  }
}

const startAutoRefresh = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
  }
  refreshInterval = setInterval(() => {
    if (device.value && activeTab.value === 'info') {
      fetchRealtimeData()
    }
  }, 30000)
}

const stopAutoRefresh = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
    refreshInterval = null
  }
}

const fetchAlerts = async () => {
  if (!device.value) return
  
  alertsLoading.value = true
  try {
    const res = await getAlertList({
      deviceId: device.value.id,
      pageNum: 1,
      pageSize: 20
    })
    alerts.value = res.data?.records || []
  } catch (e) {
    console.error('Failed to fetch alerts:', e)
    alerts.value = []
  } finally {
    alertsLoading.value = false
  }
}

const goBack = () => {
  router.push('/devices')
}

const copyApiKey = () => {
  if (device.value?.apiKey) {
    navigator.clipboard.writeText(device.value.apiKey)
    alert('API Key已复制到剪贴板')
  }
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    'Online': 'bg-iot-success/20 text-iot-success',
    'Offline': 'bg-iot-danger/20 text-iot-danger',
    'Disabled': 'bg-iot-muted/20 text-iot-muted'
  }
  return classes[status] || ''
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    'Online': '在线',
    'Offline': '离线',
    'Disabled': '禁用'
  }
  return texts[status] || status
}

const getAlertLevelClass = (level: string) => {
  const classes: Record<string, string> = {
    'Critical': 'bg-iot-danger/20 text-iot-danger',
    'Warning': 'bg-iot-warning/20 text-iot-warning',
    'Info': 'bg-iot-primary/20 text-iot-primary'
  }
  return classes[level] || ''
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

watch(activeTab, async (newTab) => {
  if (newTab === 'telemetry') {
    if (devicePoints.value.length === 0 && device.value) {
      await fetchRealtimeData()
    }
    if (chartConfigs.value.length === 0) {
      await fetchChartConfigs()
    }
    if (chartDataMap.value.size === 0) {
      fetchTelemetryData()
    }
  } else if (newTab === 'alerts' && alerts.value.length === 0) {
    fetchAlerts()
  }
})

watch(device, (newDevice) => {
  if (newDevice) {
    fetchRealtimeData()
    startAutoRefresh()
  }
})

onMounted(() => {
  fetchDevice()
  fetchTypes()
  fetchGroups()
})

onUnmounted(() => {
  stopAutoRefresh()
})
</script>
