<template>
  <div class="string-data-table">
    <div class="flex items-center justify-between mb-4">
      <h4 class="text-sm font-medium text-white">{{ pointName }}</h4>
      <span class="text-xs text-iot-muted">共 {{ data.length }} 条记录</span>
    </div>
    <div v-if="loading" class="flex justify-center py-8">
      <div class="animate-spin rounded-full h-6 w-6 border-b-2 border-iot-primary"></div>
    </div>
    <div v-else-if="error" class="text-center py-8 text-iot-danger text-sm">
      {{ error }}
    </div>
    <div v-else-if="data.length === 0" class="text-center py-8 text-iot-muted text-sm">
      暂无数据
    </div>
    <table v-else class="w-full">
      <thead>
        <tr class="text-left text-iot-muted text-xs border-b border-iot-border">
          <th class="pb-2 w-48">时间</th>
          <th class="pb-2">值</th>
        </tr>
      </thead>
      <tbody class="divide-y divide-iot-border">
        <tr v-for="(item, index) in paginatedData" :key="index" class="text-sm">
          <td class="py-2 text-iot-muted">{{ formatTime(item.time) }}</td>
          <td class="py-2 text-white">{{ item.value ?? '-' }}</td>
        </tr>
      </tbody>
    </table>
    <div v-if="data.length > pageSize" class="flex justify-center mt-4 space-x-2">
      <button
        @click="currentPage = Math.max(1, currentPage - 1)"
        :disabled="currentPage === 1"
        class="px-3 py-1 text-xs rounded bg-iot-dark border border-iot-border text-iot-muted hover:border-iot-primary disabled:opacity-50 disabled:cursor-not-allowed"
      >
        上一页
      </button>
      <span class="px-3 py-1 text-xs text-iot-muted">
        {{ currentPage }} / {{ totalPages }}
      </span>
      <button
        @click="currentPage = Math.min(totalPages, currentPage + 1)"
        :disabled="currentPage === totalPages"
        class="px-3 py-1 text-xs rounded bg-iot-dark border border-iot-border text-iot-muted hover:border-iot-primary disabled:opacity-50 disabled:cursor-not-allowed"
      >
        下一页
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

interface DataItem {
  time: string
  value: string | number | null
}

const props = withDefaults(defineProps<{
  pointName: string
  data: DataItem[]
  loading?: boolean
  error?: string
}>(), {
  data: () => []
})

const currentPage = ref(1)
const pageSize = 10

const totalPages = computed(() => Math.ceil(props.data.length / pageSize))

const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return props.data.slice(start, end)
})

const formatTime = (time: string) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}
</script>

<style scoped>
.string-data-table {
  padding: 1rem;
}
</style>
