<template>
  <div class="space-y-6" v-loading="loading" element-loading-text="加载中..." element-loading-background="rgba(15, 23, 42, 0.8)">
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div v-for="stat in stats" :key="stat.title" class="glass-card p-6 relative overflow-hidden">
        <div class="absolute top-0 right-0 w-24 h-24 rounded-full opacity-10" :class="stat.bgColor"></div>
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-iot-muted">{{ stat.title }}</p>
            <p class="text-2xl font-display font-bold text-white mt-1">{{ stat.value }}</p>
            <p class="text-xs mt-2" :class="stat.changeColor">
              <span>{{ stat.change }}</span>
              <span class="ml-1">较昨日</span>
            </p>
          </div>
          <div class="w-12 h-12 rounded-xl flex items-center justify-center" :class="stat.bgColor">
            <component :is="stat.icon" class="w-6 h-6 text-white" />
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <div class="lg:col-span-2 glass-card p-6">
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-lg font-medium text-white">实时数据监控</h3>
          <div class="flex items-center gap-2 text-xs text-iot-muted">
            <span class="flex items-center gap-1">
              <span class="w-2 h-2 rounded-full bg-iot-success"></span>
              在线 {{ houseDevices.filter(d => d.status === 'Online').length }}
            </span>
            <span class="flex items-center gap-1">
              <span class="w-2 h-2 rounded-full bg-iot-muted"></span>
              离线 {{ houseDevices.filter(d => d.status === 'Offline').length }}
            </span>
            <span class="flex items-center gap-1">
              <span class="w-2 h-2 rounded-full bg-iot-danger"></span>
              告警 {{ houseDevices.filter(d => d.status === 'Alert').length }}
            </span>
          </div>
        </div>
        
        <div class="h-80 relative">
          <House3DMini
            v-if="houseDataLoaded"
            :devices="houseDevices"
            :shadow-data-map="shadowDataMap"
            :loading="houseLoading"
            @navigate="handleSensorNavigate"
          />
          <div v-if="houseLoading" class="absolute inset-0 flex items-center justify-center bg-iot-dark/50">
            <div class="flex items-center gap-2 text-iot-muted">
              <svg class="w-5 h-5 animate-spin" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
              </svg>
              <span>加载传感器数据...</span>
            </div>
          </div>
        </div>
      </div>

      <div class="glass-card p-6">
        <h3 class="text-lg font-medium text-white mb-6">设备状态分布</h3>
        <div ref="pieChartRef" class="h-64"></div>
        <div class="mt-4 space-y-3">
          <div v-for="item in deviceStatus" :key="item.name" class="flex items-center justify-between">
            <div class="flex items-center">
              <span class="w-3 h-3 rounded-full mr-2" :style="{ backgroundColor: item.color }"></span>
              <span class="text-sm text-iot-muted">{{ item.name }}</span>
            </div>
            <span class="text-sm font-medium text-white">{{ item.value }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <div class="glass-card p-6">
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-lg font-medium text-white">最新告警</h3>
          <router-link to="/alerts" class="text-sm text-iot-primary hover:underline">查看全部</router-link>
        </div>
        <div class="space-y-4">
          <div v-for="alert in recentAlerts" :key="alert.id" class="flex items-start p-3 rounded-lg bg-iot-dark/50">
            <span class="w-2 h-2 rounded-full mt-2 mr-3" :class="getSeverityClass(alert.severity)"></span>
            <div class="flex-1">
              <p class="text-sm text-white">{{ alert.description }}</p>
              <p class="text-xs text-iot-muted mt-1">{{ alert.deviceName || `设备${alert.deviceId}` }} · {{ formatAlertTime(alert.triggerTime) }}</p>
            </div>
          </div>
          <div v-if="recentAlerts.length === 0" class="text-center text-iot-muted py-8">
            暂无告警
          </div>
        </div>
      </div>

      <div class="glass-card p-6">
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-lg font-medium text-white">在线设备</h3>
          <router-link to="/devices" class="text-sm text-iot-primary hover:underline">查看全部</router-link>
        </div>
        <div class="space-y-4">
          <div v-for="device in onlineDevices" :key="device.id" class="flex items-center justify-between p-3 rounded-lg bg-iot-dark/50">
            <div class="flex items-center">
              <div class="w-10 h-10 rounded-lg bg-iot-primary/20 flex items-center justify-center mr-3">
                <svg class="w-5 h-5 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
                </svg>
              </div>
              <div>
                <p class="text-sm font-medium text-white">{{ device.deviceName }}</p>
                <p class="text-xs text-iot-muted">{{ device.deviceCode }}</p>
              </div>
            </div>
            <div class="text-right">
              <p class="text-xs text-iot-success">在线</p>
              <p class="text-xs text-iot-muted">{{ device.lastSeenTime ? formatAlertTime(device.lastSeenTime) : '' }}</p>
            </div>
          </div>
          <div v-if="onlineDevices.length === 0" class="text-center text-iot-muted py-8">
            暂无在线设备
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, h, computed } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getDeviceStatistics, type DeviceStatistics, getHouseViewDevices, type HouseViewDevice } from '@/api/device'
import { getRecentAlerts, type Alert } from '@/api/alert'
import { getAllDevices, type Device } from '@/api/device'
import { getDeviceShadowBatch } from '@/api/telemetry'
import House3DMini from './components/House3DMini.vue'

