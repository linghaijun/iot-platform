<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div class="flex items-center space-x-4">
        <select v-model="typeFilter" class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white">
          <option value="">全部类型</option>
          <option value="realtime">实时数据</option>
          <option value="trend">趋势报表</option>
          <option value="alarm">告警汇总</option>
        </select>
      </div>
      <button class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90">+ 创建报表</button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="report in reports" :key="report.id" class="glass-card p-6">
        <div class="flex items-start justify-between">
          <div>
            <h3 class="text-lg font-medium text-white">{{ report.name }}</h3>
            <p class="text-sm text-iot-muted mt-1">{{ report.typeText }}</p>
          </div>
          <span class="px-2 py-1 text-xs rounded-full" :class="getStatusClass(report.status)">{{ report.statusText }}</span>
        </div>
        <div class="mt-4 pt-4 border-t border-iot-border">
          <div class="flex items-center justify-between text-sm">
            <span class="text-iot-muted">生成时间: {{ report.lastGenerate }}</span>
            <div class="space-x-2">
              <button class="text-iot-primary hover:text-iot-primary/80">下载</button>
              <button class="text-iot-muted hover:text-white">编辑</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const typeFilter = ref('')

const reports = ref([
  { id: 1, name: '日报表-温度', type: 'realtime', typeText: '实时数据', status: 'enabled', statusText: '启用', lastGenerate: '2024-01-15 00:00:00' },
  { id: 2, name: '周报表-设备运行', type: 'trend', typeText: '趋势报表', status: 'enabled', statusText: '启用', lastGenerate: '2024-01-14 00:00:00' },
  { id: 3, name: '月报表-告警汇总', type: 'alarm', typeText: '告警汇总', status: 'disabled', statusText: '禁用', lastGenerate: '2024-01-01 00:00:00' }
])

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    'enabled': 'bg-iot-success/20 text-iot-success',
    'disabled': 'bg-iot-muted/20 text-iot-muted'
  }
  return classes[status] || ''
}
</script>
