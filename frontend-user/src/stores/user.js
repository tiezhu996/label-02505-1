import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi, logout as logoutApi } from '../api/auth'
import router from '../router'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || '{}'))

  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value.username || '')
  const nickname = computed(() => userInfo.value.nickname || userInfo.value.username || '')
  const roles = computed(() => userInfo.value.roles || [])
  const permissions = computed(() => userInfo.value.permissions || [])

  // 是否有指定角色
  const hasRole = (role) => {
    return roles.value.includes(role)
  }

  // 是否有指定权限
  const hasPermission = (permission) => {
    return permissions.value.includes(permission)
  }

  // 登录
  const login = async (username, password) => {
    try {
      const res = await loginApi({ username, password })
      token.value = res.data.token
      userInfo.value = res.data.user
      
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.user))
      
      return res
    } catch (error) {
      throw error
    }
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfoApi()
      userInfo.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
      return res.data
    } catch (error) {
      throw error
    }
  }

  // 登出
  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      // 忽略登出错误
    } finally {
      token.value = ''
      userInfo.value = {}
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    username,
    nickname,
    roles,
    permissions,
    hasRole,
    hasPermission,
    login,
    fetchUserInfo,
    logout
  }
})
