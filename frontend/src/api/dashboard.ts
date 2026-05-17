import request from './request'
import type { ApiResponse, DashboardData } from '@/types'

export function getStats() {
  return request.get<ApiResponse<DashboardData>>('/api/admin/dashboard')
}