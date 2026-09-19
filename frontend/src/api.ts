import axios from 'axios'
import type { ApiResponse } from './types'

const api = axios.create({ baseURL: '/api', timeout: 20_000 })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('gameinsight.token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => Promise.reject(new Error(error.response?.data?.message ?? '服务暂时不可用，请稍后重试')),
)

export async function getData<T>(url: string, params?: object): Promise<T> {
  return (await api.get<ApiResponse<T>>(url, { params })).data.data
}
export async function postData<T>(url: string, body?: object): Promise<T> {
  return (await api.post<ApiResponse<T>>(url, body)).data.data
}
export async function deleteData<T>(url: string): Promise<T> {
  return (await api.delete<ApiResponse<T>>(url)).data.data
}
export async function putData<T>(url: string, body?: object): Promise<T> {
  return (await api.put<ApiResponse<T>>(url, body)).data.data
}
