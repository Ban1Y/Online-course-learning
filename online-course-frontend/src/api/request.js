import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * axios 统一封装
 * - 请求：自动带上 Authorization: Bearer <token>
 * - 响应：{code, msg, data} -> 直接返回 data；code !== 0 统一弹提示
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// token 相关 key 集中在这里，避免各处写错
export const TOKEN_KEY = 'token'
export const USER_KEY = 'user'

request.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    // 文件流等非标准响应直接放行
    if (body === null || typeof body !== 'object' || body.code === undefined) {
      return body
    }
    if (body.code === 0) {
      return body.data
    }
    if (body.code === 401) {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      ElMessage.error(body.msg || '登录已失效')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(new Error(body.msg || '未登录'))
    }
    ElMessage.error(body.msg || '请求失败')
    return Promise.reject(new Error(body.msg || '请求失败'))
  },
  (error) => {
    // 后端没启动时最常见的就是这个
    const msg = error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请确认后端已启动（8080）'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

/** el-upload 等组件需要自己拼 header 时用 */
export function authHeader() {
  const token = localStorage.getItem(TOKEN_KEY)
  return token ? { Authorization: `Bearer ${token}` } : {}
}

export default request
