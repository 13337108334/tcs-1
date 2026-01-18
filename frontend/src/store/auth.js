import { defineStore } from 'pinia'
import { authApi } from '../utils/api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user')) || null,
    token: localStorage.getItem('token') || null,
    loading: false,
    error: null
  }),
  
  getters: {
    isAuthenticated: (state) => !!state.token,
    currentUser: (state) => state.user
  },
  
  actions: {
    // 用户注册
    async register(userData) {
      try {
        this.loading = true
        this.error = null
        
        const response = await authApi.register(userData)
        
        // 保存用户信息和token
        this.user = response.data
        this.token = response.token || null
        
        // 持久化到localStorage
        localStorage.setItem('user', JSON.stringify(this.user))
        if (this.token) {
          localStorage.setItem('token', this.token)
        }
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 用户登录
    async login(loginData) {
      try {
        this.loading = true
        this.error = null
        
        const response = await authApi.login(loginData)
        
        // 保存用户信息和token
        this.user = response.user
        this.token = response.token
        
        // 持久化到localStorage
        localStorage.setItem('user', JSON.stringify(this.user))
        localStorage.setItem('token', this.token)
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 用户登出
    logout() {
      // 清除状态
      this.user = null
      this.token = null
      this.error = null
      
      // 清除localStorage
      localStorage.removeItem('user')
      localStorage.removeItem('token')
    },
    
    // 清除错误
    clearError() {
      this.error = null
    }
  }
})