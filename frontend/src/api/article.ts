import request from './request'
import type { ApiResponse, PageData, ArticleSummary, ArticleDetail, ArticleAdminItem, ArticleForm } from '@/types'

// ========== 前台接口 ==========

/** 获取已发布文章列表 */
export function getArticles(params: {
  page?: number
  size?: number
  categoryId?: number
  tag?: string
  keyword?: string
}) {
  return request.get<ApiResponse<PageData<ArticleSummary>>>('/api/front/articles', { params })
}

/** 获取文章详情 */
export function getArticleDetail(id: number) {
  return request.get<ApiResponse<ArticleDetail>>(`/api/front/articles/${id}`)
}

// ========== 后台接口 ==========

/** 获取文章列表（含草稿, 后台） */
export function getAdminArticles(params: {
  page?: number
  size?: number
  status?: number
  keyword?: string
}) {
  return request.get<ApiResponse<PageData<ArticleAdminItem>>>('/api/admin/articles', { params })
}

/** 获取文章详情（编辑用, 后台） */
export function getAdminArticleDetail(id: number) {
  return request.get<ApiResponse<ArticleDetail>>(`/api/admin/articles/${id}`)
}

/** 创建文章 */
export function createArticle(data: ArticleForm) {
  return request.post<ApiResponse<{ id: number }>>('/api/admin/articles', data)
}

/** 更新文章 */
export function updateArticle(id: number, data: ArticleForm) {
  return request.put<ApiResponse<null>>(`/api/admin/articles/${id}`, data)
}

/** 删除文章 */
export function deleteArticle(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/articles/${id}`)
}
