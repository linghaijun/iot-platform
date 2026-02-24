<template>
  <div class="space-y-6">
    <!-- 配置列表 - 每个配置独立控制 -->
    <div class="glass-card p-6">
      <div class="flex items-center justify-between mb-6">
        <h3 class="text-lg font-medium text-white">模拟器配置列表</h3>
        <button 
          @click="showCreateDialog = true"
          class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90 text-sm"
        >
          新建配置
        </button>
      </div>
      
      <div class="space-y-4">
        <div 
          v-for="cfg in configStatuses" 
          :key="cfg.configId"
          class="bg-iot-dark rounded-lg p-4 border border-iot-border"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center space-x-4">
              <div>
                <h4 class="text-white font-medium">{{ cfg.name }}</h4>
                <div class="flex items-center space-x-4 text-sm text-iot-muted mt-1">
                  <span>{{ cfg.deviceCount }} 设备</span>
                  <span>{{ cfg.dataFrequencyMs }}ms 频率</span>
                  <span 
                    class="px-2 py-0.5 rounded-full text-xs"
                    :class="getStatusClass(cfg.status)"
                  >
                    {{ getStatusText(cfg.status) }}
                  </span>
                </div>
              </div>
            </div>
            
            <div class="flex items-center space-x-2">
              <!-- 启动/停止按钮 -->
              <button 
                v-if="cfg.status !== 'RUNNING'"
                @click="startSimulator(cfg.configId!)"
                :disabled="loading"
                class="px-3 py-1.5 bg-green-600/20 text-green-400 rounded hover:bg-green-600/30 text-sm disabled:opacity-50"
              >
                启动
              </button>
              <button 
                v-else
                @click="stopSimulator(cfg.configId!)"
                :disabled="loading"
                class="px-3 py-1.5 bg-red-600/20 text-red-400 rounded hover:bg-red-600/30 text-sm disabled:opacity-50"
              >
                停止
              </button>
              
              <!-- 暂停/恢复按钮 -->
              <button 
                v-if="cfg.status === 'RUNNING'"
                @click="pauseSimulator(cfg.configId!)"
                :disabled="loading"
                class="px-3 py-1.5 bg-yellow-600/20 text-yellow-400 rounded hover:bg-yellow-600/30 text-sm disabled:opacity-50"
              >
                暂停
              </button>
              <button 
                v-if="cfg.status === 'PAUSED'"
                @click="resumeSimulator(cfg.configId!)"
                :disabled="loading"
                class="px-3 py-1.5 bg-blue-600/20 text-blue-400 rounded hover:bg-blue-600/30 text-sm disabled:opacity-50"
              >
                恢复
              </button>
              
              <!-- 编辑按钮 -->
              <button 
                @click="editConfig(cfg.configId!)"
                class="px-3 py-1.5 bg-iot-card text-white rounded hover:bg-iot-border text-sm"
              >
                编辑
              </button>
              
              <!-- 删除按钮 -->
              <button 
                @click="deleteConfig(cfg.configId!)"
                class="px-3 py-1.5 bg-red-600/20 text-red-400 rounded hover:bg-red-600/30 text-sm"
              >
                删除
              </button>
              
              <!-- 展开详情 -->
              <button 
                @click="toggleDetails(cfg.configId!)"
                class="px-3 py-1.5 bg-iot-card text-white rounded hover:bg-iot-border text-sm"
              >
                {{ expandedConfigs.has(cfg.configId!) ? '收起' : '详情' }}
              </button>
            </div>
          </div>
          
          <!-- 展开的详情面板 -->
          <div v-if="expandedConfigs.has(cfg.configId!)" class="mt-4 pt-4 border-t border-iot-border">
            <div class="grid grid-cols-4 gap-4 mb-4">
              <div class="bg-iot-card rounded p-3">
                <p class="text-iot-muted text-xs">在线设备</p>
                <p class="text-white text-lg font-medium">{{ cfg.activeDeviceCount || 0 }}</p>
              </div>
              <div class="bg-iot-card rounded p-3">
                <p class="text-iot-muted text-xs">已生成数据点</p>
                <p class="text-white text-lg font-medium">{{ formatNumber(cfg.totalDataPointsGenerated || 0) }}</p>
              </div>
              <div class="bg-iot-card rounded p-3">
                <p class="text-iot-muted text-xs">启动时间</p>
                <p class="text-white text-sm">{{ cfg.startTime ? formatTime(cfg.startTime) : '-' }}</p>
              </div>
              <div class="bg-iot-card rounded p-3">
                <p class="text-iot-muted text-xs">最后数据</p>
                <p class="text-white text-sm">{{ cfg.lastDataTime ? formatTime(cfg.lastDataTime) : '-' }}</p>
              </div>
            </div>
            
            <!-- 设备列表 -->
            <div v-if="cfg.devices && cfg.devices.length > 0">
              <h5 class="text-sm font-medium text-iot-muted mb-2">设备列表</h5>
              <div class="max-h-48 overflow-y-auto space-y-2">
                <div 
                  v-for="device in cfg.devices" 
                  :key="device.deviceId"
                  class="flex items-center space-x-3 bg-iot-card rounded p-2"
                >
                  <span 
                    class="w-2 h-2 rounded-full"
                    :class="device.status === 'ONLINE' ? 'bg-green-500' : device.status === 'ALERT' ? 'bg-yellow-500' : 'bg-red-500'"
                  ></span>
                  <div>
                    <p class="text-white text-sm">{{ device.deviceName }}</p>
                    <p class="text-iot-muted text-xs">{{ device.deviceCode }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="configStatuses.length === 0" class="text-center text-iot-muted py-8">
          暂无配置，点击"新建配置"创建
        </div>
      </div>
    </div>
    
    <!-- 新建/编辑配置对话框 -->
    <div v-if="showCreateDialog" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="bg-iot-dark border border-iot-border rounded-lg p-6 w-full max-w-2xl max-h-[90vh] overflow-y-auto">
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-lg font-medium text-white">{{ editingConfigId ? '编辑配置' : '新建配置' }}</h3>
          <button @click="closeDialog" class="text-iot-muted hover:text-white">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </button>
        </div>
        
        <div class="space-y-4">
          <div>
            <label class="block text-sm text-iot-muted mb-2">模拟器名称</label>
            <input 
              v-model="config.name" 
              type="text" 
              class="w-full px-3 py-2 bg-iot-card border border-iot-border rounded-lg text-white"
              placeholder="输入模拟器名称"
            />
          </div>

          <div>
            <label class="block text-sm text-iot-muted mb-2">设备类型</label>
            <select 
              v-model="config.deviceTypeId"
              @change="onDeviceTypeChange"
              class="w-full px-3 py-2 bg-iot-card border border-iot-border rounded-lg text-white"
            >
              <option :value="undefined">请选择设备类型</option>
              <option v-for="type in deviceTypes" :key="type.id" :value="type.id">
                {{ type.typeName }}
              </option>
            </select>
          </div>
          
          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm text-iot-muted mb-2">设备数量</label>
              <input 
                :value="computedDeviceCount"
                type="number"
                disabled
                class="w-full px-3 py-2 bg-iot-card border border-iot-border rounded-lg text-white disabled:opacity-70"
              />
            </div>
            <div>
              <label class="block text-sm text-iot-muted mb-2">数据频率 (ms)</label>
              <input 
                v-model.number="config.dataFrequencyMs" 
                type="number" 
                min="100" 
                max="60000"
                class="w-full px-3 py-2 bg-iot-card border border-iot-border rounded-lg text-white"
              />
            </div>
          </div>

          <div>
            <label class="block text-sm text-iot-muted mb-2">选择真实设备 (可选)</label>
            <div class="border border-iot-border rounded-lg p-3 bg-iot-card max-h-40 overflow-y-auto">
              <div v-if="filteredRealDevices.length === 0" class="text-iot-muted text-sm text-center py-2">
                {{ config.deviceTypeId ? '该设备类型暂无真实设备' : '暂无真实设备' }}
              </div>
              <div v-else class="space-y-2">
                <label 
                  v-for="device in filteredRealDevices" 
                  :key="device.id"
                  class="flex items-center space-x-2 cursor-pointer hover:bg-iot-dark p-2 rounded"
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
              已选择 {{ selectedDeviceIds.length }} 个真实设备{{ config.deviceTypeId ? ' (已按设备类型过滤)' : '' }}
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
                class="bg-iot-card rounded-lg p-4 relative"
              >
                <button 
                  @click="removePoint(index)"
                  class="absolute top-2 right-2 p-1 text-iot-muted hover:text-red-400"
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
                      class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">数据类型</label>
                    <select 
                      v-model="point.dataType"
                      class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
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
                      class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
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
                      class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                  <div>
                    <label class="block text-xs text-iot-muted mb-1">最大值</label>
                    <input 
                      v-model.number="point.maxValue" 
                      type="number" 
                      class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
                    />
                  </div>
                </div>
                <div v-if="point.pattern === 'constant'" class="mt-3">
                  <label class="block text-xs text-iot-muted mb-1">常量值</label>
                  <input 
                    v-model.number="point.constantValue" 
                    type="number" 
                    class="w-full px-2 py-1 bg-iot-dark border border-iot-border rounded text-white text-sm"
                  />
                </div>
              </div>
              <div class="mt-3 flex items-center space-x-2">
                <select 
                  v-model="selectedPointToAdd"
                  class="flex-1 px-3 py-2 bg-iot-card border border-iot-border rounded-lg text-white text-sm"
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
              @click="closeDialog"
              class="px-6 py-2 bg-iot-card text-white rounded-lg hover:bg-iot-border"
            >
              取消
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
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAllSimulatorStatus,
  saveSimulatorConfig,
  loadSimulatorConfig,
  deleteSimulatorConfig,
  getRealDevices,
  startSimulator as startSimulatorApi,
  stopSimulator as stopSimulatorApi,
  pauseSimulator as pauseSimulatorApi,
  resumeSimulator as resumeSimulatorApi,
  getAllDeviceTypes,
  getDeviceTypePoints,
  type SimulatorStatusResponse,
  type SimulatorConfigRequest,
  type DeviceType,
  type DeviceTypePoint,
  type RealDevice
} from '@/api/simulator'

