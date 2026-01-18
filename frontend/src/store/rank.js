import { defineStore } from 'pinia'
import { rankApi } from '../utils/api'

export const useRankStore = defineStore('rank', {
  state: () => ({
    globalRank: [],
    dailyRank: [],
    weeklyRank: [],
    currentRankType: 'global',
    loading: false,
    error: null
  }),
  
  getters: {
    getGlobalRank: (state) => state.globalRank,
    getDailyRank: (state) => state.dailyRank,
    getWeeklyRank: (state) => state.weeklyRank,
    getCurrentRankType: (state) => state.currentRankType
  },
  
  actions: {
    // 获取全球排行榜
    async fetchGlobalRank(limit = 20) {
      try {
        this.loading = true
        this.error = null
        
        const response = await rankApi.getRank('global', limit)
        this.globalRank = response
        this.currentRankType = 'global'
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取每日排行榜
    async fetchDailyRank(limit = 20) {
      try {
        this.loading = true
        this.error = null
        
        const response = await rankApi.getRank('daily', limit)
        this.dailyRank = response
        this.currentRankType = 'daily'
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取每周排行榜
    async fetchWeeklyRank(limit = 20) {
      try {
        this.loading = true
        this.error = null
        
        const response = await rankApi.getRank('weekly', limit)
        this.weeklyRank = response
        this.currentRankType = 'weekly'
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 根据类型获取排行榜
    async fetchRankByType(type = 'global', limit = 20) {
      switch (type) {
        case 'global':
          return this.fetchGlobalRank(limit)
        case 'daily':
          return this.fetchDailyRank(limit)
        case 'weekly':
          return this.fetchWeeklyRank(limit)
        default:
          throw new Error('无效的排行榜类型')
      }
    },
    
    // 清除错误
    clearError() {
      this.error = null
    }
  }
})