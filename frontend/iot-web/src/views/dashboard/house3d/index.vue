<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { TresCanvas } from '@tresjs/core'
import { OrbitControls, Html } from '@tresjs/cientos'
import { getHouseViewDevices, type HouseViewDevice } from '@/api/device'
import { getDeviceShadowBatch } from '@/api/telemetry'
import HouseModel from './components/HouseModel.vue'
import SensorMarker from './components/SensorMarker.vue'
import SensorPopup from './components/SensorPopup.vue'
import SensorHoverCard from './components/SensorHoverCard.vue'
import SensorConfigPanel from './components/SensorConfigPanel.vue'

const devices = ref<HouseViewDevice[]>([])
const shadowDataMap = ref<Record<string, Record<string, any>>>({})
const selectedDeviceId = ref<number | null>(null)
const showPopup = ref(false)
const popupPosition = ref({ x: 0, y: 0 })
const isFullscreen = ref(false)
const showConfig = ref(false)
const configDeviceId = ref<number | null>(null)
const loading = ref(false)
const isManualRefresh = ref(false)
const refreshInterval = ref<number | null>(null)

const selectedDevice = computed(() => {
  if (!selectedDeviceId.value) return null
  const device = devices.value.find(d => d.id === selectedDeviceId.value)
  return device ? mergeShadowData(device) : null
})

const configDevice = computed(() => {
  if (!configDeviceId.value) return null
  const device = devices.value.find(d => d.id === configDeviceId.value)
  return device ? mergeShadowData(device) : null
})

const hoveredDeviceId = ref<number | null>(null)
const hoverPosition = ref({ x: 0, y: 0 })
const showHoverCard = ref(false)
const globalMousePos = ref({ x: 0, y: 0 })
let hoverTimeout: number | null = null

const hoveredDevice = computed(() => {
  if (!hoveredDeviceId.value) return null
  const device = devices.value.find(d => d.id === hoveredDeviceId.value)
  return device ? mergeShadowData(device) : null
})

const mergeShadowData = (device: HouseViewDevice): HouseViewDevice => {
  const deviceShadow = shadowDataMap.value[device.id] || shadowDataMap.value[String(device.id)]
  if (!deviceShadow || !device.points) return device
  
  return {
    ...device,
    points: device.points.map(point => ({
      ...point,
      latestValue: deviceShadow[point.pointIdentifier] ?? deviceShadow[point.id] ?? deviceShadow[String(point.id)] ?? point.latestValue
    }))
  }
}

const devicesWithShadow = computed(() => {
  return devices.value.map(d => mergeShadowData(d))
})

const zones = [
  { name: '客厅', x: 10, z: 8, screenX: 75, screenY: 75, color: '#06b6d4' },
  { name: '卧室', x: -10, z: 8, screenX: 25, screenY: 75, color: '#8b5cf6' },
  { name: '厨房', x: 10, z: -8, screenX: 75, screenY: 25, color: '#f59e0b' },
  { name: '卫生间', x: -10, z: -8, screenX: 25, screenY: 25, color: '#3b82f6' }
]

const stats = computed(() => [
  { 
    label: '在线', 
    value: devices.value.filter(d => d.status === 'Online').length, 
    color: 'text-iot-success',
    bg: 'bg-iot-success/20',
    dot: 'bg-iot-success'
  },
  { 
    label: '离线', 
    value: devices.value.filter(d => d.status === 'Offline').length, 
    color: 'text-iot-muted',
    bg: 'bg-iot-muted/20',
    dot: 'bg-iot-muted'
  },
  { 
    label: '告警', 
    value: devices.value.filter(d => d.status === 'Alert').length, 
    color: 'text-iot-danger',
    bg: 'bg-iot-danger/20',
    dot: 'bg-iot-danger'
  }
])

const fetchDevices = async (isManual = false) => {
  if (isManual) {
    isManualRefresh.value = true
    loading.value = true
  }
  
  try {
    const res = await getHouseViewDevices()
    devices.value = res.data || []
    
    if (devices.value.length > 0) {
      await fetchShadowData()
    }
  } catch (error) {
    console.error('Failed to fetch devices:', error)
  } finally {
    loading.value = false
    isManualRefresh.value = false
  }
}

const fetchShadowData = async () => {
  if (devices.value.length === 0) return
  
  try {
    const deviceIds = devices.value.map(d => d.id)
    const shadowRes = await getDeviceShadowBatch(deviceIds)
    shadowDataMap.value = shadowRes.data || {}
  } catch {
    // ignore shadow errors silently
  }
}

