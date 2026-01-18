<template>
  <div id="app">
    <header class="app-header">
      <h1>贪吃蛇小游戏</h1>
      <nav class="app-nav">
        <button @click="showGame = true; showUserCenter = false; showRankList = false" :class="{ active: showGame }">游戏</button>
        <button @click="showUserCenter = true; showGame = false; showRankList = false" :class="{ active: showUserCenter }">用户中心</button>
        <button @click="showRankList = true; showGame = false; showUserCenter = false" :class="{ active: showRankList }">排行榜</button>
      </nav>
    </header>
    <main class="app-main">
      <SnakeGame v-if="showGame" />
      <UserCenter v-if="showUserCenter" />
      <RankList v-if="showRankList" />
    </main>
    <footer class="app-footer">
      <p>© 2026 贪吃蛇小游戏</p>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import SnakeGame from './components/SnakeGame.vue'
import UserCenter from './components/UserCenter.vue'
import RankList from './components/RankList.vue'

// 页面显示状态
const showGame = ref(true)
const showUserCenter = ref(false)
const showRankList = ref(false)
</script>

<style scoped>
#app {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #212121;
  color: #ffffff;
}

.app-header {
  background-color: #4CAF50;
  padding: 20px;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.app-header h1 {
  margin: 0;
  font-size: 2.5rem;
}

.app-nav {
  display: flex;
  gap: 15px;
}

.app-nav button {
  padding: 10px 20px;
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s;
}

.app-nav button:hover {
  background-color: rgba(255, 255, 255, 0.3);
}

.app-nav button.active {
  background-color: white;
  color: #4CAF50;
  font-weight: bold;
}

.app-main {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background-color: #212121;
}

.app-footer {
  background-color: #333;
  padding: 10px;
  text-align: center;
  font-size: 0.9rem;
}
</style>