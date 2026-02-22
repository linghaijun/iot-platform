<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between mb-6">
      <div class="flex items-center space-x-4">
        <input
          v-model="searchQuery"
          type="text"
          placeholder="搜索分组..."
          class="px-4 py-2 bg-iot-card border border-iot-border rounded-lg text-white placeholder-iot-muted focus:outline-none focus:border-iot-primary"
        />
      </div>
      <button @click="openAddModal" class="px-4 py-2 iot-gradient text-white rounded-lg hover:opacity-90">
        + 添加分组
      </button>
    </div>

    <div v-if="loading" class="flex justify-center py-8">
      <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-iot-primary"></div>
    </div>

    <div v-else-if="error" class="text-center py-8">
      <p class="text-iot-danger mb-4">{{ error }}</p>
      <button @click="fetchGroups" class="px-4 py-2 bg-iot-primary/20 text-iot-primary rounded-lg">
        重试
      </button>
    </div>

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div v-for="group in filteredGroups" :key="group.id" class="glass-card p-6">
        <div class="flex items-start justify-between">
          <div class="flex items-center">
            <div class="w-12 h-12 rounded-xl bg-iot-primary/20 flex items-center justify-center mr-4">
              <svg class="w-6 h-6 text-iot-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z"></path>
              </svg>
            </div>
            <div>
              <h3 class="text-lg font-medium text-white">{{ group.groupName }}</h3>
              <p class="text-sm text-iot-muted">{{ group.deviceCount || 0 }} 个设备</p>
            </div>
          </div>
          <div class="relative">
            <button @click="toggleMenu(group.id)" class="text-iot-muted hover:text-white">
              <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 5v.01M12 12v.01M12 19v.01M12 6a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2zm0 7a1 1 0 110-2 1 1 0 010 2z"></path>
              </svg>
            </button>
            <div v-if="activeMenu === group.id" class="absolute right-0 mt-2 w-24 glass-card py-1 z-10">
              <button @click="openEditModal(group)" class="block w-full px-4 py-2 text-left text-sm text-iot-muted hover:text-white">
                编辑
              </button>
              <button @click="handleDelete(group)" class="block w-full px-4 py-2 text-left text-sm text-iot-danger hover:text-iot-danger/80">
                删除
              </button>
            </div>
          </div>
        </div>
        <p class="mt-4 text-sm text-iot-muted">{{ group.description || '暂无描述' }}</p>
        <div class="mt-4 pt-4 border-t border-iot-border flex justify-between">
          <span class="text-xs text-iot-muted">创建于 {{ formatTime(group.createTime) }}</span>
        </div>
      </div>

      <div v-if="filteredGroups.length === 0" class="col-span-3 text-center py-8 text-iot-muted">
        暂无分组数据
      </div>
    </div>

    <div v-if="showModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50" @click.self="closeModal">
      <div class="glass-card p-6 w-full max-w-md">
        <h3 class="text-lg font-medium text-white mb-4">{{ editingGroup ? '编辑分组' : '添加分组' }}</h3>
        <form @submit.prevent="handleSubmit" class="space-y-4">
          <div>
            <label class="block text-sm text-iot-muted mb-2">分组名称 <span class="text-iot-danger">*</span></label>
            <input v-model="form.groupName" type="text" required class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入分组名称" />
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">父分组</label>
            <select v-model="form.parentId" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white">
              <option :value="null">无</option>
              <option v-for="g in availableParentGroups" :key="g.id" :value="g.id">{{ g.groupName }}</option>
            </select>
          </div>
          <div>
            <label class="block text-sm text-iot-muted mb-2">排序号</label>
            <input v-model.number="form.sortOrder" type="number" class="w-full px-4 py-2 bg-iot-dark border border-iot-border rounded-lg text-white" placeholder="请输入排序号" />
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
        <p class="text-iot-muted mb-2">确定要删除分组 "{{ deletingGroup?.groupName }}" 吗？</p>
        <p v-if="deletingGroup?.deviceCount && deletingGroup.deviceCount > 0" class="text-iot-warning mb-4 text-sm">
          该分组下有 {{ deletingGroup.deviceCount }} 个设备，请先移除设备后再删除。
        </p>
        <p v-else class="text-iot-muted mb-4 text-sm">此操作不可恢复。</p>
        <div class="flex justify-end space-x-3">
          <button @click="showDeleteConfirm = false" class="px-4 py-2 text-iot-muted hover:text-white">取消</button>
          <button 
            @click="confirmDelete" 
            :disabled="deleting || (deletingGroup?.deviceCount && deletingGroup.deviceCount > 0)" 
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
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { 
  getDeviceGroupTree, 
  createDeviceGroup, 
  updateDeviceGroup, 
  deleteDeviceGroup,
  type DeviceGroup 
} from '@/api/device'