const getDeviceShadowValue = (deviceId: number, pointIdentifier: string) => {
  const deviceShadow = shadowDataMap.value[deviceId] || shadowDataMap.value[String(deviceId)]
  if (!deviceShadow) return undefined
  return deviceShadow[pointIdentifier] || deviceShadow[pointIdentifier]
}

const handleManualRefresh = () => {
  fetchDevices(true)
}

const handleSensorClick = (device: HouseViewDevice, event: MouseEvent) => {
  showHoverCard.value = false
  hoveredDeviceId.value = null
  selectedDeviceId.value = device.id
  popupPosition.value = { x: event.clientX, y: event.clientY }
  showPopup.value = true
}

const handleSensorConfig = (device: HouseViewDevice) => {
  configDeviceId.value = device.id
  showConfig.value = true
  showPopup.value = false
}

const closePopup = () => {
  showPopup.value = false
  selectedDeviceId.value = null
}

const handleSensorHover = (device: HouseViewDevice, isHovered: boolean, event?: any) => {
  if (isHovered) {
    hoverPosition.value = { x: globalMousePos.value.x, y: globalMousePos.value.y }
    hoveredDeviceId.value = device.id
    
    if (hoverTimeout) {
      clearTimeout(hoverTimeout)
    }
    
    hoverTimeout = window.setTimeout(() => {
      showHoverCard.value = true
    }, 300)
  } else {
    if (hoverTimeout) {
      clearTimeout(hoverTimeout)
      hoverTimeout = null
    }
    showHoverCard.value = false
    hoveredDeviceId.value = null
  }
}

const handlePointerMove = (event: PointerEvent) => {
  globalMousePos.value = { x: event.clientX, y: event.clientY }
  if (showHoverCard.value && hoveredDevice.value) {
    hoverPosition.value = { x: event.clientX, y: event.clientY }
  }
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
    isFullscreen.value = true
  } else {
    document.exitFullscreen()
    isFullscreen.value = false
  }
}

const handleFullscreenChange = () => {
  isFullscreen.value = !!document.fullscreenElement
}

onMounted(() => {
  fetchDevices()
  // 定期刷新设备列表和影子数据，更新在线/离线数量
  refreshInterval.value = window.setInterval(fetchDevices, 10000)
  document.addEventListener('fullscreenchange', handleFullscreenChange)
  document.addEventListener('pointermove', handlePointerMove)
})

onUnmounted(() => {
  if (refreshInterval.value) {
    clearInterval(refreshInterval.value)
  }
  if (hoverTimeout) {
    clearTimeout(hoverTimeout)
  }
  document.removeEventListener('fullscreenchange', handleFullscreenChange)
  document.removeEventListener('pointermove', handlePointerMove)
})
</script>

