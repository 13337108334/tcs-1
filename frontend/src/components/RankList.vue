<template>
  <div class="rank-list">
    <h2>排行榜</h2>
    
    <div class="rank-tabs">
      <button 
        v-for="tab in rankTabs" 
        :key="tab.value"
        :class="['tab-button', { active: currentRankType === tab.value }]"
        @click="switchRankType(tab.value)"
      >
        {{ tab.label }}
      </button>
    </div>
    
    <div class="rank-content" v-if="loading">
      <div class="loading">加载中...</div>
    </div>
    
    <div class="rank-content" v-else>
      <table class="rank-table">
        <thead>
          <tr>
            <th>排名</th>
            <th>用户</th>
            <th>分数</th>
            <th>长度</th>
            <th>模式</th>
            <th>难度</th>
            <th>时长</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr 
            v-for="(record, index) in currentRankList" 
            :key="record.id"
            :class="{ 'current-user': record.username === currentUsername }"
          >
            <td class="rank-number">{{ index + 1 }}</td>
            <td class="username">{{ record.username }}</td>
            <td class="score">{{ record.score }}</td>
            <td class="length">{{ record.snakeLength }}</td>
            <td class="mode">{{ getGameModeLabel(record.gameMode) }}</td>
            <td class="difficulty">{{ getDifficultyLabel(record.difficulty) }}</td>
            <td class="duration">{{ formatDuration(record.duration) }}</td>
            <td class="date">{{ formatDate(record.createdAt) }}</td>
          </tr>
        </tbody>
      </table>
      
      <div class="no-data" v-if="currentRankList.length === 0">
        <p>暂无排行榜数据</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRankStore } from '../store/rank'
import { useAuthStore } from '../store/auth'

const rankStore = useRankStore()
const authStore = useAuthStore()

// 排行榜标签
const rankTabs = [
  { label: '全球排行榜', value: 'global' },
  { label: '每日排行榜', value: 'daily' },
  { label: '每周排行榜', value: 'weekly' }
]

// 计算属性
const currentRankType = computed(() => rankStore.getCurrentRankType)
const loading = computed(() => rankStore.loading)
const currentUsername = computed(() => authStore.currentUser?.username)

// 当前显示的排行榜数据
const currentRankList = computed(() => {
  switch (currentRankType.value) {
    case 'global':
      return rankStore.getGlobalRank
    case 'daily':
      return rankStore.getDailyRank
    case 'weekly':
      return rankStore.getWeeklyRank
    default:
      return []
  }
})

// 切换排行榜类型
const switchRankType = (type) => {
  rankStore.fetchRankByType(type)
}

// 获取游戏模式标签
const getGameModeLabel = (mode) => {
  const modeMap = {
    'classic': '经典模式',
    'endless': '无尽模式'
  }
  return modeMap[mode] || mode
}

// 获取难度标签
const getDifficultyLabel = (difficulty) => {
  const difficultyMap = {
    'easy': '简单',
    'medium': '中等',
    'hard': '困难'
  }
  return difficultyMap[difficulty] || difficulty
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString()
}

// 格式化时长
const formatDuration = (seconds) => {
  if (!seconds) return '0秒'
  const minutes = Math.floor(seconds / 60)
  const remainingSeconds = seconds % 60
  return `${minutes}分${remainingSeconds}秒`
}

// 组件挂载时获取全球排行榜数据
onMounted(() => {
  rankStore.fetchGlobalRank()
})
</script>

<style scoped>
.rank-list {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  background-color: #333;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
}

.rank-list h2 {
  margin-bottom: 20px;
  color: #4CAF50;
  text-align: center;
}

.rank-tabs {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-bottom: 20px;
}

.tab-button {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.tab-button:hover {
  background-color: #45a049;
}

.tab-button.active {
  background-color: #2E7D32;
  font-weight: bold;
}

.rank-content {
  overflow-x: auto;
}

.loading {
  text-align: center;
  padding: 40px;
  color: #4CAF50;
}

.rank-table {
  width: 100%;
  border-collapse: collapse;
  background-color: #212121;
  border-radius: 10px;
  overflow: hidden;
}

.rank-table th,
.rank-table td {
  padding: 12px;
  text-align: center;
  border-bottom: 1px solid #444;
}

.rank-table th {
  background-color: #4CAF50;
  color: white;
  font-weight: bold;
}

.rank-table tr:hover {
  background-color: #2E2E2E;
}

.rank-table tr.current-user {
  background-color: #33691E;
  font-weight: bold;
}

.rank-number {
  font-weight: bold;
  color: #8BC34A;
}

.username {
  font-weight: bold;
}

.score {
  font-weight: bold;
  color: #F44336;
}

.length {
  color: #4CAF50;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #999;
}
</style>