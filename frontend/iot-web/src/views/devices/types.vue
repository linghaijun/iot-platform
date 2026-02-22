<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center space-x-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索设备类型..."
          class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white placeholder-iot-muted focus:outline-none focus:border-iot-primary"
          @keyup.enter="handleSearch"
        />
        <button @click="handleSearch" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg hover:bg-iot-primary/30">
          搜索
        </button>
      </div>
      <button @click="openAddModal" class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90">
        + 添加设备类型
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-8">
      <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-iot-primary"></div>
    </div>

    <div v-else-if="error" class="text-center py-8">
      <p class="text-iot-danger mb-4">{{ error }}</p>
      <button @click="fetchTypes" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg">
        重试
      </button>
    </div>

    <div v-else class="glass-card overflow-hidden">
      <table class="w-full">
        <thead class="bg-iot-dark/50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">类型名称</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">类型编码</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">制造商</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">型号</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">设备数</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-iot-muted uppercase">创建时间</th>
            <th class="px-6 py-3 text-right text-xs font-medium text-iot-muted uppercase">操作</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-iot-border">
          <tr v-for="type in types" :key="type.id" class="hover:bg-iot-dark/30">
            <td class="px-6 py-4 whitespace-nowrap">
              <div class="flex items-center">
                <div class="w-10 h-10 rounded-lg bg-iot-secondary/20 flex items-center justify-center mr-3">
                  <svg class="w-5 h-5 text-iot-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 10h16M4 14h16M4 18h16"></path>
                  </svg>
                </div>
                <span class="text-white font-medium">{{ type.typeName }}</span>
              </div>
            </td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted font-mono">{{ type.typeCode }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ type.manufacturer || '-' }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ type.model || '-' }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ type.deviceCount || 0 }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-iot-muted">{{ formatTime(type.createTime) }}</td>
            <td class="px-6 py-4 whitespace-nowrap text-right">
              <button @click="openEditModal(type)" class="text-iot-primary hover:text-iot-primary/80 mr-3">编辑</button>
              <button @click="handleDelete(type)" class="text-iot-danger hover:text-iot-danger/80">删除</button>
            </td>
          </tr>
          <tr v-if="types.length === 0">
            <td colspan="7" class="px-6 py-8 text-center text-iot-muted">暂无数据</td>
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

    <div v-if="showModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50" @click.self="closeModal">
      <div class="glass-card p-6 w-full max-w-md">
        <h3 class="text-lg font-medium text-white mb-4">{{ editingType ? '编辑设备类型' : '添加设备类型' }}</h3>
        <form @submit.prevent="handleSubmit" class="space-y-4">
          <div>
            <label class="block text-sm text-iot-muted mb-2">类型名称 <span class="text-iot-danger">*</span></label>
            <input v-model="form.typeName" type="text" required class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入类型名称" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">类型编码 <span class="text-iot-danger">*</span></label>
            <input v-model="form.typeCode" type="text" required :disabled="!!editingType" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white disabled:opacity-50" placeholder="请输入类型编码（字母数字下划线）" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">制造商</label>
            <input v-model="form.manufacturer" type="text" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入制造商" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">型号</label>
            <input v-model="form.model" type="text" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入型号" />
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
        <p class="text-iot-muted mb-2">确定要删除设备类型 "{{ deletingType?.typeName }}" 吗？</p>
        <p v-if="deletingType?.deviceCount && deletingType.deviceCount > 0" class="text-iot-warning mb-4 text-sm">
          该类型下有 {{ deletingType.deviceCount }} 个设备，请先删除设备或修改设备类型后再删除。
        </p>
        <p v-else class="text-iot-muted mb-4 text-sm">此操作不可恢复。</p>
        <div class="flex justify-end space-x-3">
          <button @click="showDeleteConfirm = false" class="px-4 py-2 text-iot-muted hover:text-white">取消</button>
          <button 
            @click="confirmDelete" 
            :disabled="deleting || (deletingType?.deviceCount && deletingType.deviceCount > 0)" 
            class="px-4 py-2 bg-iot-danger text-white rounded-lg disabled:opacity-50"
          >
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
  getDeviceTypeList, 
  createDeviceType, 
  updateDeviceType, 
  deleteDeviceType,
  type DeviceType 
} from '@/api/device'

const router = useRouter()

const loading = ref(false)
const error = ref('')
const types = ref<DeviceType[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchQuery = ref('')

const showModal = ref(false)
const editingType = ref<DeviceType | null>(null)
const submitting = ref(false)

const showDeleteConfirm = ref(false)
const deletingType = ref<DeviceType | null>(null)
const deleting = ref(false)

const form = reactive({
  typeName: '',
  typeCode: '',
  manufacturer: '',
  model: '',
  description: ''
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

const fetchTypes = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await getDeviceTypeList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      typeName: searchQuery.value || undefined,
      typeCode: searchQuery.value || undefined
    })
    types.value = res.data.records || []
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

const handleSearch = () => {
  pageNum.value = 1
  fetchTypes()
}

const handlePageChange = (page: number) => {
  pageNum.value = page
  fetchTypes()
}

const openAddModal = () => {
  editingType.value = null
  form.typeName = ''
  form.typeCode = ''
  form.manufacturer = ''
  form.model = ''
  form.description = ''
  showModal.value = true
}

const openEditModal = (type: DeviceType) => {
  editingType.value = type
  form.typeName = type.typeName
  form.typeCode = type.typeCode
  form.manufacturer = type.manufacturer || ''
  form.model = type.model || ''
  form.description = type.description || ''
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  editingType.value = null
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editingType.value) {
      await updateDeviceType({
        id: editingType.value.id,
        typeName: form.typeName,
        typeCode: form.typeCode,
        manufacturer: form.manufacturer || undefined,
        model: form.model || undefined,
        description: form.description || undefined
      })
    } else {
      await createDeviceType({
        typeName: form.typeName,
        typeCode: form.typeCode,
        manufacturer: form.manufacturer || undefined,
        model: form.model || undefined,
        description: form.description || undefined
      })
    }
    closeModal()
    fetchTypes()
  } catch (e: any) {
    alert(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = (type: DeviceType) => {
  deletingType.value = type
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (!deletingType.value) return
  if (deletingType.value.deviceCount && deletingType.value.deviceCount > 0) {
    alert('该类型下有设备，请先删除设备或修改设备类型后再删除')
    return
  }
  deleting.value = true
  try {
    await deleteDeviceType(deletingType.value.id)
    showDeleteConfirm.value = false
    deletingType.value = null
    fetchTypes()
  } catch (e: any) {
    alert(e.response?.data?.message || '删除失败')
  } finally {
    deleting.value = false
  }
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  fetchTypes()
})
</script>
