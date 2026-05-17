import request from './request'
import type { ApiResponse, AccountInfo } from '@/types'

export function getAccountInfo() {
  return request.get<ApiResponse<AccountInfo>>('/api/admin/account')
}

export function updateUsername(newUsername: string) {
  return request.put<ApiResponse<null>>('/api/admin/account/username', { newUsername })
}

export function changePassword(oldPassword: string, newPassword: string) {
  return request.put<ApiResponse<null>>('/api/admin/account/password', { oldPassword, newPassword })
}