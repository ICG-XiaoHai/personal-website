import request from './request'
import type { ApiResponse, LoginForm, LoginResponse, AdminUser } from '@/types'

/** 管理员登录 */
export function login(data: LoginForm) {
  return request.post<ApiResponse<LoginResponse>>('/api/admin/login', data)
}

/** 获取当前管理员信息 */
export function getCurrentUser() {
  return request.get<ApiResponse<AdminUser>>('/api/admin/current-user')
}
