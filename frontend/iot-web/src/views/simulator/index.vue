<template>
  <div class="space-y-6">
    <div class="glass-card p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-medium text-white">模拟器状态</h3>
        <div class="flex items-center space-x-2">
          <span 
            class="px-3 py-1 rounded-full text-sm font-medium"
            :class="statusClass"
          >
            {{ statusText }}
          </span>
        </div>
      </div>
      
      <div class="grid grid-cols-4 gap-6">
        <div class="bg-iot-dark rounded-lg p-4">
          <p class="text-iot-muted text-sm">设备总数</p>
          <p class="text-2xl font-bold text-white mt-1">{{ status?.deviceCount || 0 }}</p>
        </div>
        <div class="bg-iot-dark rounded-lg p-4">
          <p class="text-iot-muted text-sm">在线设备</p>
          <p class="text-2xl font-bold text-white mt-1">{{ status?.activeDeviceCount || 0 }}</p>
        </div>
        <div class="bg-iot-dark rounded-lg p-4">
          <p class="text-iot-muted text-sm">数据频率</p>
          <p class="text-2xl font-bold text-white mt-1">{{ status?.dataFrequencyMs || 0 }} ms</p>
        </div>
        <div class="bg-iot-dark rounded-lg p-4">
          <p class="text-iot-muted text-sm">已生成数据点</p>
          <p class="text-2xl font-bold text-white mt-1">{{ formatNumber(status?.totalDataPointsGenerated || 0) }}</p>
        </div>
      </div>

      <div class="mt-4 flex items-center space-x-4 text-sm text-iot-muted">
        <span v-if="status?.startTime">
          启动时间: {{ formatTime(status.startTime) }}
        </span>
        <span v-if="status?.lastDataTime">
          最后数据: {{ formatTime(status.lastDataTime) }}
        </span>
      </div>
    </div>

    <div class="glass-card p-6">
      <h3 class="text-lg font-medium text-white mb-6">选择已保存的配置</h3>
      <div class="flex items-center space-x-4">
        <div class="flex-1">
          <select 
            v-model="selectedConfigId"
            @change="onSavedConfigChange"
            class="w-full px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white"
          >
            <option :value="null">选择配置...</option>
            <option v-for="cfg in savedConfigs" :key="cfg.id" :value="cfg.id">
              {{ cfg.name }} ({{ cfg.deviceCount }} 设备)
            </option>
          </select>
        </div>
        <button 
          v-if="selectedConfigId"
          @click="deleteSavedConfig"
          class="px-3 py-2 bg-red-600/20 text-red-400 rounded-lg hover:bg-red-600/30 text-sm"
        >
          删除
        </button>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-6">
      <div class="glass-card p-6">
        <h3 class="text-lg font-medium text-white mb-6">配置参数</h3>
        
        <div class="space-y-4">
          <div>
            <label class="block text-sm text-iot-muted mb-2">模拟器名称</label>
            <input 
              v-model="config.name" 
              type="text" 
              class="w-full px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white"
              placeholder="输入模拟器名称"
            />
          </div>

          <div>
            <label class="block text-sm text-iot-muted mb-2">设备类型</label>
            <select 
              v-model="config.deviceTypeId"
              @change="onDeviceTypeChange"
              class="w-full px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white"
            >
              <option :value="undefined">请选择设备类型</option>
              <option v-for="type in deviceTypes" :key="type.id" :value="type.id">
                {{ type.typeName }}
              </option>
            </select>
            <p v-if="config.deviceTypeId" class="text-xs text-iot-muted mt-1">
              将使用该设备类型的点位配置进行模拟
            </p>
          </div>
          
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm text-iot-muted mb-2">设备数量</label>
              <input 
                :value="computedDeviceCount"
                type="number"
                disabled
                class="w-full px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white disabled:opacity-70 disabled:cursor-not-allowed"
              />
            </div>
            <div>
              <label class="block text-sm text-iot-muted mb-2">数据频率 (ms)</label>
              <input 
                v-model.number="config.dataFrequencyMs" 
                type="number" 
                min="100" 
                max="60000"
                class="w-full px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white"
              />
            </div>
          </div>

          <div>
            <label class="block text-sm text-iot-muted mb-2">选择真实设备 (可选)</label>
            <div class="border border-iot-border rounded-lg p-3 bg-iot-dark max-h-40 overflow-y-auto">
              <div v-if="realDevices.length === 0" class="text-iot-muted text-sm text-center py-2">
                暂无真实设备
              </div>
              <div v-else class="space-y-2">
                <label 
                  v-for="device in realDevices" 
                  :key="device.id"
                  class="flex items-center space-x-2 cursor-pointer hover:bg-iot-card p-2 rounded"
                >
                  <input 
                    type="checkbox" 
                    :value="device.id"
                    v-model="selectedDeviceIds"
                    class="rounded border-iot-border"
                  />
                  <span class="text-white text-sm">{{ device.deviceName }}</span>
                  <span class="text-iot-muted text-xs">({{ device.deviceCode }})</span>
                </label>
              </div>
            </div>
            <p class="text-xs text-iot-muted mt-1">
              已选择 {{ selectedDeviceIds.length }} 个真实设备，将使用真实设备名称
            </p>
          </div>

          <div class="pt-4 border-t border-iot-border">
            <div class="flex items-center justify-between mb-4">
              <h4 class="text-sm font-medium text-iot-muted">点位配置</h4>
              <span v-if="config.deviceTypeId" class="text-xs text-iot-primary">已加载设备类型点位</span>
            </div>
            <div class="space-y-3">
              <div 
                v-for="(point, index) in config.pointConfigs" 
                :key="index"
                class="bg-iot-dark rounded-lg p-4 relative"
              >
                <button 
                  @click="removePoint(index)"
                  class="absolute top-2 right-2 p-1 text-iot-muted hover:text-red-400 transition-colors"
                  title="删除点位"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                  </svg>
                </button>
                <div class="grid grid-cols-3 gap-3">
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">点位名称</label>
                    <input 
                      v-model="point.pointName" 
                      type="text" 
                      class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">数据类型</label>
                    <select 
                      v-model="point.dataType"
                      class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                    >
                      <option value="number">数值</option>
                      <option value="string">字符串</option>
                      <option value="boolean">布尔</option>
                    </select>
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">值模式</label>
                    <select 
                      v-model="point.pattern"
                      class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                    >
                      <option value="random">随机</option>
                      <option value="constant">常量</option>
                      <option value="sine">正弦波</option>
                      <option value="linear">线性</option>
                    </select>
                  </div>
                </div>
                <div v-if="point.pattern === 'random'" class="grid grid-cols-2 gap-3 mt-3">
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">最小值</label>
                    <input 
                      v-model.number="point.minValue" 
                      type="number" 
                      class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">最大值</label>
                    <input 
                      v-model.number="point.maxValue" 
                      type="number" 
                      class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                </div>
                <div v-if="point.pattern === 'constant'" class="mt-3">
                  <label class="block text-xs text-iot-muted mb-1">常量值</label>
                  <input 
                    v-model.number="point.constantValue" 
                    type="number" 
                    class="w-full px-2 py-1 bg-iot-card border border-iot-border rounded text-white text-sm"
                  />
                </div>
              </div>
              <div class="mt-3 flex items-center space-x-2">
                <select 
                  v-model="selectedPointToAdd"
                  class="flex-1 px-3 py-2 bg-iot-dark border border-iot-border rounded-lg text-white text-sm"
                >
                  <option :value="null">选择要添加的点位...</option>
                  <option 
                    v-for="point in availablePoints" 
                    :key="point.pointIdentifier" 
                    :value="point"
                  >
                    {{ point.pointName }} ({{ point.pointIdentifier }})
                  </option>
                </select>
                <button 
                  @click="addSelectedPoint"
                  :disabled="!selectedPointToAdd"
                  class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90 disabled:opacity-50 text-sm"
                >
                  添加
                </button>
              </div>
            </div>
          </div>

          <div class="pt-4 flex justify-end space-x-3">
            <button 
              @click="applyConfig"
              :disabled="loading"
              class="px-6 py-2 bg-iot-card text-white rounded-lg hover:bg-iot-dark disabled:opacity-50"
            >
              应用配置
            </button>
            <button 
              @click="saveConfig"
              :disabled="saving"
              class="px-6 py-2 iot-gradient text-white rounded-lg hover:opacity-90 disabled:opacity-50"
            >
              {{ saving ? '保存中...' : '保存配置' }}
            </button>
          </div>
        </div>
      </div>

      <div class="glass-card p-6">
        <h3 class="text-lg font-medium text-white mb-6">控制面板</h3>
        
        <div class="space-y-4">
          <div class="grid grid-cols-2 gap-4">
            <button 
              @click="startSimulator"
              :disabled="status?.status === 'RUNNING' || loading"
              class="px-6 py-3 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center space-x-2"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <span>启动</span>
            </button>
            <button 
              @click="stopSimulator"
              :disabled="status?.status === 'STOPPED' || loading"
              class="px-6 py-3 bg-red-600 text-white rounded-lg hover:bg-red-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center space-x-2"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 10a1 1 0 011-1h4a1 1 0 011 1v4a1 1 0 01-1 1h-4a1 1 0 01-1-1v-4z"></path>
              </svg>
              <span>停止</span>
            </button>
          </div>
          
          <div class="grid grid-cols-2 gap-4">
            <button 
              v-if="status?.status !== 'PAUSED'"
              @click="pauseSimulator"
              :disabled="status?.status !== 'RUNNING' || loading"
              class="px-6 py-3 bg-yellow-600 text-white rounded-lg hover:bg-yellow-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center space-x-2"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 9v6m4-6v6m7-3a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <span>暂停</span>
            </button>
            <button 
              v-else
              @click="resumeSimulator"
              :disabled="loading"
              class="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center space-x-2"
            >
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M14.752 11.168l-3.197-2.132A1 1 0 0010 9.87v4.263a1 1 0 001.555.832l3.197-2.132a1 1 0 000-1.664z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
              </svg>
              <span>恢复</span>
            </button>
          </div>
        </div>

        <div class="mt-6 pt-6 border-t border-iot-border">
          <h4 class="text-sm font-medium text-iot-muted mb-4">模拟设备列表</h4>
          <div class="space-y-2 max-h-64 overflow-y-auto">
            <div 
              v-for="device in status?.devices" 
              :key="device.deviceId"
              class="flex items-center justify-between bg-iot-dark rounded-lg p-3"
            >
              <div class="flex items-center space-x-3">
                <span 
                  class="w-2 h-2 rounded-full"
                  :class="device.status === 'ONLINE' ? 'bg-green-500' : 'bg-red-500'"
                ></span>
                <div>
                  <p class="text-white text-sm">{{ device.deviceName }}</p>
                  <p class="text-iot-muted text-xs">{{ device.deviceCode }}</p>
                </div>
              </div>
              <div class="flex items-center space-x-2">
                <button 
                  v-if="device.status === 'ONLINE'"
                  @click="triggerOffline(device.deviceId)"
                  class="px-2 py-1 text-xs bg-red-600/20 text-red-400 rounded hover:bg-red-600/30"
                >
                  离线
                </button>
                <button 
                  v-else
                  @click="triggerOnline(device.deviceId)"
                  class="px-2 py-1 text-xs bg-green-600/20 text-green-400 rounded hover:bg-green-600/30"
                >
                  上线
                </button>
                <button 
                  @click="triggerAlert(device.deviceId)"
                  class="px-2 py-1 text-xs bg-yellow-600/20 text-yellow-400 rounded hover:bg-yellow-600/30"
                >
                  告警
                </button>
              </div>
            </div>
            <div v-if="!status?.devices?.length" class="text-center text-iot-muted py-4">
              暂无模拟设备
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getSimulatorStatus,
  configureSimulator,
  saveSimulatorConfig,
  getSimulatorConfigs,
  loadSimulatorConfig,
  deleteSimulatorConfig,
  getRealDevices,
  startSimulator as startApi,
  stopSimulator as stopApi,
  pauseSimulator as pauseApi,
  resumeSimulator as resumeApi,
  triggerDeviceOffline,
  triggerDeviceOnline,
  triggerAlert as triggerAlertApi,
  getAllDeviceTypes,
  getDeviceTypePoints,
  type SimulatorStatusResponse,
  type SimulatorConfigRequest,
  type PointConfig,
  type DeviceType,
  type DeviceTypePoint,
  type RealDevice,
  type SavedSimulatorConfig
} from '@/api/simulator'