const router = useRouter()

const pieChartRef = ref<HTMLElement>()
const loading = ref(false)

let pieChart: echarts.ECharts | null = null
let refreshTimer: number | null = null

const deviceStats = ref<DeviceStatistics>({
  total: 0,
  online: 0,
  offline: 0,
  alert: 0
})

const recentAlerts = ref<Alert[]>([])
const onlineDevices = ref<Device[]>([])

const houseDevices = ref<HouseViewDevice[]>([])
const shadowDataMap = ref<Record<string, Record<string, any>>>({})
const houseLoading = ref(false)
const houseDataLoaded = ref(false)

const stats = computed(() => [
  { 
    title: '设备总数', 
    value: deviceStats.value.total.toLocaleString(), 
    change: deviceStats.value.totalChange || '+0%', 
    changeColor: 'text-iot-success', 
    bgColor: 'bg-iot-primary', 
    icon: h('svg', { fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z' })]) 
  },
  { 
    title: '在线设备', 
    value: deviceStats.value.online.toLocaleString(), 
    change: deviceStats.value.onlineChange || '+0%', 
    changeColor: 'text-iot-success', 
    bgColor: 'bg-iot-success', 
    icon: h('svg', { fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M5 13l4 4L19 7' })]) 
  },
  { 
    title: '告警数量', 
    value: deviceStats.value.alert.toLocaleString(), 
    change: deviceStats.value.alertChange || '-0%', 
    changeColor: 'text-iot-danger', 
    bgColor: 'bg-iot-warning', 
    icon: h('svg', { fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z' })]) 
  },
  { 
    title: '离线设备', 
    value: deviceStats.value.offline.toLocaleString(), 
    change: deviceStats.value.offlineChange || '-0%', 
    changeColor: 'text-iot-danger', 
    bgColor: 'bg-iot-secondary', 
    icon: h('svg', { fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M13 7h8m0 0v8m0-8l-8 8-4-4-6 6' })]) 
  }
])

const deviceStatus = computed(() => [
  { name: '在线', value: deviceStats.value.online.toLocaleString(), color: '#10b981' },
  { name: '离线', value: deviceStats.value.offline.toLocaleString(), color: '#ef4444' },
  { name: '告警', value: deviceStats.value.alert.toLocaleString(), color: '#f59e0b' }
])

const formatAlertTime = (time: string) => {
  const now = new Date()
  const triggerTime = new Date(time)
  const diff = Math.floor((now.getTime() - triggerTime.getTime()) / 1000)
  
  if (diff < 60) return `${diff}秒前`
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  return `${Math.floor(diff / 86400)}天前`
}

const getSeverityClass = (severity: string) => {
  const severityMap: Record<string, string> = {
    'Critical': 'bg-iot-danger',
    'Warning': 'bg-iot-warning',
    'Info': 'bg-iot-primary'
  }
  return severityMap[severity] || 'bg-iot-primary'
}

// 获取仪表盘数据，silent 为 true 时静默刷新（不显示 loading 遮罩）
const fetchDashboardData = async (silent: boolean = false) => {
  // 仅在非静默模式下显示 loading 遮罩
  if (!silent) {
    loading.value = true
  }
  try {
    const [statsRes, alertsRes, devicesRes] = await Promise.all([
      getDeviceStatistics(),
      getRecentAlerts(4),
      getAllDevices()
    ])
    
    if (statsRes.data) {
      deviceStats.value = statsRes.data
      // 静默刷新时同步更新饼图
      if (silent) {
        updatePieChart()
      }
    }
    
    if (alertsRes.data) {
      recentAlerts.value = alertsRes.data
    }
    
    if (devicesRes.data) {
      onlineDevices.value = devicesRes.data.filter(d => d.status === 'Online').slice(0, 4)
    }
  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
    // 静默模式下不弹出错误提示，避免干扰用户
    if (!silent) {
      ElMessage.error('加载仪表盘数据失败')
    }
  } finally {
    if (!silent) {
      loading.value = false
    }
  }
}

const fetchHouseData = async () => {
  houseLoading.value = true
  try {
    const res = await getHouseViewDevices()
    houseDevices.value = res.data || []
    
    if (houseDevices.value.length > 0) {
      await fetchShadowData()
    }
    
    houseDataLoaded.value = true
  } catch (error) {
    console.error('Failed to fetch house data:', error)
  } finally {
    houseLoading.value = false
  }
}

const fetchShadowData = async () => {
  if (houseDevices.value.length === 0) return
  
  try {
    const deviceIds = houseDevices.value.map(d => d.id)
    const shadowRes = await getDeviceShadowBatch(deviceIds)
    shadowDataMap.value = shadowRes.data || {}
  } catch {
    // ignore shadow errors silently
  }
}

const handleSensorNavigate = (deviceId: number) => {
  router.push({
    path: '/dashboard/house3d',
    query: { device: String(deviceId) }
  })
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  
  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    series: [
      {
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        data: [
          { value: deviceStats.value.online, name: '在线', itemStyle: { color: '#10b981' } },
          { value: deviceStats.value.offline, name: '离线', itemStyle: { color: '#ef4444' } },
          { value: deviceStats.value.alert, name: '告警', itemStyle: { color: '#f59e0b' } }
        ]
      }
    ],
    tooltip: {
      trigger: 'item',
      backgroundColor: '#1e293b',
      borderColor: '#334155',
      textStyle: { color: '#f1f5f9' }
    }
  }
  
  pieChart.setOption(option)
}

const updatePieChart = () => {
  if (!pieChart) return
  
  pieChart.setOption({
    series: [{
      data: [
        { value: deviceStats.value.online, name: '在线', itemStyle: { color: '#10b981' } },
        { value: deviceStats.value.offline, name: '离线', itemStyle: { color: '#ef4444' } },
        { value: deviceStats.value.alert, name: '告警', itemStyle: { color: '#f59e0b' } }
      ]
    }]
  })
}

// 启动自动刷新定时器（30秒间隔，静默刷新不显示 loading）
const startAutoRefresh = () => {
  refreshTimer = window.setInterval(() => {
    // 使用静默模式刷新，不显示 loading 遮罩
    fetchDashboardData(true)
    if (houseDataLoaded.value) {
      fetchShadowData()
    }
  }, 30000)
}

const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

onMounted(async () => {
  await Promise.all([
    fetchDashboardData(),
    fetchHouseData()
  ])
  initPieChart()
  startAutoRefresh()
  window.addEventListener('resize', () => {
    pieChart?.resize()
  })
})

onUnmounted(() => {
  stopAutoRefresh()
  pieChart?.dispose()
})
</script>
