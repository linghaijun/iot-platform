<template>
  <div class="point-chart">
    <div class="flex items-center justify-between mb-2">
      <div class="flex items-center">
        <span class="text-sm font-medium text-white">{{ pointName }}</span>
        <span v-if="unit" class="text-xs text-iot-muted ml-1">({{ unit }})</span>
      </div>
      <select
        v-model="localAggregation"
        @change="onAggregationChange"
        class="text-xs bg-iot-dark border border-iot-border rounded px-2 py-1 text-iot-muted focus:outline-none focus:border-iot-primary"
      >
        <option value="mean">平均值</option>
        <option value="sum">累计求和</option>
        <option value="min">最小值</option>
        <option value="max">最大值</option>
      </select>
    </div>
    <div v-if="loading" class="h-48 flex items-center justify-center">
      <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-iot-primary"></div>
    </div>
    <div v-else-if="error" class="h-48 flex items-center justify-center text-iot-danger text-sm">
      {{ error }}
    </div>
    <div v-else-if="chartData.length === 0" class="h-48 flex items-center justify-center text-iot-muted text-sm">
      暂无数据
    </div>
    <v-chart v-else class="chart" :option="chartOption" autoresize />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import VChart from 'vue-echarts'
import type { EChartsOption } from 'echarts'
import type { TelemetryBatchDataPoint } from '@/api/telemetry'

const props = defineProps<{
  pointId: string
  pointName: string
  unit?: string
  aggregation: string
  data: TelemetryBatchDataPoint[]
  loading?: boolean
  error?: string
}>()

const emit = defineEmits<{
  (e: 'aggregation-change', value: string): void
}>()

const localAggregation = ref(props.aggregation)

const chartData = computed(() => props.data || [])

const chartOption = computed<EChartsOption>(() => ({
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    top: '10%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: chartData.value.map(d => {
      if (d.time) {
        const date = new Date(d.time)
        return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
      }
      return ''
    }),
    axisLine: { lineStyle: { color: '#374151' } },
    axisLabel: { color: '#9CA3AF', fontSize: 10 }
  },
  yAxis: {
    type: 'value',
    axisLine: { lineStyle: { color: '#374151' } },
    axisLabel: { color: '#9CA3AF', fontSize: 10 },
    splitLine: { lineStyle: { color: '#374151', type: 'dashed' } }
  },
  series: [{
    type: 'line',
    smooth: true,
    symbol: 'none',
    lineStyle: { color: '#3B82F6', width: 2 },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
          { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
        ]
      }
    },
    data: chartData.value.map(d => d.value)
  }],
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(17, 24, 39, 0.9)',
    borderColor: '#374151',
    textStyle: { color: '#F9FAFB' },
    formatter: (params: any) => {
      const point = params[0]
      return `${point.name}<br/>${props.pointName}: ${point.value}${props.unit ? ' ' + props.unit : ''}`
    }
  }
}))

const onAggregationChange = () => {
  emit('aggregation-change', localAggregation.value)
}

watch(() => props.aggregation, (val) => {
  localAggregation.value = val
})
</script>

<style scoped>
.point-chart {
  background: rgba(17, 24, 39, 0.5);
  border: 1px solid #374151;
  border-radius: 0.5rem;
  padding: 1rem;
}

.chart {
  height: 192px;
  width: 100%;
}
</style>
