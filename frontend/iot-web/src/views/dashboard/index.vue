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
          <div class="flex space-x-2">
            <button
              v-for="period in ['1h', '6h', '24h', '7d']"
              :key="period"
              @click="activePeriod = period"
              class="px-3 py-1 text-xs rounded-lg transition-colors"
              :class="activePeriod === period ? 'bg-iot-primary text-white' : 'text-iot-muted hover:text-white'"
            >
              {{ period }}
            </button>
          </div>
        </div>
        <div ref="chartRef" class="h-80"></div>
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
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getDeviceStatistics, type DeviceStatistics } from '@/api/device'
import { getRecentAlerts, type Alert } from '@/api/alert'
import { getAllDevices, type Device } from '@/api/device'

const chartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
const activePeriod = ref('1h')
const loading = ref(false)

let chart: echarts.ECharts | null = null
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

const fetchDashboardData = async () => {
  loading.value = true
  try {
    const [statsRes, alertsRes, devicesRes] = await Promise.all([
      getDeviceStatistics(),
      getRecentAlerts(4),
      getAllDevices()
    ])
    
    if (statsRes.data) {
      deviceStats.value = statsRes.data
    }
    
    if (alertsRes.data) {
      recentAlerts.value = alertsRes.data
    }
    
    if (devicesRes.data) {
      onlineDevices.value = devicesRes.data.filter(d => d.status === 'Online').slice(0, 4)
    }
  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
    ElMessage.error('加载仪表盘数据失败')
  } finally {
    loading.value = false
  }
}

const initChart = () => {
  if (!chartRef.value) return
  chart = echarts.init(chartRef.value)
  
  const xAxisData = []
  const now = new Date()
  for (let i = 0; i < 24; i++) {
    xAxisData.push(now.getHours() - i + ':00')
  }
  xAxisData.reverse()

  const option: echarts.EChartsOption = {
    backgroundColor: 'transparent',
    grid: { left: 50, right: 20, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: xAxisData,
      axisLine: { lineStyle: { color: '#1e293b' } },
      axisLabel: { color: '#94a3b8', fontSize: 11 },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#94a3b8', fontSize: 11 },
      splitLine: { lineStyle: { color: '#1e293b', type: 'dashed' } }
    },
    series: [
      {
        name: '温度',
        type: 'line',
        smooth: true,
        data: [],
        lineStyle: { color: '#06b6d4', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(6, 182, 212, 0.3)' },
            { offset: 1, color: 'rgba(6, 182, 212, 0)' }
          ])
        },
        itemStyle: { color: '#06b6d4' }
      },
      {
        name: '湿度',
        type: 'line',
        smooth: true,
        data: [],
        lineStyle: { color: '#8b5cf6', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(139, 92, 246, 0.3)' },
            { offset: 1, color: 'rgba(139, 92, 246, 0)' }
          ])
        },
        itemStyle: { color: '#8b5cf6' }
      }
    ],
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#1e293b',
      borderColor: '#334155',
      textStyle: { color: '#f1f5f9' }
    }
  }
  
  chart.setOption(option)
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

const startAutoRefresh = () => {
  refreshTimer = window.setInterval(() => {
    fetchDashboardData()
  }, 30000)
}

const stopAutoRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

onMounted(async () => {
  await fetchDashboardData()
  initChart()
  initPieChart()
  startAutoRefresh()
  window.addEventListener('resize', () => {
    chart?.resize()
    pieChart?.resize()
  })
})

onUnmounted(() => {
  stopAutoRefresh()
  chart?.dispose()
  pieChart?.dispose()
})
</script>
