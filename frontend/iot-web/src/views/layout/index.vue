<template>
  <div class="flex h-screen bg-iot-dark">
    <!-- 侧边菜单：添加动态宽度、过渡动画、group 类支持悬停展开 -->
    <aside 
      class="bg-iot-card border-r border-iot-border flex flex-col transition-all duration-300 ease-out group"
      :class="isCollapsed ? 'w-16' : 'w-64'"
    >
      <!-- Logo 区域：收缩状态下仅显示图标 -->
      <div class="h-16 flex items-center border-b border-iot-border transition-all duration-300" :class="isCollapsed ? 'px-4 justify-center' : 'px-6'">
        <div class="inline-flex items-center justify-center w-8 h-8 rounded-lg iot-gradient flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'">
          <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
          </svg>
        </div>
        <!-- 收缩状态下隐藏文字，悬停时显示 -->
        <span 
          class="text-lg font-display font-bold text-white whitespace-nowrap transition-all duration-300"
          :class="isCollapsed ? 'opacity-0 w-0 overflow-hidden group-hover:opacity-100 group-hover:w-auto group-hover:ml-3' : 'opacity-100'"
        >IoT Platform</span>
      </div>

      <!-- 导航菜单：收缩状态下仅显示图标，悬停展开 -->
      <nav class="flex-1 py-4 px-3 space-y-1 overflow-y-auto overflow-x-hidden">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="flex items-center px-3 py-2.5 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-colors"
          :class="isCollapsed ? 'justify-center' : ''"
          active-class="bg-iot-border text-white !hover:bg-iot-border"
        >
          <!-- 图标：直接内联 SVG -->
          <svg v-if="item.icon === 'dashboard'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zM14 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zM14 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z"></path>
          </svg>
          <svg v-else-if="item.icon === 'house3d'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          <svg v-else-if="item.icon === 'devices'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
          </svg>
          <svg v-else-if="item.icon === 'simulator'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 10V3L4 14h7v7l9-11h-7z"></path>
          </svg>
          <svg v-else-if="item.icon === 'alerts'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path>
          </svg>
          <svg v-else-if="item.icon === 'reports'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 17v-2m3 2v-4m3 4v-6m2 10H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
          </svg>
          <svg v-else-if="item.icon === 'settings'" class="w-5 h-5 flex-shrink-0" :class="isCollapsed ? '' : 'mr-3'" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
          </svg>
          <!-- 收缩状态下隐藏文字，悬停时显示 -->
          <span 
            class="text-sm font-medium whitespace-nowrap transition-all duration-300"
            :class="isCollapsed ? 'opacity-0 w-0 overflow-hidden group-hover:opacity-100 group-hover:w-auto group-hover:ml-3' : 'opacity-100'"
          >{{ item.title }}</span>
        </router-link>
      </nav>

      <!-- 用户信息区域：收缩状态下仅显示头像 -->
      <div class="p-4 border-t border-iot-border">
        <div class="flex items-center" :class="isCollapsed ? 'justify-center' : ''">
          <div class="w-8 h-8 rounded-full bg-gradient-to-br from-iot-primary to-iot-secondary flex items-center justify-center text-white text-sm font-medium flex-shrink-0">
            {{ userStore.userInfo?.nickname?.charAt(0) || 'A' }}
          </div>
          <!-- 收缩状态下隐藏用户信息，悬停时显示 -->
          <div 
            class="flex-1 transition-all duration-300"
            :class="isCollapsed ? 'opacity-0 w-0 overflow-hidden group-hover:opacity-100 group-hover:w-auto group-hover:ml-3' : 'ml-3 opacity-100'"
          >
            <p class="text-sm font-medium text-white whitespace-nowrap">{{ userStore.userInfo?.nickname || 'Admin' }}</p>
            <p class="text-xs text-iot-muted whitespace-nowrap">{{ userStore.userInfo?.role || '管理员' }}</p>
          </div>
          <!-- 退出按钮：收缩状态下隐藏，悬停时显示 -->
          <button 
            @click="handleLogout" 
            class="p-2 text-iot-muted hover:text-white transition-all duration-300 flex-shrink-0"
            :class="isCollapsed ? 'opacity-0 w-0 overflow-hidden group-hover:opacity-100 group-hover:w-auto' : ''"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"></path>
            </svg>
          </button>
        </div>
      </div>

      <!-- 切换按钮：双箭头图标，支持键盘访问 -->
      <div class="p-3 border-t border-iot-border">
        <button 
          @click="toggleSidebar"
          @keydown.enter="toggleSidebar"
          @keydown.space.prevent="toggleSidebar"
          tabindex="0"
          class="w-full flex items-center justify-center px-3 py-2 rounded-lg text-iot-muted hover:text-white hover:bg-iot-border transition-all duration-300 focus:outline-none focus:ring-2 focus:ring-iot-primary/50"
          :aria-label="isCollapsed ? '展开侧边菜单' : '收缩侧边菜单'"
        >
          <!-- 收缩时显示 »（可展开），展开时显示 «（可收缩） -->
          <span class="text-lg font-bold">{{ isCollapsed ? '»' : '«' }}</span>
        </button>
      </div>
    </aside>

    <main class="flex-1 flex flex-col overflow-hidden">
      <header class="h-16 bg-iot-card border-b border-iot-border flex items-center justify-between px-6">
        <div class="flex items-center">
          <h1 class="text-lg font-medium text-white">{{ route.meta.title }}</h1>
        </div>
        <div class="flex items-center space-x-4">
          <button class="p-2 text-iot-muted hover:text-white transition-colors relative">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"></path>
            </svg>
            <span class="absolute top-1 right-1 w-2 h-2 bg-iot-danger rounded-full"></span>
          </button>
          <button class="p-2 text-iot-muted hover:text-white transition-colors">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.065 2.572c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.572 1.065c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.065-2.572c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z"></path>
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
            </svg>
          </button>
        </div>
      </header>

      <div class="flex-1 overflow-auto p-6">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, watchEffect, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// localStorage 键名常量
