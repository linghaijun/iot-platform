<template>
  <div class="glass-card p-4">
    <div class="flex items-center justify-between mb-2">
      <span class="text-sm text-iot-muted">{{ point.pointName }}</span>
      <span class="text-xs text-iot-muted/60">{{ point.pointIdentifier }}</span>
    </div>
    <div class="flex items-baseline">
      <span class="text-2xl font-bold text-white">
        {{ displayValue }}
      </span>
      <span v-if="point.unit" class="ml-1 text-sm text-iot-muted">
        {{ point.unit }}
      </span>
    </div>
    <div v-if="point.description" class="mt-1 text-xs text-iot-muted/60 truncate">
      {{ point.description }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { DevicePoint } from '@/api/device'
import { formatValueByPrecision } from '@/utils/format'

interface Props {
  point: DevicePoint
  value?: number | string | boolean | null
}

const props = defineProps<Props>()

const displayValue = computed(() => {
  return formatValueByPrecision(props.value, {
    dataType: props.point.dataType,
    precision: props.point.precision,
    unit: props.point.unit
  })
})
</script>