const router = useRouter()

const loading = ref(false)
const error = ref('')
const groups = ref<DeviceGroup[]>([])
const searchQuery = ref('')

const showModal = ref(false)
const editingGroup = ref<DeviceGroup | null>(null)
const submitting = ref(false)

const showDeleteConfirm = ref(false)
const deletingGroup = ref<DeviceGroup | null>(null)
const deleting = ref(false)

const activeMenu = ref<number | null>(null)

const form = reactive({
  groupName: '',
  parentId: null as number | null,
  sortOrder: 0,
  description: ''
})

const flattenGroups = (items: DeviceGroup[]): DeviceGroup[] => {
  const result: DeviceGroup[] = []
  const flatten = (list: DeviceGroup[]) => {
    for (const item of list) {
      result.push(item)
      if (item.children && item.children.length > 0) {
        flatten(item.children)
      }
    }
  }
  flatten(items)
  return result
}

const filteredGroups = computed(() => {
  const flatList = flattenGroups(groups.value)
  if (!searchQuery.value) return flatList
  return flatList.filter(g => g.groupName.includes(searchQuery.value))
})

const availableParentGroups = computed(() => {
  const flatList = flattenGroups(groups.value)
  if (!editingGroup.value) return flatList
  return flatList.filter(g => g.id !== editingGroup.value?.id)
})

const fetchGroups = async () => {
  loading.value = true
  error.value = ''
  try {
    const res = await getDeviceGroupTree()
    groups.value = res.data || []
  } catch (e: any) {
    error.value = e.response?.data?.message || '加载失败'
    if (e.response?.status === 401) {
      router.push('/login')
    }
  } finally {
    loading.value = false
  }
}

const toggleMenu = (id: number) => {
  activeMenu.value = activeMenu.value === id ? null : id
}

const openAddModal = () => {
  editingGroup.value = null
  form.groupName = ''
  form.parentId = null
  form.sortOrder = 0
  form.description = ''
  showModal.value = true
}

const openEditModal = (group: DeviceGroup) => {
  editingGroup.value = group
  form.groupName = group.groupName
  form.parentId = group.parentId || null
  form.sortOrder = group.sortOrder || 0
  form.description = group.description || ''
  showModal.value = true
  activeMenu.value = null
}

const closeModal = () => {
  showModal.value = false
  editingGroup.value = null
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    if (editingGroup.value) {
      await updateDeviceGroup({
        id: editingGroup.value.id,
        groupName: form.groupName,
        parentId: form.parentId,
        sortOrder: form.sortOrder,
        description: form.description || undefined
      })
    } else {
      await createDeviceGroup({
        groupName: form.groupName,
        parentId: form.parentId,
        sortOrder: form.sortOrder,
        description: form.description || undefined
      })
    }
    closeModal()
    fetchGroups()
  } catch (e: any) {
    alert(e.response?.data?.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

const handleDelete = (group: DeviceGroup) => {
  deletingGroup.value = group
  showDeleteConfirm.value = true
  activeMenu.value = null
}

const confirmDelete = async () => {
  if (!deletingGroup.value) return
  if (deletingGroup.value.deviceCount && deletingGroup.value.deviceCount > 0) {
    alert('该分组下有设备，请先移除设备后再删除')
    return
  }
  deleting.value = true
  try {
    await deleteDeviceGroup(deletingGroup.value.id)
    showDeleteConfirm.value = false
    deletingGroup.value = null
    fetchGroups()
  } catch (e: any) {
    alert(e.response?.data?.message || '删除失败')
  } finally {
    deleting.value = false
  }
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return time.substring(0, 10)
}

const handleClickOutside = (e: MouseEvent) => {
  if (activeMenu.value !== null) {
    activeMenu.value = null
  }
}

onMounted(() => {
  fetchGroups()
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>
