<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { 
  updateDevicePosition, 
  updatePointHouseDisplay,
  getAllDevices,
  getDevicePoints,
  type HouseViewDevice,
  type PointDisplayConfig,
  type Device,
  type DevicePoint 
} from '@/api/device'
import { ElMessage } from 'element-plus'

const showSuccess = (msg: string) => {
  ElMessage({
    message: msg,
    type: 'success',
    zIndex: 99999
  })
}

const showError = (msg: string) => {
  ElMessage({
    message: msg,
    type: 'error',
    zIndex: 99999
  })
}

const props = defineProps<{
  device: HouseViewDevice | null
}>()

const emit = defineEmits<{
  (e: 'close'): void
  (e: 'updated'): void
}>()

const activeTab = ref('position')
const positionX = ref(0)
const positionY = ref(1.5)
const positionZ = ref(0)
const points = ref<PointDisplayConfig[]>([])
const loading = ref(false)
const allDevices = ref<Device[]>([])
const selectedDeviceId = ref<number | null>(null)
const showInHouseFilter = ref<'all' | 'show' | 'hide'>('all')
const selectedDeviceDetail = ref<HouseViewDevice | null>(null)

const fetchAllDevices = async () => {
  try {
    const res = await getAllDevices()
    allDevices.value = res.data || []
  } catch {
    console.error('Failed to fetch devices')
  }
}

const selectDevice = async (device: Device) => {
  selectedDeviceId.value = device.id
  loading.value = true
  try {
    const pointsRes = await getDevicePoints(device.id)
    const devicePoints = pointsRes.data || []
    
    selectedDeviceDetail.value = {
      id: device.id,
      deviceName: device.deviceName,
      deviceCode: device.deviceCode,
      status: device.status || 'Offline',
      positionX: device.positionX ?? null,
      positionY: device.positionY ?? null,
      positionZ: device.positionZ ?? null,
      showInHouse: device.showInHouse ?? true,
      points: devicePoints.map(p => ({
        id: p.id,
        pointIdentifier: p.pointIdentifier,
        pointName: p.pointName,
        dataType: p.dataType,
        unit: p.unit,
        showInHouse: p.showInHouse ?? true,
        displayOrder: p.displayOrder ?? 0
      }))
    }
    
    positionX.value = device.positionX ?? 0
    positionY.value = device.positionY ?? 1.5
    positionZ.value = device.positionZ ?? 0
    points.value = devicePoints.map(p => ({
      pointId: p.id,
      showInHouse: p.showInHouse ?? true,
      displayOrder: p.displayOrder ?? 0
    }))
    activeTab.value = 'position'
  } catch {
    showError('获取设备详情失败')
  } finally {
    loading.value = false
  }
}

watch(() => props.device, (newDevice) => {
  if (newDevice) {
    selectedDeviceDetail.value = newDevice
    selectedDeviceId.value = newDevice.id
    positionX.value = newDevice.positionX ?? 0
    positionY.value = newDevice.positionY ?? 1.5
    positionZ.value = newDevice.positionZ ?? 0
    points.value = (newDevice.points || []).map(p => ({
      pointId: p.id,
      showInHouse: p.showInHouse ?? true,
      displayOrder: p.displayOrder ?? 0
    }))
    activeTab.value = 'position'
  } else {
    selectedDeviceId.value = null
    selectedDeviceDetail.value = null
    fetchAllDevices()
  }
}, { immediate: true })

const positionPresets = [
  { name: '客厅-中心', x: 10, y: 1.5, z: 8 },
  { name: '客厅-角落1', x: 14, y: 1.5, z: 12 },
  { name: '客厅-角落2', x: 6, y: 1.5, z: 4 },
  { name: '卧室-中心', x: -10, y: 1.5, z: 8 },
  { name: '卧室-角落1', x: -6, y: 1.5, z: 12 },
  { name: '卧室-角落2', x: -14, y: 1.5, z: 4 },
  { name: '厨房-中心', x: 10, y: 1.5, z: -8 },
  { name: '厨房-角落1', x: 14, y: 1.5, z: -4 },
  { name: '厨房-角落2', x: 6, y: 1.5, z: -12 },
  { name: '卫生间-中心', x: -10, y: 1.5, z: -8 },
  { name: '卫生间-角落1', x: -6, y: 1.5, z: -4 },
  { name: '卫生间-角落2', x: -14, y: 1.5, z: -12 },
  { name: '门口', x: 0, y: 1.5, z: 15 },
]

const applyPreset = (preset: typeof positionPresets[0]) => {
  positionX.value = preset.x
  positionY.value = preset.y
  positionZ.value = preset.z
}

const savePosition = async () => {
  if (!selectedDeviceId.value) return
  
  loading.value = true
  try {
    await updateDevicePosition(selectedDeviceId.value, {
      positionX: positionX.value,
      positionY: positionY.value,
      positionZ: positionZ.value
    })
    showSuccess('位置保存成功')
    emit('updated')
  } catch {
    showError('保存失败')
  } finally {
    loading.value = false
  }
}

