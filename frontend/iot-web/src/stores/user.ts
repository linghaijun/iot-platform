import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, logout as apiLogout, getUserInfo } from '@/api/auth'
import router from '@/router'

interface UserInfo {
  id: number
  username: string
  nickname: string
  email: string
  avatar: string
  role: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)
  const roles = ref<string[]>([])

  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string) {
    const res = await apiLogin({ username, password })
    token.value = res.data.accessToken
    localStorage.setItem('token', res.data.accessToken)
    await getUser()
    router.push('/')
  }

  async function getUser() {
    if (!token.value) return
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      roles.value = [res.data.role]
    } catch (error) {
      logout()
    }
  }

  function logout() {
    apiLogout()
    token.value = ''
    userInfo.value = null
    roles.value = []
    localStorage.removeItem('token')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    roles,
    isLoggedIn,
    login,
    getUser,
    logout
  }
})
