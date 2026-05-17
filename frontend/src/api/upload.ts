import request from './request'
import type { ApiResponse, FileUploadResult } from '@/types'

/** 上传文件 */
export function uploadFile(file: File, type: 'image' | 'music' = 'image') {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', type)
  return request.post<ApiResponse<FileUploadResult>>('/api/admin/upload', formData, {
    timeout: 0,
  })
}
