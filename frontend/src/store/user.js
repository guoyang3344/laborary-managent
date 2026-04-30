import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const token = ref(localStorage.getItem('token') || '')

  const login = async (loginForm) => {
    const res = await loginApi(loginForm)
    if (res.code === 200) {
      userInfo.value = res.data
      token.value = 'token_' + res.data.id
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      localStorage.setItem('token', token.value)
      return true
    } else {
      throw new Error(res.message)
    }
  }

  const logout = () => {
    userInfo.value = null
    token.value = ''
    localStorage.removeItem('userInfo')
    localStorage.removeItem('token')
  }

  return {
    userInfo,
    token,
    login,
    logout
  }
})
