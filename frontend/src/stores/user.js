import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getToken, setToken, clearAuth, getUser, setUser } from '@/utils/auth'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(getUser())

  // 登录
  async function login(loginForm) {
    const data = await loginApi(loginForm)
    token.value = data.token
    userInfo.value = data
    setToken(data.token)
    setUser(data)
    return data
  }

  // 获取用户信息
  async function fetchUserInfo() {
    const data = await getUserInfoApi()
    userInfo.value = data
    setUser(data)
    return data
  }

  // 退出登录
  function logout() {
    token.value = null
    userInfo.value = null
    clearAuth()
  }

  return { token, userInfo, login, fetchUserInfo, logout }
})
