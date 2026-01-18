import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 添加token到请求头
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          // 未授权，清除token并跳转到登录页面
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          // 这里可以添加跳转到登录页面的逻辑
          break
        case 403:
          console.error('403错误详情:', error)
          alert(`没有权限访问该资源: ${error.config.url}`)
          break
        case 404:
          alert('请求的资源不存在')
          break
        case 500:
          alert('服务器内部错误')
          break
        default:
          alert(`请求错误: ${error.response.data.message || error.message}`)
      }
    } else {
      alert('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

// 认证相关API
export const authApi = {
  // 用户注册
  register: (userData) => api.post('/auth/register', userData),
  // 用户登录
  login: (loginData) => api.post('/auth/login', loginData)
}

// 游戏相关API
export const gameApi = {
  // 保存游戏记录
  saveRecord: (recordData) => api.post('/game/save', recordData),
  // 获取用户游戏记录
  getHistory: (userId, limit) => api.get('/game/history', { params: { userId, limit } }),
  // 获取用户最高分
  getHighestScore: (userId) => api.get('/game/highest', { params: { userId } })
}

// 排行榜相关API
export const rankApi = {
  // 获取排行榜
  getRank: (type, limit) => api.get('/game/rank', { params: { type, limit } })
}

export default api