<template>
  <div 
    class="h-full flex flex-col bg-iot-dark" 
    :class="{ 'fixed inset-0 z-[9999]': isFullscreen }"
  >
    <!-- Header -->
    <div class="flex items-center justify-between px-6 py-4 bg-iot-card border-b border-iot-border">
      <div class="flex items-center gap-6">
        <div class="flex items-center gap-3">
          <div class="w-10 h-10 rounded-xl bg-gradient-to-br from-iot-primary to-iot-secondary flex items-center justify-center">
            <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
            </svg>
          </div>
          <div>
            <h1 class="text-lg font-medium text-white">3D房屋监控</h1>
            <p class="text-xs text-iot-muted">实时传感器空间分布</p>
          </div>
        </div>
        
        <!-- Stats -->
        <div class="flex items-center gap-4">
          <div 
            v-for="stat in stats" 
            :key="stat.label"
            class="flex items-center gap-2 px-3 py-1.5 rounded-lg bg-iot-dark/50"
          >
            <span class="w-2 h-2 rounded-full" :class="stat.dot"></span>
            <span class="text-xs text-iot-muted">{{ stat.label }}</span>
            <span class="text-sm font-medium" :class="stat.color">{{ stat.value }}</span>
          </div>
        </div>
      </div>
      
      <!-- Actions -->
      <div class="flex items-center gap-3">
        <button 
          @click="handleManualRefresh" 
          :disabled="loading && isManualRefresh"
          class="p-2 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors"
          :class="{ 'animate-spin': loading && isManualRefresh }"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
          </svg>
        </button>
        <button 
          @click="showConfig = true"
          class="flex items-center gap-2 px-4 py-2 rounded-lg bg-iot-border text-iot-muted hover:text-white hover:bg-iot-border/80 transition-colors"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
          </svg>
          <span class="text-sm">配置</span>
        </button>
        <button 
          @click="toggleFullscreen"
          class="flex items-center gap-2 px-4 py-2 rounded-lg bg-iot-primary text-white hover:bg-iot-primary/80 transition-colors"
        >
          <svg v-if="!isFullscreen" class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
          </svg>
          <svg v-else class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
          <span class="text-sm">{{ isFullscreen ? '退出' : '全屏' }}</span>
        </button>
      </div>
    </div>

    <!-- 3D Scene -->
    <div class="flex-1 relative overflow-hidden">
      <TresCanvas
        clear-color="#0a0e17"
        :shadows="true"
        :shadow-map-type="'PCFSoftShadowMap'"
      >
        <TresPerspectiveCamera
          :position="[35, 25, 35]"
          :look-at="[0, 0, 0]"
          :fov="50"
          :near="0.1"
          :far="1000"
        />
        <OrbitControls
          :enable-damping="true"
          :damping-factor="0.05"
          :min-distance="15"
          :max-distance="120"
          :max-polar-angle="Math.PI / 2"
          :enable-reset="false"
        />
        <TresAmbientLight :intensity="0.3" />
        <TresDirectionalLight
          :position="[25, 50, 25]"
          :intensity="0.8"
          :cast-shadow="true"
          :shadow-camera-far="120"
          :shadow-camera-left="-50"
          :shadow-camera-right="50"
          :shadow-camera-top="50"
          :shadow-camera-bottom="-50"
        />
        <TresPointLight :position="[0, 5, 0]" :intensity="0.5" color="#06b6d4" />
        <HouseModel />
        <SensorMarker
          v-for="device in devices"
          :key="device.id"
          :device="device"
          v-memo="[device.id, device.positionX, device.positionY, device.positionZ, device.status]"
          @click="handleSensorClick(device, $event)"
          @config="handleSensorConfig(device)"
          @hover="(isHovered, event) => handleSensorHover(device, isHovered, event)"
        />
        
        <!-- Zone Labels - Following 3D position -->
        <TresGroup v-for="zone in zones" :key="'label-' + zone.name">
          <Html :position="[zone.x, 0.5, zone.z]" :center="true" :transform="false" :z-index-range="[1, 100]">
            <div 
              class="px-3 py-1.5 rounded-md text-sm font-bold text-white shadow-lg whitespace-nowrap"
              :style="{ 
                backgroundColor: zone.color + 'dd',
                borderLeft: `3px solid ${zone.color}`,
                textShadow: '0 1px 2px rgba(0,0,0,0.5)',
                pointerEvents: 'none'
              }"
            >
              {{ zone.name }}
            </div>
          </Html>
        </TresGroup>
      </TresCanvas>

      <!-- Help Tips -->
      <div class="absolute bottom-4 left-4 flex items-center gap-4 text-xs text-iot-muted">
        <span class="flex items-center gap-1">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 15l-2 5L9 9l11 4-5 2zm0 0l5 5M7.188 2.239l.777 2.897M5.136 7.965l-2.898-.777M13.95 4.05l-2.122 2.122m-5.657 5.656l-2.12 2.122"></path>
          </svg>
          点击传感器查看详情
        </span>
        <span class="flex items-center gap-1">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
          </svg>
          拖拽旋转视角
        </span>
        <span class="flex items-center gap-1">
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7"></path>
          </svg>
          滚轮缩放
        </span>
      </div>

      <!-- Device Count -->
      <div class="absolute top-4 right-4 glass-card px-4 py-2">
        <span class="text-xs text-iot-muted">传感器总数</span>
        <span class="ml-2 text-lg font-medium text-white">{{ devices.length }}</span>
      </div>
    </div>

    <!-- Sensor Hover Card -->
    <SensorHoverCard
      v-if="showHoverCard && hoveredDevice"
      :device="hoveredDevice"
      :position="hoverPosition"
    />

    <!-- Sensor Popup -->
    <SensorPopup
      v-if="showPopup && selectedDevice"
      :device="selectedDevice"
      :position="popupPosition"
      @close="closePopup"
      @config="handleSensorConfig(selectedDevice)"
    />

    <!-- Config Panel -->
    <SensorConfigPanel
      v-if="showConfig"
      :device="configDevice"
      @close="showConfig = false; configDeviceId = null"
      @updated="fetchDevices"
    />
  </div>
</template>

<style scoped>
.glass-card {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(30, 41, 59, 0.5);
  border-radius: 12px;
}
</style>
