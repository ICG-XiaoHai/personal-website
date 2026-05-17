import request from './request'
import type { ApiResponse, PageData, ContactForm, ContactMessage, MessageReviewForm } from '@/types'

export function submitContact(data: ContactForm) {
  return request.post<ApiResponse<null>>('/api/front/contact', data)
}

export function getPublicMessages(page: number, size: number) {
  return request.get<ApiResponse<PageData<ContactMessage>>>('/api/front/contact/messages', { params: { page, size } })
}

export function getAdminMessages(page: number, size: number, status?: number) {
  return request.get<ApiResponse<PageData<ContactMessage>>>('/api/admin/messages', { params: { page, size, status } })
}

export function reviewMessage(id: number, data: MessageReviewForm) {
  return request.put<ApiResponse<null>>(`/api/admin/messages/${id}/review`, data)
}

export function deleteMessage(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/messages/${id}`)
}