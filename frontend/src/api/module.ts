import request from './request'
import type { ApiResponse, FrontendModuleConfig, ModuleSortForm } from '@/types'

/** 获取前台启用的模块列表 */
export function getFrontendModules() {
  return request.get<ApiResponse<FrontendModuleConfig[]>>('/api/front/modules')
}

/** 获取所有模块配置（含禁用, 后台） */
export function getAdminModules() {
  return request.get<ApiResponse<FrontendModuleConfig[]>>('/api/admin/modules')
}

/** 更新单个模块配置 */
export function updateModule(moduleKey: string, data: Partial<FrontendModuleConfig>) {
  return request.put<ApiResponse<null>>(`/api/admin/modules/${moduleKey}`, data)
}

/** 批量更新模块排序 */
export function updateModuleSort(data: ModuleSortForm) {
  return request.put<ApiResponse<null>>('/api/admin/modules/sort', data)
}