const loading = ref(false)
const saving = ref(false)
const showCreateDialog = ref(false)
const editingConfigId = ref<number | null>(null)
const deviceTypes = ref<DeviceType[]>([])
const deviceTypePoints = ref<DeviceTypePoint[]>([])
const realDevices = ref<RealDevice[]>([])
const configStatuses = ref<SimulatorStatusResponse[]>([])
const expandedConfigs = ref<Set<number>>(new Set())
const selectedPointToAdd = ref<DeviceTypePoint | null>(null)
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

const filteredRealDevices = computed(() => {
  if (!config.value.deviceTypeId) {
    return realDevices.value
  }
  return realDevices.value.filter(device => device.deviceTypeId === config.value.deviceTypeId)
})

const computedDeviceCount = computed(() => {
  if (selectedDeviceIds.value.length > 0) {
    return selectedDeviceIds.value.length
  }
  return 0
})

function getStatusClass(status: string) {
  switch (status) {
    case 'RUNNING': return 'bg-green-600/20 text-green-400'
    case 'PAUSED': return 'bg-yellow-600/20 text-yellow-400'
    case 'STOPPED': return 'bg-red-600/20 text-red-400'
    default: return 'bg-gray-600/20 text-gray-400'
  }
}

function getStatusText(status: string) {
  switch (status) {
    case 'RUNNING': return '运行中'
    case 'PAUSED': return '已暂停'
    case 'STOPPED': return '已停止'
    default: return '空闲'
  }
}

