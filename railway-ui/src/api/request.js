import axios from 'axios'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import router from '../router'

const explicitBase = import.meta.env.VITE_API_BASE_URL
const defaultBase = '/api'
const apiBaseCandidates = Array.from(new Set([explicitBase, defaultBase].filter(Boolean)))

const request = axios.create({
  baseURL: apiBaseCandidates[0],
  timeout: 6000
})

request.interceptors.request.use((config) => {
  const userStore = useUserStore()
  const path = config.url || ''
  const isAuthApi = path.includes('/auth/login') || path.includes('/auth/register')
  if (typeof config.__apiBaseIndex !== 'number') {
    config.__apiBaseIndex = 0
  }
  config.baseURL = apiBaseCandidates[config.__apiBaseIndex] || apiBaseCandidates[0]
  if (userStore.token && !isAuthApi) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const payload = response.data
    // 如果后端返回 code 不是 200，全局抛出提示
    if (payload.code && payload.code !== 200) {
      ElMessage.error(payload.message || '业务处理失败')
      return Promise.reject(new Error(payload.message || 'Error'))
    }
    return payload
  },
  async (error) => {
    const config = error.config || {}
    const status = error.response?.status
    
    if (status === 401 || status === 403) {
      const userStore = useUserStore()
      userStore.logout()
      ElMessage.error('登录状态已过期或无权限，请重新登录')
      router.push('/login')
      return Promise.reject(error)
    }

    const shouldRetry = !status && (error.code === 'ERR_NETWORK' || error.code === 'ECONNABORTED')
    const currentIndex = Number(config.__apiBaseIndex || 0)
    if (shouldRetry && currentIndex < apiBaseCandidates.length - 1) {
      const nextIndex = currentIndex + 1
      config.__apiBaseIndex = nextIndex
      config.baseURL = apiBaseCandidates[nextIndex]
      return request(config)
    }
    
    ElMessage.error(error.response?.data?.message || '网络请求失败，请稍后再试')
    return Promise.reject(error)
  }
)

export default request