const savePointsConfig = async () => {
  if (!points.value.length) return
  
  loading.value = true
  try {
    for (const config of points.value) {
      await updatePointHouseDisplay(config.pointId, config)
    }
    showSuccess('配置保存成功')
    emit('updated')
  } catch {
    showError('保存失败')
  } finally {
    loading.value = false
  }
}

const selectAllPoints = () => {
  points.value.forEach(p => p.showInHouse = true)
}

const deselectAllPoints = () => {
  points.value.forEach(p => p.showInHouse = false)
}

const getStatusColor = (status: string) => {
  const colors: Record<string, string> = {
    Online: 'bg-iot-success',
    Offline: 'bg-iot-muted',
    Alert: 'bg-iot-danger'
  }
  return colors[status] || 'bg-iot-muted'
}

const goBackToDeviceList = () => {
  selectedDeviceDetail.value = null
  selectedDeviceId.value = null
}

const filteredDevices = computed(() => {
  return allDevices.value.filter(d => {
    if (showInHouseFilter.value === 'show') return d.showInHouse !== false
    if (showInHouseFilter.value === 'hide') return d.showInHouse === false
    return true
  })
})
</script>

<template>
  <Teleport to="body">
    <div class="fixed inset-0 z-[10005] flex items-center justify-center" @click.self="emit('close')">
      <div class="absolute inset-0 bg-black/60 backdrop-blur-sm"></div>
      
      <div class="relative w-[480px] max-h-[80vh] rounded-xl overflow-hidden bg-iot-card border border-iot-border shadow-2xl flex flex-col">
        <!-- Header -->
        <div class="flex items-center justify-between px-5 py-4 border-b border-iot-border flex-shrink-0">
          <div class="flex items-center gap-3">
            <button 
              v-if="selectedDeviceDetail && !device"
              @click="goBackToDeviceList"
              class="p-1 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors mr-1"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
              </svg>
            </button>
            <div class="w-8 h-8 rounded-lg bg-iot-secondary/20 flex items-center justify-center">
              <svg class="w-4 h-4 text-iot-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
              </svg>
            </div>
            <div>
              <h3 class="text-sm font-medium text-white">
                {{ selectedDeviceDetail ? `配置: ${selectedDeviceDetail.deviceName}` : '传感器配置' }}
              </h3>
              <p class="text-xs text-iot-muted mt-0.5">设置位置和展示选项</p>
            </div>
          </div>
          <button 
            @click="emit('close')"
            class="p-1.5 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors"
          >
            <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>

        <!-- Device Selection (when no device selected) -->
        <div v-if="!selectedDeviceDetail" class="flex-1 overflow-hidden flex flex-col">
          <div class="px-5 py-3 border-b border-iot-border flex items-center justify-between">
            <span class="text-sm text-iot-muted">选择要配置的设备</span>
            <div class="flex items-center gap-2">
              <select 
                v-model="showInHouseFilter"
                class="text-xs px-2 py-1 rounded bg-iot-dark border border-iot-border text-iot-muted focus:outline-none"
              >
                <option value="all">全部设备</option>
                <option value="show">已展示</option>
                <option value="hide">未展示</option>
              </select>
            </div>
          </div>
          <div class="flex-1 overflow-y-auto p-3">
            <div class="space-y-2">
              <div 
                v-for="d in filteredDevices" 
                :key="d.id"
                class="flex items-center justify-between p-3 rounded-lg bg-iot-dark/50 border border-iot-border hover:border-iot-primary/50 transition-colors"
              >
                <div class="flex items-center gap-3">
                  <div class="w-8 h-8 rounded-lg bg-iot-primary/20 flex items-center justify-center">
                    <svg class="w-4 h-4 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
                    </svg>
                  </div>
                  <div>
                    <p class="text-sm text-white">{{ d.deviceName }}</p>
                    <p class="text-xs text-iot-muted">{{ d.deviceCode }}</p>
                  </div>
                </div>
                <div class="flex items-center gap-2">
                  <span class="w-2 h-2 rounded-full" :class="getStatusColor(d.status || 'Offline')"></span>
                  <span v-if="d.positionX !== null && d.positionX !== undefined" class="text-xs text-iot-primary">
                    已定位
                  </span>
                  <button 
                    @click="selectDevice(d)"
                    class="px-3 py-1 text-xs rounded-lg bg-iot-primary text-white hover:bg-iot-primary/80 transition-colors"
                  >
                    配置
                  </button>
                </div>
              </div>
              <div v-if="allDevices.length === 0" class="py-8 text-center text-iot-muted text-sm">
                暂无设备，请先添加设备
              </div>
            </div>
          </div>
        </div>

        <!-- Device Config (when device selected) -->
        <template v-else>
          <!-- Tabs -->
          <div class="flex border-b border-iot-border flex-shrink-0">
            <button 
              v-for="tab in [{ key: 'position', label: '位置配置' }, { key: 'points', label: '测点展示' }]"
              :key="tab.key"
              @click="activeTab = tab.key"
              class="flex-1 px-4 py-3 text-sm transition-colors"
              :class="activeTab === tab.key 
                ? 'text-iot-primary border-b-2 border-iot-primary bg-iot-primary/5' 
                : 'text-iot-muted hover:text-white'"
            >
              {{ tab.label }}
            </button>
          </div>

          <!-- Content -->
          <div class="p-5 overflow-y-auto flex-1">
            <!-- Position Tab -->
            <div v-if="activeTab === 'position'" class="space-y-5">
              <div class="space-y-4">
                <div class="grid grid-cols-3 gap-3">
                  <div>
                    <label class="block text-xs text-iot-muted mb-1.5">X坐标 (米)</label>
                    <input 
                      v-model.number="positionX"
                      type="number"
                      step="0.5"
                      class="w-full px-3 py-2 rounded-lg bg-iot-dark border border-iot-border text-white text-sm focus:border-iot-primary focus:outline-none"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1.5">Y坐标 (米)</label>
                    <input 
                      v-model.number="positionY"
                      type="number"
                      step="0.1"
                      min="0"
                      max="5"
                      class="w-full px-3 py-2 rounded-lg bg-iot-dark border border-iot-border text-white text-sm focus:border-iot-primary focus:outline-none"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1.5">Z坐标 (米)</label>
                    <input 
                      v-model.number="positionZ"
                      type="number"
                      step="0.5"
                      class="w-full px-3 py-2 rounded-lg bg-iot-dark border border-iot-border text-white text-sm focus:border-iot-primary focus:outline-none"
                    />
                  </div>
                </div>

                <div>
                  <label class="block text-xs text-iot-muted mb-2">快速选择位置</label>
                  <div class="flex flex-wrap gap-2">
                    <button 
                      v-for="preset in positionPresets" 
                      :key="preset.name"
                      @click="applyPreset(preset)"
                      class="px-3 py-1.5 text-xs rounded-lg bg-iot-dark border border-iot-border text-iot-muted hover:text-white hover:border-iot-primary transition-colors"
                    >
                      {{ preset.name }}
                    </button>
                  </div>
                </div>

                <button 
                  @click="savePosition"
                  :disabled="loading"
                  class="w-full py-2.5 rounded-lg bg-iot-primary text-white text-sm font-medium hover:bg-iot-primary/80 transition-colors disabled:opacity-50"
                >
                  {{ loading ? '保存中...' : '保存位置' }}
                </button>
              </div>
            </div>

            <!-- Points Tab -->
            <div v-if="activeTab === 'points'" class="space-y-4">
              <div v-if="selectedDeviceDetail?.points?.length" class="space-y-4">
                <div class="flex items-center gap-2">
                  <button 
                    @click="selectAllPoints"
                    class="px-3 py-1.5 text-xs rounded-lg bg-iot-dark border border-iot-border text-iot-muted hover:text-white transition-colors"
                  >
                    全选
                  </button>
                  <button 
                    @click="deselectAllPoints"
                    class="px-3 py-1.5 text-xs rounded-lg bg-iot-dark border border-iot-border text-iot-muted hover:text-white transition-colors"
                  >
                    取消全选
                  </button>
                </div>

                <div class="space-y-2 max-h-60 overflow-y-auto">
                  <label 
                    v-for="(point, index) in selectedDeviceDetail.points" 
                    :key="point.id"
                    class="flex items-center justify-between p-3 rounded-lg bg-iot-dark/50 border border-iot-border cursor-pointer hover:border-iot-primary/50 transition-colors"
                  >
                    <div class="flex items-center gap-3">
                      <input 
                        v-model="points[index].showInHouse"
                        type="checkbox"
                        class="w-4 h-4 rounded border-iot-border bg-iot-dark text-iot-primary focus:ring-iot-primary"
                      />
                      <span class="text-sm text-white">{{ point.pointName }}</span>
                    </div>
                    <span class="text-xs text-iot-muted">{{ point.unit || '--' }}</span>
                  </label>
                </div>

                <button 
                  @click="savePointsConfig"
                  :disabled="loading"
                  class="w-full py-2.5 rounded-lg bg-iot-primary text-white text-sm font-medium hover:bg-iot-primary/80 transition-colors disabled:opacity-50"
                >
                  {{ loading ? '保存中...' : '保存配置' }}
                </button>
              </div>
              <div v-else class="py-8 text-center text-iot-muted text-sm">
                该设备没有测点数据
              </div>
            </div>
          </div>
        </template>
      </div>
    </div>
  </Teleport>
</template>
