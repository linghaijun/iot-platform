<template>
  <div class="min-h-screen flex items-center justify-center bg-iot-dark relative overflow-hidden">
    <div class="absolute inset-0">
      <div class="absolute top-1/4 left-1/4 w-96 h-96 bg-iot-primary/10 rounded-full blur-3xl"></div>
      <div class="absolute bottom-1/4 right-1/4 w-96 h-96 bg-iot-secondary/10 rounded-full blur-3xl"></div>
    </div>
    
    <div class="glass-card p-8 w-full max-w-md relative z-10">
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl iot-gradient mb-4">
          <svg class="w-8 h-8 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 3v2m6-2v2M9 19v2m6-2v2M5 9H3m2 6H3m18-6h-2m2 6h-2M7 19h10a2 2 0 002-2V7a2 2 0 00-2-2H7a2 2 0 00-2 2v10a2 2 0 002 2zM9 9h6v6H9V9z"></path>
          </svg>
        </div>
        <h1 class="text-2xl font-display font-bold text-white">IoT Platform</h1>
        <p class="text-iot-muted mt-2">物联网管理平台</p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-6">
        <div>
          <label class="block text-sm font-medium text-iot-muted mb-2">用户名</label>
          <input
            v-model="form.username"
            type="text"
            class="w-full px-4 py-3 bg-iot-dark border border-iot-border rounded-lg focus:outline-none focus:border-iot-primary text-white transition-colors"
            placeholder="请输入用户名"
            required
          />
        </div>
        
        <div>
          <label class="block text-sm font-medium text-iot-muted mb-2">密码</label>
          <input
            v-model="form.password"
            type="password"
            class="w-full px-4 py-3 bg-iot-dark border border-iot-border rounded-lg focus:outline-none focus:border-iot-primary text-white transition-colors"
            placeholder="请输入密码"
            required
          />
        </div>

        <div class="flex items-center justify-between">
          <label class="flex items-center">
            <input type="checkbox" class="w-4 h-4 rounded border-iot-border bg-iot-dark text-iot-primary focus:ring-iot-primary" />
            <span class="ml-2 text-sm text-iot-muted">记住我</span>
          </label>
          <a href="#" class="text-sm text-iot-primary hover:underline">忘记密码?</a>
        </div>

        <button
          type="submit"
          :disabled="loading"
          class="w-full py-3 px-4 iot-gradient text-white font-medium rounded-lg hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-iot-primary focus:ring-offset-2 focus:ring-offset-iot-dark transition-all disabled:opacity-50 disabled:cursor-not-allowed"
        >
          <span v-if="loading" class="inline-flex items-center">
            <svg class="animate-spin -ml-1 mr-2 h-4 w-4 text-white" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            登录中...
          </span>
          <span v-else>登 录</span>
        </button>
      </form>

      <div class="mt-6 text-center">
        <p class="text-sm text-iot-muted">
          默认账号: <span class="text-iot-primary">admin</span> / <span class="text-iot-primary">admin123</span>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  loading.value = true
  try {
    await userStore.login(form.username, form.password)
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>
