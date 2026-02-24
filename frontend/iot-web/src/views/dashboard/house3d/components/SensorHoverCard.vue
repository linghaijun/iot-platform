<script setup lang="ts">
import { computed } from 'vue'
import type { HouseViewDevice } from '@/api/device'

const props = defineProps<{
  device: HouseViewDevice
  position: { x: number; y: number }
}>()

const statusConfig = computed(() => {
  const configs: Record<string, { text: string; class: string; dot: string }> = {
    Online: { text: '在线', class: 'text-iot-success', dot: 'bg-iot-success' },
    Offline: { text: '离线', class: 'text-iot-muted', dot: 'bg-iot-muted' },
    Alert: { text: '告警', class: 'text-iot-danger', dot: 'bg-iot-danger' }
  }
  return configs[props.device.status] || configs.Offline
})

const visiblePoints = computed(() => {
  const points = props.device.points?.filter(p => p.showInHouse !== false) || []
  return points
    .sort((a, b) => (a.displayOrder || 0) - (b.displayOrder || 0))
    .slice(0, 3)
})

const remainingCount = computed(() => {
  const points = props.device.points?.filter(p => p.showInHouse !== false) || []
  return Math.max(0, points.length - 3)
})

const formatValue = (value: unknown, dataType: string, unit?: string) => {
  if (value === null || value === undefined) return '--'
  
  let displayValue = String(value)
  
  if (dataType === 'float' || dataType === 'integer') {
    const num = Number(value)
    if (!isNaN(num)) {
      displayValue = dataType === 'float' ? num.toFixed(2) : num.toString()
    }
  }
  
  return unit ? `${displayValue} ${unit}` : displayValue
}

const cardStyle = computed(() => {
  const cardWidth = 240
  const cardHeight = 160
  const padding = 15
  
  let left = props.position.x + padding
  let top = props.position.y + padding
  
  if (left + cardWidth > window.innerWidth - padding) {
    left = props.position.x - cardWidth - padding
  }
  if (top + cardHeight > window.innerHeight - padding) {
    top = props.position.y - cardHeight - padding
  }
  
  left = Math.max(padding, left)
  top = Math.max(padding, top)
  
  return {
    left: `${left}px`,
    top: `${top}px`
  }
})
</script>

<template>
  <Teleport to="body">
    <div 
      class="fixed z-[10000] w-60 rounded-xl overflow-hidden shadow-2xl pointer-events-none"
      :style="cardStyle"
    >
      <div class="flex items-center gap-3 px-4 py-3 bg-iot-card border-b border-iot-border">
        <div class="w-8 h-8 rounded-lg bg-iot-primary/20 flex items-center justify-center flex-shrink-0">
          <svg class="w-4 h-4 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
          </svg>
        </div>
        <div class="min-w-0 flex-1">
          <h3 class="text-sm font-medium text-white truncate">{{ device.deviceName }}</h3>
          <div class="flex items-center gap-1.5 mt-0.5">
            <span class="w-1.5 h-1.5 rounded-full" :class="statusConfig.dot"></span>
            <span class="text-xs" :class="statusConfig.class">{{ statusConfig.text }}</span>
            <span class="text-xs text-iot-muted ml-1">{{ device.deviceCode }}</span>
          </div>
        </div>
      </div>

      <div class="p-3 space-y-1.5 bg-iot-dark/95 backdrop-blur-sm">
        <div 
          v-for="point in visiblePoints" 
          :key="point.id" 
          class="flex items-center justify-between px-3 py-2 rounded-lg bg-iot-card/50"
        >
          <span class="text-xs text-iot-muted truncate max-w-[100px]">{{ point.pointName }}</span>
          <span class="text-sm font-medium text-white flex-shrink-0">
            {{ formatValue(point.latestValue, point.dataType, point.unit) }}
          </span>
        </div>
        <div v-if="remainingCount > 0" class="text-xs text-iot-muted text-center py-1">
          +{{ remainingCount }} 更多测点
        </div>
        <div v-if="!visiblePoints.length" class="py-3 text-center text-iot-muted text-xs">
          暂无测点数据
        </div>
      </div>
    </div>
  </Teleport>
</template>
