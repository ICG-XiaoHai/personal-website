import request from './request'
import type { ApiResponse, PageData, OperationLog } from '@/types'

export function getLogs(page: number, size: number, operation?: string) {
  return request.get<ApiResponse<PageData<OperationLog>>>('/api/admin/logs', {
    params: { page, size, operation },
  })
}