const status = ref<SimulatorStatusResponse | null>(null)
const loading = ref(false)
const saving = ref(false)
const deviceTypes = ref<DeviceType[]>([])
const deviceTypePoints = ref<DeviceTypePoint[]>([])
const realDevices = ref<RealDevice[]>([])
const savedConfigs = ref<SavedSimulatorConfig[]>([])
const selectedPointToAdd = ref<DeviceTypePoint | null>(null)
const selectedConfigId = ref<number | null>(null)
const selectedDeviceIds = ref<number[]>([])
let pollingTimer: ReturnType<typeof setInterval> | null = null

const config = ref<SimulatorConfigRequest>({
  name: '',
  dataFrequencyMs: 1000,
  deviceTypeId: undefined,
  pointConfigs: [],
  deviceIds: []
})

const availablePoints = computed(() => {
  const addedPointIds = new Set(config.value.pointConfigs?.map(p => p.pointId) || [])
  return deviceTypePoints.value.filter(p => !addedPointIds.has(p.pointIdentifier))
})

const computedDeviceCount = computed(() => {
  if (selectedDeviceIds.value.length > 0) {
    return selectedDeviceIds.value.length
  }
  return 0
})

const statusText = computed(() => {
  switch (status.value?.status) {
    case 'RUNNING': return '运行中'
    case 'PAUSED': return '已暂停'
    default: return '已停止'
  }
})

