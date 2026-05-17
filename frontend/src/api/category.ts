import request from './request'
import type { ApiResponse, Category, CategoryForm } from '@/types'

/** 获取所有分类 */
export function getCategories() {
  return request.get<ApiResponse<Category[]>>('/api/admin/categories')
}

/** 创建分类 */
export function createCategory(data: CategoryForm) {
  return request.post<ApiResponse<Category>>('/api/admin/categories', data)
}

/** 更新分类 */
export function updateCategory(id: number, data: CategoryForm) {
  return request.put<ApiResponse<null>>(`/api/admin/categories/${id}`, data)
}

/** 删除分类 */
export function deleteCategory(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/categories/${id}`)
}
