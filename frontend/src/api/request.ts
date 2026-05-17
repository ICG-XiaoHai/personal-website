import axios, { type AxiosInstance, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import type { ApiResponse } from '@/types'

/**
 * 创建 Axios 实例，统一处理请求/响应拦截
 */
const request: AxiosInstance = axios.create({
  baseURL: '/',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// ========== 请求拦截器：自动附加 JWT Token ==========
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// ========== 响应拦截器：统一错误处理 ==========
request.interceptors.response.use(
  (response: AxiosResponse<ApiResponse<unknown>>) => {
    const { data } = response
    // 业务错误码处理（非 200 的业务错误）
    if (data.code !== 200) {
      handleBusinessError(data.code, data.message)
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return response
  },
  (error) => {
    // 网络错误或 HTTP 错误
    if (error.response) {
      const { status, data } = error.response
      switch (status) {
        case 401:
          // Token 过期 / 未登录 → 清除登录态，跳转登录页
          localStorage.removeItem('token')
          localStorage.removeItem('username')
          if (window.location.pathname.startsWith('/admin') && !window.location.pathname.includes('/admin/login')) {
            window.location.href = '/admin/login'
          }
          break
        case 403:
          console.warn('无权限访问')
          break
        case 500:
          console.error('服务器错误:', data?.message || '未知错误')
          break
        default:
          console.error(`HTTP ${status}:`, data?.message || error.message)
      }
    } else {
      console.error('网络异常:', error.message)
    }
    return Promise.reject(error)
  }
)

/**
 * 处理业务错误码（非 401/403/500 的业务异常）
 */
function handleBusinessError(code: number, message: string) {
  switch (code) {
    case 400:
      console.warn('参数错误:', message)
      break
    case 401:
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      if (window.location.pathname.startsWith('/admin') && !window.location.pathname.includes('/admin/login')) {
        window.location.href = '/admin/login'
      }
      break
    case 404:
      console.warn('资源不存在:', message)
      break
    default:
      console.error('业务错误:', message)
  }
}

export default request