const statusClass = computed(() => {
  switch (status.value?.status) {
    case 'RUNNING': return 'bg-green-600/20 text-green-400'
    case 'PAUSED': return 'bg-yellow-600/20 text-yellow-400'
    default: return 'bg-red-600/20 text-red-400'
  }
})

function formatNumber(num: number): string {
  return num.toLocaleString()
}

function formatTime(time: string): string {
  return new Date(time).toLocaleString('zh-CN')
}

function addSelectedPoint() {
  if (!selectedPointToAdd.value) return
  
  const point = selectedPointToAdd.value
  // 映射 dataType: integer/float -> number
  const mappedDataType = mapDataType(point.dataType)
  config.value.pointConfigs?.push({
    pointId: point.pointIdentifier,
    pointName: point.pointName,
    dataType: mappedDataType,
    unit: point.unit || '',
    pattern: 'random',
    minValue: 0,
    maxValue: 100
  })
  
  selectedPointToAdd.value = null
}

function mapDataType(dataType: string | undefined): string {
  if (!dataType) return 'number'
  const type = dataType.toLowerCase()
  if (type === 'integer' || type === 'float' || type === 'double') {
    return 'number'
  }
  return type
}

function removePoint(index: number) {
  config.value.pointConfigs?.splice(index, 1)
}

