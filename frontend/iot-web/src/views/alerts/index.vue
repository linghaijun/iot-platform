<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div class="flex items-center space-x-4">
        <select v-model="statusFilter" class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white">
          <option value="">全部状态</option>
          <option value="Triggered">触发中</option>
          <option value="Acknowledged">已确认</option>
          <option value="Recovered">已恢复</option>
        </select>
        <select v-model="severityFilter" class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white">
          <option value="">全部级别</option>
          <option value="Info">提示</option>
          <option value="Warning">警告</option>
          <option value="Critical">严重</option>
        </select>
      </div>
      <button class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90">+ 创建告警规则</button>
    </div>

    <div class="glass-card overflow-hidden">
      <table class="w-full">
        <thead class="bg-iot-dark/50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted">级别</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted">告警内容</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted">设备</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted">状态</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted">触发时间</th>
            <th class="px-6 py-3 text-right text-xs font-medium text-iot-muted">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-iot-border">
          <tr v-for="alert in alerts" :key="alert.id" class="hover:bg-iot-dark/30">
            <td class="px-6 py-4"><span class="px-2 py-1 text-xs rounded-full" :class="getSeverityClass(alert.severity)">{{ alert.severityText }}</span></td>
            <td class="px-6 py-4 text-white">{{ alert.message }}</td>
            <td class="px-6 py-4 text-iot-muted">{{ alert.device }}</td>
            <td class="px-6 py-4"><span class="px-2 py-1 text-xs rounded-full" :class="getStatusClass(alert.status)">{{ alert.statusText }}</span></td>
            <td class="px-6 py-4 text-iot-muted">{{ alert.triggerTime }}</td>
            <td class="px-6 py-4 text-right">
              <button class="text-iot-primary hover:text-iot-primary/80 mr-3" v-if="alert.status === 'Triggered'">确认</button>
              <button class="text-iot-muted hover:text-white">详情</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const statusFilter = ref('')
const severityFilter = ref('')

const alerts = ref([
  { id: 1, severity: 'Critical', severityText: '严重', message: '温度传感器温度超过80°C', device: '温度传感器-A01', status: 'Triggered', statusText: '触发中', triggerTime: '2024-01-15 10:30:00' },
  { id: 2, severity: 'Warning', severityText: '警告', message: '湿度超过阈值70%', device: '湿度传感器-B02', status: 'Acknowledged', statusText: '已确认', triggerTime: '2024-01-15 10:15:00' },
  { id: 3, severity: 'Critical', severityText: '严重', message: '设备离线超过10分钟', device: '压力传感器-C03', status: 'Recovered', statusText: '已恢复', triggerTime: '2024-01-15 09:30:00' },
  { id: 4, severity: 'Info', severityText: '提示', message: '电压恢复正常', device: '电表-E05', status: 'Recovered', statusText: '已恢复', triggerTime: '2024-01-15 09:00:00' }
])

const getSeverityClass = (severity: string) => {
  const classes: Record<string, string> = {
    'Info': 'bg-iot-primary/20 text-iot-primary',
    'Warning': 'bg-iot-warning/20 text-iot-warning',
    'Critical': 'bg-iot-danger/20 text-iot-danger'
  }
  return classes[severity] || ''
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    'Triggered': 'bg-iot-danger/20 text-iot-danger',
    'Acknowledged': 'bg-iot-warning/20 text-iot-warning',
    'Recovered': 'bg-iot-success/20 text-iot-success'
  }
  return classes[status] || ''
}
</script>
