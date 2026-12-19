import axios from 'axios'
import { ElMessage } from 'element-plus'
import { auth } from '../store/auth'

/**
 * axios 统一封装：
 * - 请求头自动带 satoken
 * - 后端统一响应 { code, msg, data }，成功时直接返回 data
 * - 401 清掉登录态并回到登录页
 */
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  if (auth.token) {
    config.headers.satoken = auth.token
  }
  return config
})

function goLoginIfNeeded() {
  if (!window.location.hash.startsWith('#/login')) {
    window.location.hash = '#/login'
  }
}

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (!body || typeof body.code === 'undefined') {
      return body
    }
    if (body.code === 0) {
      return body.data
    }
    if (body.code === 401) {
      auth.clear()
      goLoginIfNeeded()
    }
    ElMessage.error(body.msg || '请求失败')
    return Promise.reject(new Error(body.msg || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
