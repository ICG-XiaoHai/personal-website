import request from './request'
import type { ApiResponse, SiteConfig } from '@/types'

/** 获取站点配置（前台） */
export function getSiteConfig() {
  return request.get<ApiResponse<SiteConfig>>('/api/front/site-config')
}

/** 获取站点配置（后台） */
export function getAdminSiteConfig() {
  return request.get<ApiResponse<SiteConfig>>('/api/admin/site-config')
}

/** 更新站点配置（批量） */
export function updateSiteConfig(configs: Record<string, string>) {
  return request.put<ApiResponse<null>>('/api/admin/site-config', { configs })
}
