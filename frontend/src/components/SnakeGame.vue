<template>
  <div class="game-container">
    <div class="game-info">
      <div class="score">分数: {{ score }}</div>
      <div class="length">长度: {{ snake.length }}</div>
    </div>
    <div class="game-area">
      <canvas ref="gameCanvas" :width="canvasWidth" :height="canvasHeight"></canvas>
    </div>
    <div class="game-controls">
      <button @click="startGame" :disabled="gameStarted">开始游戏</button>
      <button @click="pauseGame" :disabled="!gameStarted || gamePaused">暂停</button>
      <button @click="resumeGame" :disabled="!gameStarted || !gamePaused">继续</button>
      <button @click="resetGame">重新开始</button>
    </div>
    <div class="game-settings">
      <label>难度: </label>
      <select v-model="difficulty">
        <option value="easy">简单</option>
        <option value="medium">中等</option>
        <option value="hard">困难</option>
      </select>
      <label>游戏模式: </label>
      <select v-model="gameMode">
        <option value="classic">经典模式</option>
        <option value="endless">无尽模式</option>
      </select>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useGameStore } from '../store/game'
import { useAuthStore } from '../store/auth'

const gameStore = useGameStore()
const authStore = useAuthStore()

// 游戏配置
const canvasWidth = 600
const canvasHeight = 400
const gridSize = 20
const initialSpeed = 150

// 游戏状态
const gameCanvas = ref(null)
const ctx = ref(null)
const gameStarted = ref(false)
const gamePaused = ref(false)
const gameOver = ref(false)
const score = ref(0)
const gameStartTime = ref(0)

// 从store获取游戏设置
const difficulty = ref(gameStore.getDifficulty)
const gameMode = ref(gameStore.getGameMode)

// 监听游戏设置变化
watch([difficulty, gameMode], ([newDifficulty, newMode]) => {
  gameStore.updateGameSettings(newMode, newDifficulty)
  setSpeed()
})

// 蛇的状态
const snake = ref([])
const direction = ref({ x: gridSize, y: 0 })
const nextDirection = ref({ ...direction.value })

// 食物状态
const food = ref({})

// 游戏循环
let gameLoop = null
let speed = initialSpeed

// 初始化游戏
const initGame = () => {
  // 初始化蛇
  snake.value = [
    { x: canvasWidth / 2, y: canvasHeight / 2 },
    { x: canvasWidth / 2 - gridSize, y: canvasHeight / 2 },
    { x: canvasWidth / 2 - gridSize * 2, y: canvasHeight / 2 }
  ]
  
  // 初始化方向
  direction.value = { x: gridSize, y: 0 }
  nextDirection.value = { ...direction.value }
  
  // 生成食物
  generateFood()
  
  // 重置分数
  score.value = 0
  
  // 重置游戏状态
  gameStarted.value = false
  gamePaused.value = false
  gameOver.value = false
  
  // 设置游戏速度
  setSpeed()
  
  // 渲染游戏
  drawGame()
}

// 设置游戏速度
const setSpeed = () => {
  switch (difficulty.value) {
    case 'easy':
      speed = 200
      break
    case 'medium':
      speed = 150
      break
    case 'hard':
      speed = 100
      break
  }
}

// 生成食物
const generateFood = () => {
  const x = Math.floor(Math.random() * (canvasWidth / gridSize)) * gridSize
  const y = Math.floor(Math.random() * (canvasHeight / gridSize)) * gridSize
  
  // 确保食物不会出现在蛇身上
  const isOnSnake = snake.value.some(segment => segment.x === x && segment.y === y)
  if (isOnSnake) {
    generateFood()
    return
  }
  
  food.value = { x, y }
}

// 开始游戏
const startGame = () => {
  if (!gameStarted.value) {
    gameStarted.value = true
    gameStartTime.value = Date.now() // 记录游戏开始时间
    gameLoop = setInterval(updateGame, speed)
  }
}

// 暂停游戏
const pauseGame = () => {
  if (gameStarted.value && !gamePaused.value) {
    gamePaused.value = true
    clearInterval(gameLoop)
  }
}

// 继续游戏
const resumeGame = () => {
  if (gameStarted.value && gamePaused.value) {
    gamePaused.value = false
    gameLoop = setInterval(updateGame, speed)
  }
}

// 重置游戏
const resetGame = () => {
  clearInterval(gameLoop)
  initGame()
}

