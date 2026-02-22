<template>
  <div class="point-charts-grid">
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <PointChart
        v-for="point in visiblePoints"
        :key="point.pointId"
        :point-id="point.pointId"
        :point-name="point.pointName"
        :unit="point.unit"
        :aggregation="point.aggregation"
        :data="getPointData(point.pointId)"
        :loading="loading"
        :error="error"
        @aggregation-change="(val) => onAggregationChange(point.pointId, val)"
      />
    </div>
    <div v-if="numericPoints.length > maxVisible" class="mt-4 text-center">
      <button
        @click="showAll = !showAll"
        class="text-iot-primary text-sm hover:underline"
      >
        {{ showAll ? '收起' : `查看更多 (${numericPoints.length - maxVisible}个)` }}
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import PointChart from './PointChart.vue'
import type { TelemetryBatchDataPoint } from '@/api/telemetry'

interface NumericPoint {
  pointId: string
  pointName: string
  unit?: string
  aggregation: string
  pointConfigId: number
}

const props = withDefaults(defineProps<{
  numericPoints: NumericPoint[]
  chartData: Map<string, TelemetryBatchDataPoint[]>
  loading?: boolean
  error?: string
  maxVisible?: number
}>(), {
  numericPoints: () => [],
  chartData: () => new Map(),
  maxVisible: 6
})

const emit = defineEmits<{
  (e: 'aggregation-change', pointId: string, aggregation: string): void
}>()

const showAll = ref(false)

const visiblePoints = computed(() => {
  if (showAll.value) {
    return props.numericPoints
  }
  return props.numericPoints.slice(0, props.maxVisible)
})

const getPointData = (pointId: string): TelemetryBatchDataPoint[] => {
  return props.chartData.get(pointId) || []
}

const onAggregationChange = (pointId: string, aggregation: string) => {
  emit('aggregation-change', pointId, aggregation)
}
</script>

<style scoped>
.point-charts-grid {
  width: 100%;
}
</style>
