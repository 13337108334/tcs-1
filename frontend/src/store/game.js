import { defineStore } from 'pinia'
import { gameApi } from '../utils/api'

export const useGameStore = defineStore('game', {
  state: () => ({
    currentScore: 0,
    currentLength: 0,
    currentDuration: 0,
    gameMode: 'classic',
    difficulty: 'medium',
    gameHistory: [],
    highestScore: null,
    loading: false,
    error: null
  }),
  
  getters: {
    getGameMode: (state) => state.gameMode,
    getDifficulty: (state) => state.difficulty,
    getCurrentScore: (state) => state.currentScore,
    getGameHistory: (state) => state.gameHistory,
    getHighestScore: (state) => state.highestScore
  },
  
  actions: {
    // 更新当前游戏状态
    updateGameState(score, length, duration) {
      this.currentScore = score
      this.currentLength = length
      this.currentDuration = duration
    },
    
    // 更新游戏设置
    updateGameSettings(mode, diff) {
      this.gameMode = mode
      this.difficulty = diff
    },
    
    // 保存游戏记录
    async saveGameRecord(recordData) {
      try {
        this.loading = true
        this.error = null
        
        const response = await gameApi.saveRecord(recordData)
        
        // 添加到游戏历史
        this.gameHistory.unshift(response)
        
        // 更新最高分
        if (!this.highestScore || response.score > this.highestScore.score) {
          this.highestScore = response
        }
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取用户游戏记录
    async fetchGameHistory(userId, limit = 10) {
      try {
        this.loading = true
        this.error = null
        
        const response = await gameApi.getHistory(userId, limit)
        this.gameHistory = response
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取用户最高分
    async fetchHighestScore(userId) {
      try {
        this.loading = true
        this.error = null
        
        const response = await gameApi.getHighestScore(userId)
        this.highestScore = response
        
        return response
      } catch (error) {
        this.error = error.response?.data?.message || error.message
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 清除错误
    clearError() {
      this.error = null
    }
  }
})