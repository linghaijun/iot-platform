<template>
  <div class="space-y-6" v-loading="loading" element-loading-text="加载中..." element-loading-background="rgba(15, 23, 42, 0.8)">
    <div class="glass-card p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-medium text-white">设备地图分布</h3>
        <div class="flex items-center space-x-2">
          <span class="w-3 h-3 rounded-full bg-iot-success"></span>
          <span class="text-sm text-iot-muted">在线</span>
          <span class="w-3 h-3 rounded-full bg-iot-danger ml-4"></span>
          <span class="text-sm text-iot-muted">离线</span>
        </div>
      </div>
      
      <div ref="mapContainer" class="h-96 bg-iot-dark rounded-lg relative">
        <div v-if="!mapLoaded" class="absolute inset-0 flex items-center justify-center">
          <div class="text-iot-muted">地图加载中...</div>
        </div>
        
        <div v-else class="absolute inset-0">
          <div v-for="device in mapDevices" :key="device.id" 
               class="absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer group"
               :style="{ left: device.x + '%', top: device.y + '%' }">
            <div class="relative">
              <div class="w-8 h-8 rounded-full flex items-center justify-center shadow-lg transition-transform group-hover:scale-110"
                   :class="device.status === 'Online' ? 'bg-iot-success' : 'bg-iot-danger'">
                <svg class="w-4 h-4 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
                </svg>
              </div>
              <div class="absolute -bottom-8 left-1/2 transform -translate-x-1/2 whitespace-nowrap bg-iot-card px-2 py-1 rounded text-xs text-white opacity-0 group-hover:opacity-100 transition-opacity">
                {{ device.name }}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <div class="glass-card p-6">
        <h3 class="text-lg font-medium text-white mb-4">设备分布统计</h3>
        <div class="space-y-4">
          <div v-for="region in regionStats" :key="region.name" class="flex items-center justify-between">
            <span class="text-iot-muted">{{ region.name }}</span>
            <div class="flex items-center">
              <div class="w-32 h-2 bg-iot-dark rounded-full mr-3 overflow-hidden">
                <div class="h-full iot-gradient rounded-full" :style="{ width: region.percent + '%' }"></div>
              </div>
              <span class="text-white font-medium">{{ region.count }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="glass-card p-6">
        <h3 class="text-lg font-medium text-white mb-4">快速筛选</h3>
        <div class="space-y-3">
          <button class="w-full flex items-center justify-between p-3 bg-iot-dark/50 rounded-lg hover:bg-iot-border transition-colors">
            <div class="flex items-center">
              <span class="w-3 h-3 rounded-full bg-iot-success mr-3"></span>
              <span class="text-white">在线设备</span>
            </div>
            <span class="text-iot-muted">{{ onlineCount }}</span>
          </button>
          <button class="w-full flex items-center justify-between p-3 bg-iot-dark/50 rounded-lg hover:bg-iot-border transition-colors">
            <div class="flex items-center">
              <span class="w-3 h-3 rounded-full bg-iot-danger mr-3"></span>
              <span class="text-white">离线设备</span>
            </div>
            <span class="text-iot-muted">{{ offlineCount }}</span>
          </button>
          <button class="w-full flex items-center justify-between p-3 bg-iot-dark/50 rounded-lg hover:bg-iot-border transition-colors">
            <div class="flex items-center">
              <span class="w-3 h-3 rounded-full bg-iot-warning mr-3"></span>
              <span class="text-white">告警设备</span>
            </div>
            <span class="text-iot-muted">{{ alertCount }}</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAllDevices, type Device } from '@/api/device'

const mapContainer = ref<HTMLElement>()
const mapLoaded = ref(false)
const loading = ref(false)

const devices = ref<Device[]>([])

const mapDevices = computed(() => {
  return devices.value.map((device, index) => ({
    id: device.id,
    name: device.deviceName,
    x: 15 + (index % 5) * 17,
    y: 20 + Math.floor(index / 5) * 20,
    status: device.status
  }))
})

const regionStats = computed(() => {
  const groupMap = new Map<string, number>()
  devices.value.forEach(device => {
    const region = device.groupId ? `区域${device.groupId}` : '未分组'
    groupMap.set(region, (groupMap.get(region) || 0) + 1)
  })
  
  const total = devices.value.length
  return Array.from(groupMap.entries())
    .map(([name, count]) => ({
      name,
      count,
      percent: total > 0 ? Math.round((count / total) * 100) : 0
    }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 4)
})

const onlineCount = computed(() => devices.value.filter(d => d.status === 'Online').length)
const offlineCount = computed(() => devices.value.filter(d => d.status === 'Offline').length)
const alertCount = computed(() => devices.value.filter(d => d.status === 'Alert').length)

const fetchDevices = async () => {
  loading.value = true
  try {
    const res = await getAllDevices()
    if (res.data) {
      devices.value = res.data
    }
  } catch (error) {
    console.error('Failed to fetch devices:', error)
    ElMessage.error('加载设备数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await fetchDevices()
  setTimeout(() => {
    mapLoaded.value = true
  }, 500)
})
</script>
