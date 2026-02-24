<script setup lang="ts">
import { computed } from 'vue'
import type { HouseViewDevice } from '@/api/device'

const props = defineProps<{
  device: HouseViewDevice
  position: { x: number; y: number }
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'config'): void
}>()

const statusConfig = computed(() => {
  const configs: Record<string, { text: string; class: string; dot: string }> = {
    Online: { text: '在线', class: 'text-iot-success', dot: 'bg-iot-success' },
    Offline: { text: '离线', class: 'text-iot-muted', dot: 'bg-iot-muted' },
    Alert: { text: '告警', class: 'text-iot-danger', dot: 'bg-iot-danger' }
  }
  return configs[props.device.status] || configs.Offline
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

const popupStyle = computed(() => ({
  left: `${Math.min(props.position.x + 10, window.innerWidth - 320)}px`,
  top: `${Math.min(props.position.y + 10, window.innerHeight - 300)}px`
}))
</script>

<template>
  <Teleport to="body">
    <div 
      class="fixed z-[10000] w-72 rounded-xl overflow-hidden shadow-2xl"
      :style="popupStyle"
      @click.stop
    >
      <!-- Header -->
      <div class="flex items-center justify-between px-4 py-3 bg-iot-card border-b border-iot-border">
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-lg bg-iot-primary/20 flex items-center justify-center">
            <svg class="w-4 h-4 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
            </svg>
          </div>
          <div>
            <h3 class="text-sm font-medium text-white">{{ device.deviceName }}</h3>
            <div class="flex items-center gap-1.5 mt-0.5">
              <span class="w-1.5 h-1.5 rounded-full" :class="statusConfig.dot"></span>
              <span class="text-xs" :class="statusConfig.class">{{ statusConfig.text }}</span>
            </div>
          </div>
        </div>
        <button 
          @click="emit('close')"
          class="p-1 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
          </svg>
        </button>
      </div>

      <!-- Content -->
      <div class="p-3 space-y-2 bg-iot-dark/95 backdrop-blur-sm max-h-60 overflow-y-auto">
        <div 
          v-for="point in device.points" 
          :key="point.id" 
          class="flex items-center justify-between px-3 py-2 rounded-lg bg-iot-card/50"
        >
          <span class="text-xs text-iot-muted">{{ point.pointName }}</span>
          <span class="text-sm font-medium text-white">
            {{ formatValue(point.latestValue, point.dataType, point.unit) }}
          </span>
        </div>
        <div v-if="!device.points?.length" class="py-6 text-center text-iot-muted text-sm">
          暂无测点数据
        </div>
      </div>

      <!-- Footer -->
      <div class="flex items-center justify-end gap-2 px-4 py-3 bg-iot-card border-t border-iot-border">
        <button 
          @click="emit('config')"
          class="px-3 py-1.5 text-xs rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors"
        >
          配置位置
        </button>
        <router-link 
          :to="`/devices/${device.id}`"
          class="px-3 py-1.5 text-xs rounded-lg bg-iot-primary text-white hover:bg-iot-primary/80 transition-colors"
        >
          查看详情
        </router-link>
      </div>
    </div>
  </Teleport>
</template>