const SIDEBAR_COLLAPSED_KEY = 'iot-sidebar-collapsed'

// 收缩状态：默认展开
const isCollapsed = ref(false)

// 从 localStorage 读取收缩状态（带错误处理）
const loadCollapsedState = (): boolean => {
  try {
    const stored = localStorage.getItem(SIDEBAR_COLLAPSED_KEY)
    return stored === 'true'
  } catch {
    // localStorage 不可用时返回默认值
    return false
  }
}

// 保存收缩状态到 localStorage（带错误处理）
const saveCollapsedState = (collapsed: boolean): void => {
  try {
    localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(collapsed))
  } catch {
    // localStorage 不可用时静默失败
  }
}

// 切换侧边菜单收缩状态
const toggleSidebar = (): void => {
  isCollapsed.value = !isCollapsed.value
}

// 组件挂载时恢复状态
onMounted(() => {
  isCollapsed.value = loadCollapsedState()
})

// 监听状态变化并持久化
watchEffect(() => {
  saveCollapsedState(isCollapsed.value)
})

// 菜单项：使用字符串标识图标类型
const menuItems = [
  { path: '/dashboard', title: '仪表盘', icon: 'dashboard' },
  { path: '/dashboard/house3d', title: '3D房屋监控', icon: 'house3d' },
  { path: '/devices', title: '设备管理', icon: 'devices' },
  { path: '/simulator', title: '数据模拟', icon: 'simulator' },
  { path: '/alerts', title: '告警管理', icon: 'alerts' },
  { path: '/reports', title: '报表管理', icon: 'reports' },
  { path: '/settings', title: '系统设置', icon: 'settings' }
]

const handleLogout = () => {
  userStore.logout()
}
</script>

<style scoped>
/* 支持 prefers-reduced-motion：为需要减少动画的用户禁用过渡效果 */
@media (prefers-reduced-motion: reduce) {
  aside,
  aside * {
    transition: none !important;
  }
}
</style>