function formatNumber(num: number): string {
  return num.toLocaleString()
}

function formatTime(time: string): string {
  return new Date(time).toLocaleString('zh-CN')
}

function toggleDetails(configId: number) {
  if (expandedConfigs.value.has(configId)) {
    expandedConfigs.value.delete(configId)
  } else {
    expandedConfigs.value.add(configId)
  }
}

function addSelectedPoint() {
  if (!selectedPointToAdd.value) return
  
  const point = selectedPointToAdd.value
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

async function fetchAllStatuses() {
  try {
    const res = await getAllSimulatorStatus()
    configStatuses.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch statuses:', error)
  }
}

async function onDeviceTypeChange() {
  if (config.value.deviceTypeId) {
    const validDeviceIds = realDevices.value
      .filter(d => d.deviceTypeId === config.value.deviceTypeId)
      .map(d => d.id)
    selectedDeviceIds.value = selectedDeviceIds.value.filter(id => validDeviceIds.includes(id))
  }
  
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

function closeDialog() {
  showCreateDialog.value = false
  editingConfigId.value = null
  config.value = {
    name: '',
    dataFrequencyMs: 1000,
    deviceTypeId: undefined,
    pointConfigs: [],
    deviceIds: []
  }
  selectedDeviceIds.value = []
  deviceTypePoints.value = []
}

async function editConfig(configId: number) {
  try {
    const res = await loadSimulatorConfig(configId)
    
    if (res.data) {
      editingConfigId.value = configId
      config.value.name = res.data.name || ''
      config.value.dataFrequencyMs = res.data.dataFrequencyMs || 1000
      config.value.deviceTypeId = res.data.deviceTypeId
      config.value.pointConfigs = (res.data.pointConfigs || []).map(p => ({
        ...p,
        dataType: mapDataType(p.dataType)
      }))
      
      if (res.data.deviceIds && res.data.deviceIds.length > 0) {
        selectedDeviceIds.value = res.data.deviceIds
      } else {
        selectedDeviceIds.value = []
      }
      
      if (res.data.deviceTypeId) {
        try {
          const pointsRes = await getDeviceTypePoints(res.data.deviceTypeId)
          deviceTypePoints.value = pointsRes.data || []
        } catch (error) {
          console.error('Failed to load device type points:', error)
        }
      }
      
      showCreateDialog.value = true
    }
  } catch (error) {
    ElMessage.error('加载配置失败')
  }
}

async function saveConfig() {
  saving.value = true
  try {
    config.value.deviceIds = selectedDeviceIds.value
    config.value.deviceCount = computedDeviceCount.value
    if (editingConfigId.value) {
      config.value.configId = editingConfigId.value
    }
    await saveSimulatorConfig(config.value)
    ElMessage.success('配置保存成功')
    closeDialog()
    await fetchAllStatuses()
  } catch (error) {
    ElMessage.error('配置保存失败')
  } finally {
    saving.value = false
  }
}

async function deleteConfig(configId: number) {
  try {
    await ElMessageBox.confirm('确定要删除此配置吗？', '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteSimulatorConfig(configId)
    ElMessage.success('配置已删除')
    expandedConfigs.value.delete(configId)
    await fetchAllStatuses()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除配置失败')
    }
  }
}

async function startSimulator(configId: number) {
  loading.value = true
  try {
    await startSimulatorApi(configId)
    ElMessage.success('模拟器已启动')
    await fetchAllStatuses()
  } catch (error) {
    ElMessage.error('启动失败')
  } finally {
    loading.value = false
  }
}

async function stopSimulator(configId: number) {
  loading.value = true
  try {
    await stopSimulatorApi(configId)
    ElMessage.success('模拟器已停止')
    await fetchAllStatuses()
  } catch (error) {
    ElMessage.error('停止失败')
  } finally {
    loading.value = false
  }
}

async function pauseSimulator(configId: number) {
  loading.value = true
  try {
    await pauseSimulatorApi(configId)
    ElMessage.success('模拟器已暂停')
    await fetchAllStatuses()
  } catch (error) {
    ElMessage.error('暂停失败')
  } finally {
    loading.value = false
  }
}

async function resumeSimulator(configId: number) {
  loading.value = true
  try {
    await resumeSimulatorApi(configId)
    ElMessage.success('模拟器已恢复')
    await fetchAllStatuses()
  } catch (error) {
    ElMessage.error('恢复失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAllStatuses()
  fetchDeviceTypes()
  fetchRealDevices()
  pollingTimer = setInterval(fetchAllStatuses, 5000)
})

onUnmounted(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
  }
})
</script>
