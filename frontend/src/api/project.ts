import request from './request'
import type { ApiResponse, PageData, Project, ProjectForm } from '@/types'

export function getProjects(size: number) {
  return request.get<ApiResponse<Project[]>>('/api/front/projects', { params: { size } })
}

export function getAdminProjects(page: number, size: number) {
  return request.get<ApiResponse<PageData<Project>>>('/api/admin/projects', { params: { page, size } })
}

export function getProjectById(id: number) {
  return request.get<ApiResponse<Project>>(`/api/admin/projects/${id}`)
}

export function createProject(data: ProjectForm) {
  return request.post<ApiResponse<{ id: number }>>('/api/admin/projects', data)
}

export function updateProject(id: number, data: Partial<ProjectForm>) {
  return request.put<ApiResponse<null>>(`/api/admin/projects/${id}`, data)
}

export function deleteProject(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/projects/${id}`)
}