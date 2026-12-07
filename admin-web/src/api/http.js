import axios from 'axios'
import { ElMessage } from 'element-plus'
import { authState, clearSession } from '@/store/auth'

const http = axios.create({
  baseURL: '/api/admin',
  timeout: 20000
})

function handledError(message) {
  const error = new Error(message)
  error.handled = true
  return error
}

http.interceptors.request.use((config) => {
  if (authState.token) {
    config.headers.Authorization = `Bearer ${authState.token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      ElMessage.error(body.message || '请求失败')
      if ([40100, 40101, 40105].includes(body.code)) {
        clearSession()
        if (window.location.hash !== '#/login') {
          window.location.hash = '#/login'
        }
      }
      return Promise.reject(handledError(body.message || '请求失败'))
    }
    return body ? body.data : undefined
  },
  (error) => {
    const message = error.response?.data?.message || error.message || '网络异常'
    ElMessage.error(message)
    error.handled = true
    return Promise.reject(error)
  }
)

export default http
