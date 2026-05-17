import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getCurrentUser } from '@/api/auth'
import { setToken, removeToken, getToken } from '@/utils/storage'
import type { LoginForm } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getToken())
  const username = ref<string | null>(localStorage.getItem('username'))
  const avatar = ref<string | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  /** 登录 */
  async function login(form: LoginForm): Promise<void> {
    const res = await loginApi(form)
    const data = res.data.data
    token.value = data.token
    username.value = data.username
    avatar.value = data.avatar
    setToken(data.token)
    localStorage.setItem('username', data.username)
    if (data.avatar) {
      localStorage.setItem('avatar', data.avatar)
    }
  }

  /** 退出登录 */
  function logout(): void {
    token.value = null
    username.value = null
    avatar.value = null
    removeToken()
    localStorage.removeItem('username')
    localStorage.removeItem('avatar')
  }

  /** 从 localStorage 初始化 */
  function initialize(): void {
    const savedToken = getToken()
    const savedUsername = localStorage.getItem('username')
    const savedAvatar = localStorage.getItem('avatar')
    if (savedToken) {
      token.value = savedToken
      username.value = savedUsername
      avatar.value = savedAvatar
    }
  }

  /** 获取当前用户信息 */
  async function fetchCurrentUser(): Promise<void> {
    try {
      const res = await getCurrentUser()
      const data = res.data.data
      username.value = data.username
      avatar.value = data.avatar
    } catch (err) {
      console.error('获取用户信息失败:', err)
    }
  }

  return {
    token,
    username,
    avatar,
    isLoggedIn,
    login,
    logout,
    initialize,
    fetchCurrentUser,
  }
})
