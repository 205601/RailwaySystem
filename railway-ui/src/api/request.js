import axios from 'axios'
import { useUserStore } from '../store/user'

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
    return payload
  },
  async (error) => {
    const config = error.config || {}
    const status = error.response?.status
    const shouldRetry = !status && (error.code === 'ERR_NETWORK' || error.code === 'ECONNABORTED')
    const currentIndex = Number(config.__apiBaseIndex || 0)
    if (shouldRetry && currentIndex < apiBaseCandidates.length - 1) {
      const nextIndex = currentIndex + 1
      config.__apiBaseIndex = nextIndex
      config.baseURL = apiBaseCandidates[nextIndex]
      return request(config)
    }
    return Promise.reject(error)
  }
)

export default request