async function fetchDeviceTypes() {
  try {
    const res = await getAllDeviceTypes()
    deviceTypes.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch device types:', error)
  }
}

async function fetchRealDevices() {
  try {
    const res = await getRealDevices()
    realDevices.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch real devices:', error)
  }
}

async function fetchSavedConfigs() {
  try {
    const res = await getSimulatorConfigs()
    savedConfigs.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch saved configs:', error)
  }
}

async function onDeviceTypeChange() {
  if (!config.value.deviceTypeId) {
    config.value.pointConfigs = []
    deviceTypePoints.value = []
    return
  }
  
  try {
    const res = await getDeviceTypePoints(config.value.deviceTypeId)
    const points = res.data || []
    
    deviceTypePoints.value = points
    config.value.pointConfigs = points.map(point => ({
      pointId: point.pointIdentifier,
      pointName: point.pointName,
      dataType: mapDataType(point.dataType),
      unit: point.unit || '',
      pattern: 'random',
      minValue: 0,
      maxValue: 100
    }))
    
    if (points.length > 0) {
      ElMessage.success(`已加载 ${points.length} 个点位配置`)
    }
  } catch (error) {
    ElMessage.error('加载点位配置失败')
    config.value.pointConfigs = []
  }
}

async function onSavedConfigChange() {
  if (!selectedConfigId.value) return
  
  try {
    const res = await loadSimulatorConfig(selectedConfigId.value)
    status.value = res.data
    
    // 回显配置到表单
    if (res.data) {
      config.value.name = res.data.name || ''
      config.value.dataFrequencyMs = res.data.dataFrequencyMs || 1000
      config.value.deviceTypeId = res.data.deviceTypeId
      // 确保每个点位的 dataType 有默认值并进行映射
      config.value.pointConfigs = (res.data.pointConfigs || []).map(p => ({
        ...p,
        dataType: mapDataType(p.dataType)
      }))
      
      // 回显选中的设备ID
      if (res.data.deviceIds && res.data.deviceIds.length > 0) {
        selectedDeviceIds.value = res.data.deviceIds
      } else {
        selectedDeviceIds.value = []
      }
      
      // 如果有设备类型，加载点位信息
      if (res.data.deviceTypeId) {
        try {
          const pointsRes = await getDeviceTypePoints(res.data.deviceTypeId)
          deviceTypePoints.value = pointsRes.data || []
        } catch (error) {
          console.error('Failed to load device type points:', error)
        }
      }
    }
    
    ElMessage.success('配置已加载')
  } catch (error) {
    ElMessage.error('加载配置失败')
  }
}