// 更新游戏
const updateGame = () => {
  if (gamePaused.value || gameOver.value) return
  
  // 更新方向
  direction.value = { ...nextDirection.value }
  
  // 计算新的蛇头位置
  const head = { x: snake.value[0].x + direction.value.x, y: snake.value[0].y + direction.value.y }
  
  // 边界检测
    if (gameMode.value === 'classic') {
      if (head.x < 0 || head.x >= canvasWidth || head.y < 0 || head.y >= canvasHeight) {
        gameOver.value = true
        clearInterval(gameLoop)
        saveGameRecord()
        alert(`游戏结束！撞墙了！\n分数: ${score.value}`)
        return
      }
    } else {
      // 无尽模式 - 穿墙
      if (head.x < 0) head.x = canvasWidth - gridSize
      if (head.x >= canvasWidth) head.x = 0
      if (head.y < 0) head.y = canvasHeight - gridSize
      if (head.y >= canvasHeight) head.y = 0
    }
    
    // 自撞检测
    if (snake.value.some(segment => segment.x === head.x && segment.y === head.y)) {
      gameOver.value = true
      clearInterval(gameLoop)
      saveGameRecord()
      alert(`游戏结束！撞到自己了！\n分数: ${score.value}`)
      return
    }
  
  // 将新的蛇头添加到蛇的头部
  snake.value.unshift(head)
  
  // 检测是否吃到食物
  if (head.x === food.value.x && head.y === food.value.y) {
    // 吃到食物，增加分数
    score.value += 10
    // 生成新的食物
    generateFood()
  } else {
    // 没有吃到食物，移除蛇尾
    snake.value.pop()
  }
  
  // 渲染游戏
  drawGame()
}

// 绘制游戏
const drawGame = () => {
  if (!ctx.value) return
  
  // 清空画布
  ctx.value.fillStyle = '#212121'
  ctx.value.fillRect(0, 0, canvasWidth, canvasHeight)
  
  // 绘制网格
  ctx.value.strokeStyle = '#333'
  for (let x = 0; x <= canvasWidth; x += gridSize) {
    ctx.value.beginPath()
    ctx.value.moveTo(x, 0)
    ctx.value.lineTo(x, canvasHeight)
    ctx.value.stroke()
  }
  for (let y = 0; y <= canvasHeight; y += gridSize) {
    ctx.value.beginPath()
    ctx.value.moveTo(0, y)
    ctx.value.lineTo(canvasWidth, y)
    ctx.value.stroke()
  }
  
  // 绘制食物
  ctx.value.fillStyle = '#F44336'
  ctx.value.fillRect(food.value.x, food.value.y, gridSize - 2, gridSize - 2)
  
  // 绘制蛇
  snake.value.forEach((segment, index) => {
    if (index === 0) {
      // 蛇头
      ctx.value.fillStyle = '#4CAF50'
    } else {
      // 蛇身
      ctx.value.fillStyle = '#8BC34A'
    }
    ctx.value.fillRect(segment.x, segment.y, gridSize - 2, gridSize - 2)
  })
}

// 键盘控制
const handleKeyDown = (event) => {
  switch (event.key) {
    case 'ArrowUp':
      if (direction.value.y === 0) {
        nextDirection.value = { x: 0, y: -gridSize }
      }
      break
    case 'ArrowDown':
      if (direction.value.y === 0) {
        nextDirection.value = { x: 0, y: gridSize }
      }
      break
    case 'ArrowLeft':
      if (direction.value.x === 0) {
        nextDirection.value = { x: -gridSize, y: 0 }
      }
      break
    case 'ArrowRight':
      if (direction.value.x === 0) {
        nextDirection.value = { x: gridSize, y: 0 }
      }
      break
    case ' ': // 空格键暂停/继续
      if (gameStarted.value) {
        if (gamePaused.value) {
          resumeGame()
        } else {
          pauseGame()
        }
      } else {
        startGame()
      }
      break
  }
}

// 组件挂载
onMounted(() => {
  ctx.value = gameCanvas.value.getContext('2d')
  window.addEventListener('keydown', handleKeyDown)
  initGame()
})

// 保存游戏记录
const saveGameRecord = () => {
  // 计算游戏时长（秒）
  const endTime = Date.now()
  const duration = Math.floor((endTime - gameStartTime.value) / 1000)
  
  // 更新到游戏状态
  gameStore.updateGameState(score.value, snake.value.length, duration)
  
  // 准备记录数据
  const recordData = {
    score: score.value,
    duration: duration,
    gameMode: gameMode.value,
    difficulty: difficulty.value,
    snakeLength: snake.value.length
  }
  
  // 如果用户已登录，添加用户ID
  if (authStore.isAuthenticated && authStore.currentUser) {
    recordData.userId = authStore.currentUser.id
  }
  
  // 保存记录
  gameStore.saveGameRecord(recordData).catch(error => {
    console.error('保存游戏记录失败:', error)
  })
}

// 组件卸载
onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyDown)
  clearInterval(gameLoop)
})
</script>

<style scoped>
.game-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background-color: #333;
  border-radius: 10px;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.5);
}

.game-info {
  display: flex;
  justify-content: space-between;
  width: 100%;
  max-width: 600px;
  font-size: 1.2rem;
  font-weight: bold;
}

.game-area {
  background-color: #212121;
  border: 2px solid #4CAF50;
  border-radius: 5px;
}

.game-controls {
  display: flex;
  gap: 10px;
}

.game-controls button {
  padding: 10px 20px;
  font-size: 1rem;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.game-controls button:hover:not(:disabled) {
  background-color: #45a049;
}

.game-controls button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.game-settings {
  display: flex;
  gap: 20px;
  align-items: center;
}

.game-settings label {
  font-weight: bold;
}

.game-settings select {
  padding: 5px;
  border-radius: 3px;
  border: 1px solid #4CAF50;
  background-color: #212121;
  color: white;
}
</style>