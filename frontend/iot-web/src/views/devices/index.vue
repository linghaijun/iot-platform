<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center space-x-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索设备..."
          class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white placeholder-iot-muted focus:outline-none focus:border-iot-primary"
          @keyup.enter="handleSearch"
        />
        <select
          v-model="statusFilter"
          class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white focus:outline-none focus:border-iot-primary"
          @change="handleSearch"
        >
          <option value="">全部状态</option>
          <option value="Online">在线</option>
          <option value="Offline">离线</option>
          <option value="Disabled">禁用</option>
        </select>
        <select
          v-model="groupFilter"
          class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white focus:outline-none focus:border-iot-primary"
          @change="handleSearch"
        >
          <option value="">全部分组</option>
          <option v-for="group in groups" :key="group.id" :value="group.id">{{ group.groupName }}</option>
        </select>
        <button @click="handleSearch" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg hover:bg-iot-primary/30">
          搜索
        </button>
      </div>
      <button @click="openAddModal" class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90">
        + 添加设备
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-8">
      <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-iot-primary"></div>
    </div>

    <div v-else-if="error" class="text-center py-8">
      <p class="text-iot-danger mb-4">{{ error }}</p>
      <button @click="fetchDevices" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg">
        重试
      </button>
    </div>

    <div v-else class="glass-card overflow-hidden">
      <table class="w-full">
        <thead class="bg-iot-dark/50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase tracking-wider">设备名称</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase tracking-wider">设备编码</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase tracking-wider">设备类型</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase tracking-wider">状态</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase tracking-wider">最后在线</th>
            <th class="px-6 py-3 text-right text-xs font-medium text-iot-muted uppercase tracking-wider">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-iot-border">
          <tr v-for="device in devices" :key="device.id" class="hover:bg-iot-dark/30">
            <td class="px-6 py-4 whitespace-nowrap">
              <div class="flex items-center">
                <div class="w-10 h-10 rounded-lg bg-iot-primary/20 flex items-center justify-center mr-3">
                  <svg class="w-5 h-5 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
                  </svg>
                </div>
                <span class="text-white font-medium">{{ device.deviceName }}</span>
              </div>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ device.deviceCode }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ getTypeName(device.deviceTypeId) }}</td>
            <td class="px-6 py-4 whitespace-nowrap">
              <span class="px-2 py-1 text-xs rounded-full" :class="getStatusClass(device.status)">
                {{ getStatusText(device.status) }}
              </span>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ formatTime(device.lastSeenTime) }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-right">
              <button @click="viewDetail(device)" class="text-iot-primary hover:text-iot-primary/80 mr-3">详情</button>
              <button @click="openEditModal(device)" class="text-iot-muted hover:text-white mr-3">编辑</button>
              <button @click="handleDelete(device)" class="text-iot-danger hover:text-iot-danger/80">删除</button>
            </td>
          </tr>
          <tr v-if="devices.length === 0">
            <td colspan="6" class="px-6 py-8 text-center text-iot-muted">暂无数据</td>
          </tr>
        </tbody>
      </table>

      <div v-if="total > 0" class="px-6 py-4 flex items-center justify-between border-t border-iot-border">
        <div class="text-sm text-iot-muted">
          共 {{ total }} 条记录
        </div>
        <div class="flex items-center space-x-2">
          <button 
            @click="handlePageChange(pageNum - 1)" 
            :disabled="pageNum === 1"
            class="px-3 py-1 rounded bg-iot-dark text-iot-muted disabled:opacity-50"
          >
            上一页
          </button>
          <span class="text-iot-muted">{{ pageNum }} / {{ totalPages }}</span>
          <button 
            @click="handlePageChange(pageNum + 1)" 
            :disabled="pageNum >= totalPages"
            class="px-3 py-1 rounded bg-iot-dark text-iot-muted disabled:opacity-50"
          >
            下一页
          </button>
        </div>
      </div>
    </div>

    <div v-if="showModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="glass-card p-6 w-full max-w-md">
        <h3 class="text-lg font-medium text-white mb-4">{{ editingDevice ? '编辑设备' : '添加设备' }}</h3>
        <form @submit.prevent="handleSubmit" class="space-y-4">
          <div>
            <label class="block text-sm text-iot-muted mb-2">设备名称 <span class="text-iot-danger">*</span></label>
            <input v-model="form.deviceName" type="text" required class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入设备名称" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">设备编码 <span class="text-iot-danger">*</span></label>
            <input v-model="form.deviceCode" type="text" required :disabled="!!editingDevice" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white disabled:opacity-50" placeholder="请输入设备编码" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">序列号</label>
            <input v-model="form.serialNumber" type="text" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入序列号" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">设备类型 <span class="text-iot-danger">*</span></label>
            <select v-model="form.deviceTypeId" required class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white">
              <option value="">请选择设备类型</option>
              <option v-for="type in types" :key="type.id" :value="type.id">{{ type.typeName }}</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">所属分组</label>
            <select v-model="form.groupId" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white">
              <option value="">请选择分组</option>
              <option v-for="group in groups" :key="group.id" :value="group.id">{{ group.groupName }}</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">描述</label>
            <textarea v-model="form.description" rows="3" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入描述"></textarea>
          </div>
          <div class="flex justify-end space-x-3">
            <button @click="closeModal" type="button" class="px-4 py-2 text-iot-muted hover:text-white">取消</button>
            <button type="submit" :disabled="submitting" class="px-4 py-2 iot-gradient text-white rounded-lg disabled:opacity-50">
              {{ submitting ? '保存中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
      <div class="glass-card p-6 w-full max-w-sm">
        <h3 class="text-lg font-medium text-white mb-4">确认删除</h3>
        <p class="text-iot-muted mb-6">确定要删除设备 "{{ deletingDevice?.deviceName }}" 吗？此操作不可恢复。</p>
        <div class="flex justify-end space-x-3">
          <button @click="showDeleteConfirm = false" class="px-4 py-2 text-iot-muted hover:text-white">取消</button>
          <button @click="confirmDelete" :disabled="deleting" class="px-4 py-2 bg-iot-danger text-white rounded-lg disabled:opacity-50">
            {{ deleting ? '删除中...' : '确认删除' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  getDeviceList, 
  createDevice, 
  updateDevice, 
  deleteDevice,
  getAllDeviceTypes,
  getDeviceGroupTree,
  type Device,
  type DeviceType,
  type DeviceGroup
} from '@/api/device'

const router = useRouter()

const loading = ref(false)
const error = ref('')
const devices = ref<Device[]>([])
const types = ref<DeviceType[]>([])
const groups = ref<DeviceGroup[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchQuery = ref('')
const statusFilter = ref('')
const groupFilter = ref<number | undefined>()

const showModal = ref(false)
const editingDevice = ref<Device | null>(null)
const submitting = ref(false)

const showDeleteConfirm = ref(false)
const deletingDevice = ref<Device | null>(null)
const deleting = ref(false)

const form = reactive({
  deviceName: '',
  deviceCode: '',
  serialNumber: '',
  deviceTypeId: undefined as number | undefined,
  groupId: undefined as number | undefined,
  description: ''
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const fetchDevices = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await getDeviceList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      deviceName: searchQuery.value || undefined,
      status: statusFilter.value || undefined,
      groupId: groupFilter.value
    })
    devices.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e: any) {
    error.value = e.response?.data?.message || '加载失败'
    if (e.response?.status === 401) {
      router.push('/login')
    }
  } finally {
    loading.value = false
  }
}

const fetchTypes = async () => {
  try {
    const res = await getAllDeviceTypes()
    types.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch types:', e)
  }
}

const fetchGroups = async () => {
  try {
    const res = await getDeviceGroupTree()
    groups.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch groups:', e)
  }
}

const handleSearch = () => {
  pageNum.value = 1
  fetchDevices()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  fetchDevices()
}

const openAddModal = () => {
  editingDevice.value = null
  form.deviceName = ''
  form.deviceCode = ''
  form.serialNumber = ''
  form.deviceTypeId = undefined
  form.groupId = undefined
  form.description = ''
  showModal.value = true
}

const openEditModal = (device: Device) => {
  editingDevice.value = device
  form.deviceName = device.deviceName
  form.deviceCode = device.deviceCode
  form.serialNumber = device.serialNumber || ''
  form.deviceTypeId = device.deviceTypeId
  form.groupId = device.groupId
  form.description = device.description || ''
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  editingDevice.value = null
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editingDevice.value) {
      await updateDevice({
        id: editingDevice.value.id,
        deviceName: form.deviceName,
        deviceCode: form.deviceCode,
        serialNumber: form.serialNumber || undefined,
        deviceTypeId: form.deviceTypeId,
        groupId: form.groupId,
        description: form.description || undefined,
        status: editingDevice.value.status
      })
    } else {
      await createDevice({
        deviceName: form.deviceName,
        deviceCode: form.deviceCode,
        serialNumber: form.serialNumber || undefined,
        deviceTypeId: form.deviceTypeId!,
        groupId: form.groupId,
        description: form.description || undefined,
        status: 'Offline'
      })
    }
    closeModal()
    fetchDevices()
  } catch (e: any) {
    alert(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = (device: Device) => {
  deletingDevice.value = device
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (!deletingDevice.value) return
  deleting.value = true
  try {
    await deleteDevice(deletingDevice.value.id)
    showDeleteConfirm.value = false
    deletingDevice.value = null
    fetchDevices()
  } catch (e: any) {
    alert(e.response?.data?.message || '删除失败')
  } finally {
    deleting.value = false
  }
}

const viewDetail = (device: Device) => {
  router.push(`/devices/${device.id}`)
}

const getTypeName = (typeId?: number) => {
  if (!typeId) return '-'
  const type = types.value.find(t => t.id === typeId)
  return type?.typeName || '-'
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    'Online': 'bg-iot-success/20 text-iot-success',
    'Offline': 'bg-iot-danger/20 text-iot-danger',
    'Disabled': 'bg-iot-muted/20 text-iot-muted'
  }
  return classes[status] || ''
}

const getStatusText = (status: string) => {
  const texts: Record<string, string> = {
    'Online': '在线',
    'Offline': '离线',
    'Disabled': '禁用'
  }
  return texts[status] || status
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  fetchDevices()
  fetchTypes()
  fetchGroups()
})
</script>
