import axios, { type AxiosError, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

import router from '@/router'
import { useAuthStore } from '@/stores/auth'

export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  pageNum: number
  pageSize: number
  pages: number
  hasPrevious?: boolean
  hasNext?: boolean
}

export interface PageQuery {
  pageNum?: number
  pageSize?: number
  keyword?: string
  [key: string]: string | number | boolean | undefined
}

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 12000
})

request.interceptors.request.use((config) => {
  const token = useAuthStore().token || localStorage.getItem('blog_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  <T>(response: AxiosResponse<Result<T>>) => {
    const result = response.data
    if (result.code === 200) {
      return result.data as T
    }

    if (result.code === 401 || result.code === 40100) {
      useAuthStore().logout()
      ElMessage.error(result.message || '登录已失效，请重新登录')
      router.replace({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
      return Promise.reject(result)
    }

    if (result.code === 403 || result.code === 40300) {
      ElMessage.error(result.message || '权限不足')
      return Promise.reject(result)
    }

    ElMessage.error(result.message || '请求失败')
    return Promise.reject(result)
  },
  (error: AxiosError<Result<unknown>>) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message

    if (status === 401) {
      useAuthStore().logout()
      ElMessage.error('登录已失效，请重新登录')
      router.replace({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
    } else if (status === 403) {
      ElMessage.error('权限不足')
    } else {
      ElMessage.error(message || '网络异常，请稍后再试')
    }

    return Promise.reject(error)
  }
)

export default request