async function deleteSavedConfig() {
  if (!selectedConfigId.value) return
  
  try {
    await deleteSimulatorConfig(selectedConfigId.value)
    ElMessage.success('配置已删除')
    selectedConfigId.value = null
    await fetchSavedConfigs()
  } catch (error) {
    ElMessage.error('删除配置失败')
  }
}

async function fetchStatus() {
  try {
    const res = await getSimulatorStatus()
    status.value = res.data
  } catch (error) {
    console.error('Failed to fetch status:', error)
  }
}

async function applyConfig() {
  loading.value = true
  try {
    config.value.deviceIds = selectedDeviceIds.value
    config.value.deviceCount = computedDeviceCount.value
    await configureSimulator(config.value)
    ElMessage.success('配置已应用')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('应用配置失败')
  } finally {
    loading.value = false
  }
}

async function saveConfig() {
  saving.value = true
  try {
    config.value.deviceIds = selectedDeviceIds.value
    config.value.deviceCount = computedDeviceCount.value
    // 如果当前有选中的配置，则更新该配置
    if (selectedConfigId.value) {
      config.value.configId = selectedConfigId.value
    }
    const res = await saveSimulatorConfig(config.value)
    // 保存成功后更新选中的配置ID
    selectedConfigId.value = res.data
    ElMessage.success('配置保存成功')
    await fetchSavedConfigs()
    await fetchStatus()
  } catch (error) {
    ElMessage.error('配置保存失败')
  } finally {
    saving.value = false
  }
}

async function startSimulator() {
  loading.value = true
  try {
    await startApi()
    ElMessage.success('模拟器已启动')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('启动失败')
  } finally {
    loading.value = false
  }
}

async function stopSimulator() {
  loading.value = true
  try {
    await stopApi()
    ElMessage.success('模拟器已停止')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('停止失败')
  } finally {
    loading.value = false
  }
}

async function pauseSimulator() {
  loading.value = true
  try {
    await pauseApi()
    ElMessage.success('模拟器已暂停')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('暂停失败')
  } finally {
    loading.value = false
  }
}

async function resumeSimulator() {
  loading.value = true
  try {
    await resumeApi()
    ElMessage.success('模拟器已恢复')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('恢复失败')
  } finally {
    loading.value = false
  }
}

async function triggerOffline(deviceId: string) {
  try {
    await triggerDeviceOffline({ deviceId })
    ElMessage.success('设备已离线')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function triggerOnline(deviceId: string) {
  try {
    await triggerDeviceOnline({ deviceId })
    ElMessage.success('设备已上线')
    await fetchStatus()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

async function triggerAlert(deviceId: string) {
  try {
    await triggerAlertApi({ deviceId })
    ElMessage.success('告警已触发')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  fetchStatus()
  fetchDeviceTypes()
  fetchRealDevices()
  fetchSavedConfigs()
  pollingTimer = setInterval(fetchStatus, 5000)
})

onUnmounted(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
  }
})
</script>
