<template>
  <div class="user-center">
    <div class="user-info">
      <h2>用户中心</h2>
      <div class="avatar">
        <img :src="user?.avatar || defaultAvatar" alt="用户头像">
      </div>
      <div class="info">
        <p><strong>用户名:</strong> {{ user?.username || '未登录' }}</p>
        <p><strong>邮箱:</strong> {{ user?.email || '未设置' }}</p>
        <p><strong>注册时间:</strong> {{ formatDate(user?.createdAt) }}</p>
      </div>
      <div class="action-buttons">
        <div v-if="user">
          <button @click="editProfile">编辑资料</button>
          <button @click="logout">退出登录</button>
        </div>
        <div v-else>
          <button @click="login">登录</button>
          <button @click="register">注册</button>
        </div>
      </div>
    </div>

    <div class="game-stats">
      <h3>游戏统计</h3>
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-label">最高分</div>
          <div class="stat-value">{{ highestScore?.score || 0 }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">游戏次数</div>
          <div class="stat-value">{{ gameHistory.length }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">总游戏时长</div>
          <div class="stat-value">{{ formatDuration(totalDuration) }}</div>
        </div>
        <div class="stat-item">
          <div class="stat-label">最长蛇身</div>
          <div class="stat-value">{{ longestSnake || 0 }}</div>
        </div>
      </div>
    </div>

    <div class="game-history">
      <h3>游戏历史记录</h3>
      <div class="history-list" v-if="gameHistory.length > 0">
        <div class="history-item" v-for="record in gameHistory" :key="record.id">
          <div class="record-info">
            <div class="record-score">{{ record.score }}</div>
            <div class="record-details">
              <div>模式: {{ record.gameMode }}</div>
              <div>难度: {{ record.difficulty }}</div>
              <div>长度: {{ record.snakeLength }}</div>
              <div>时长: {{ formatDuration(record.duration) }}</div>
            </div>
          </div>
          <div class="record-date">{{ formatDate(record.createdAt) }}</div>
        </div>
      </div>
      <div class="no-data" v-else>
        <p>暂无游戏记录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '../store/auth'
import { useGameStore } from '../store/game'

const authStore = useAuthStore()
const gameStore = useGameStore()

// 用户信息
const user = computed(() => authStore.currentUser)
const defaultAvatar = 'https://via.placeholder.com/100'

// 游戏数据
const gameHistory = computed(() => gameStore.getGameHistory)
const highestScore = computed(() => gameStore.getHighestScore)

// 计算总游戏时长
const totalDuration = computed(() => {
  return gameHistory.value.reduce((total, record) => total + (record.duration || 0), 0)
})

// 计算最长蛇身
const longestSnake = computed(() => {
  return Math.max(...gameHistory.value.map(record => record.snakeLength || 0), 0)
})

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

// 编辑资料
const editProfile = () => {
  // 这里可以添加编辑资料的逻辑
  alert('编辑资料功能开发中...')
}

// 退出登录
const logout = () => {
  authStore.logout()
  alert('已退出登录')
}

// 登录
const login = () => {
  // 这里可以添加跳转到登录页面的逻辑
  alert('登录功能开发中...')
}

// 注册
const register = () => {
  // 这里可以添加跳转到注册页面的逻辑
  alert('注册功能开发中...')
}

// 组件挂载时获取用户游戏数据
onMounted(() => {
  if (user.value) {
    // 假设user.id是用户ID
    gameStore.fetchGameHistory(user.value.id)
    gameStore.fetchHighestScore(user.value.id)
  }
})
</script>

<style scoped>
.user-center {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: #333;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background-color: #212121;
  border-radius: 10px;
}

.user-info h2 {
  margin-bottom: 20px;
  color: #4CAF50;
}

.avatar {
  margin-bottom: 20px;
}

.avatar img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 3px solid #4CAF50;
}

.info {
  margin-bottom: 20px;
  text-align: center;
}

.info p {
  margin: 5px 0;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.action-buttons button {
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.action-buttons button:hover {
  background-color: #45a049;
}

.game-stats {
  margin-bottom: 30px;
}

.game-stats h3 {
  margin-bottom: 20px;
  color: #4CAF50;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background-color: #212121;
  border-radius: 10px;
}

.stat-label {
  font-weight: bold;
  margin-bottom: 10px;
  color: #8BC34A;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: bold;
}

.game-history {
  margin-bottom: 30px;
}

.game-history h3 {
  margin-bottom: 20px;
  color: #4CAF50;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #212121;
  border-radius: 10px;
  transition: transform 0.3s;
}

.history-item:hover {
  transform: translateX(5px);
}

.record-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.record-score {
  font-size: 1.5rem;
  font-weight: bold;
  color: #F44336;
  min-width: 80px;
}

.record-details {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.record-date {
  color: #999;
  font-size: 0.9rem;
}

.no-data {
  text-align: center;
  padding: 40px;
  color: #999;
}
</style>