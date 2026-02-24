<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { TresCanvas } from '@tresjs/core'
import { OrbitControls, Html } from '@tresjs/cientos'
import type { HouseViewDevice } from '@/api/device'
import HouseModel from '../house3d/components/HouseModel.vue'
import SensorMarker from '../house3d/components/SensorMarker.vue'
import SensorHoverCard from '../house3d/components/SensorHoverCard.vue'

const props = defineProps<{
  devices: HouseViewDevice[]
  shadowDataMap: Record<string, Record<string, any>>
  loading?: boolean
}>()

const emit = defineEmits<{
  (e: 'navigate', deviceId: number): void
}>()

const router = useRouter()

const hoveredDeviceId = ref<number | null>(null)
const hoverPosition = ref({ x: 0, y: 0 })
const showHoverCard = ref(false)
const globalMousePos = ref({ x: 0, y: 0 })
let hoverTimeout: number | null = null

const MAX_SENSORS = 20

const displayDevices = computed(() => {
  return props.devices.slice(0, MAX_SENSORS)
})

const sensorOverflow = computed(() => {
  return Math.max(0, props.devices.length - MAX_SENSORS)
})

const mergeShadowData = (device: HouseViewDevice): HouseViewDevice => {
  const deviceShadow = props.shadowDataMap[device.id] || props.shadowDataMap[String(device.id)]
  if (!deviceShadow || !device.points) return device
  
  return {
    ...device,
    points: device.points.map(point => ({
      ...point,
      latestValue: deviceShadow[point.pointIdentifier] ?? deviceShadow[point.id] ?? deviceShadow[String(point.id)] ?? point.latestValue
    }))
  }
}

const hoveredDevice = computed(() => {
  if (!hoveredDeviceId.value) return null
  const device = props.devices.find(d => d.id === hoveredDeviceId.value)
  return device ? mergeShadowData(device) : null
})

const zones = [
  { name: '客厅', x: 10, z: 8, color: '#06b6d4' },
  { name: '卧室', x: -10, z: 8, color: '#8b5cf6' },
  { name: '厨房', x: 10, z: -8, color: '#f59e0b' },
  { name: '卫生间', x: -10, z: -8, color: '#3b82f6' }
]

const handleSensorClick = (device: HouseViewDevice, event: MouseEvent) => {
  showHoverCard.value = false
  hoveredDeviceId.value = null
  emit('navigate', device.id)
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

const handleNavigateToFull = () => {
  router.push('/dashboard/house3d')
}

onMounted(() => {
  document.addEventListener('pointermove', handlePointerMove)
})

onUnmounted(() => {
  if (hoverTimeout) {
    clearTimeout(hoverTimeout)
  }
  document.removeEventListener('pointermove', handlePointerMove)
})
</script>

<template>
  <div class="relative h-full">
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
        :max-distance="80"
        :max-polar-angle="Math.PI / 2"
        :enable-pan="false"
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
        v-for="device in displayDevices"
        :key="device.id"
        :device="device"
        v-memo="[device.id, device.positionX, device.positionY, device.positionZ, device.status]"
        @click="handleSensorClick(device, $event)"
        @hover="(isHovered, event) => handleSensorHover(device, isHovered, event)"
      />
      
      <TresGroup v-for="zone in zones" :key="'label-' + zone.name">
        <Html :position="[zone.x, 0.5, zone.z]" :center="true" :transform="false" :z-index-range="[1, 100]">
          <div 
            class="px-2 py-1 rounded text-xs font-bold text-white shadow-lg whitespace-nowrap"
            :style="{ 
              backgroundColor: zone.color + 'dd',
              borderLeft: `2px solid ${zone.color}`,
              textShadow: '0 1px 2px rgba(0,0,0,0.5)',
              pointerEvents: 'none'
            }"
          >
            {{ zone.name }}
          </div>
        </Html>
      </TresGroup>
    </TresCanvas>

    <div class="absolute top-3 right-3 flex items-center gap-2">
      <div v-if="sensorOverflow > 0" class="glass-card px-2 py-1 text-xs text-iot-muted">
        显示 {{ displayDevices.length }}/{{ devices.length }} 个传感器
      </div>
      <button 
        @click="handleNavigateToFull"
        class="flex items-center gap-1.5 px-3 py-1.5 rounded-lg bg-iot-primary/80 text-white text-xs hover:bg-iot-primary transition-colors"
      >
        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
        </svg>
        <span>完整视图</span>
      </button>
    </div>

    <div class="absolute bottom-3 left-3 flex items-center gap-3 text-xs text-iot-muted">
      <span class="flex items-center gap-1">
        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 15l-2 5L9 9l11 4-5 2zm0 0l5 5M7.188 2.239l.777 2.897M5.136 7.965l-2.898-.777M13.95 4.05l-2.122 2.122m-5.657 5.656l-2.12 2.122"></path>
        </svg>
        点击传感器查看详情
      </span>
      <span class="flex items-center gap-1">
        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 8V4m0 0h4M4 4l5 5m11-1V4m0 0h-4m4 0l-5 5M4 16v4m0 0h4m-4 0l5-5m11 5l-5-5m5 5v-4m0 4h-4"></path>
        </svg>
        拖拽旋转
      </span>
    </div>

    <SensorHoverCard
      v-if="showHoverCard && hoveredDevice"
      :device="hoveredDevice"
      :position="hoverPosition"
    />
  </div>
</template>

<style scoped>
.glass-card {
  background: rgba(17, 24, 39, 0.8);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(30, 41, 59, 0.5);
  border-radius: 8px;
}
</style>
