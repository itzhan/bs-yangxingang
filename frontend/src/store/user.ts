import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '../api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<any>(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const setToken = (t: string) => {
    token.value = t
    localStorage.setItem('token', t)
  }

  const setUserInfo = (info: any) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const login = async (username: string, password: string) => {
    const res = await api.post('/auth/login', { username, password })
    setToken(res.data.token)
    setUserInfo(res.data.userInfo)
    return res.data
  }

  const register = async (form: any) => {
    const res = await api.post('/auth/register', form)
    return res.data
  }

  const fetchProfile = async () => {
    const res = await api.get('/auth/info')
    setUserInfo(res.data)
    return res.data
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const isLoggedIn = () => !!token.value

  return { token, userInfo, setToken, setUserInfo, login, register, fetchProfile, logout, isLoggedIn }
})
