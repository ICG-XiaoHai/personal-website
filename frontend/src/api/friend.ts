import request from './request'
import type { ApiResponse, PageData, Friend, FriendForm } from '@/types'

export function getFriends() {
  return request.get<ApiResponse<Friend[]>>('/api/front/friends')
}

export function getAdminFriends(page: number, size: number) {
  return request.get<ApiResponse<PageData<Friend>>>('/api/admin/friends', {
    params: { page, size },
  })
}

export function getFriendById(id: number) {
  return request.get<ApiResponse<Friend>>(`/api/admin/friends/${id}`)
}

export function createFriend(data: FriendForm) {
  return request.post<ApiResponse<{ id: number }>>('/api/admin/friends', data)
}

export function updateFriend(id: number, data: Partial<FriendForm>) {
  return request.put<ApiResponse<null>>(`/api/admin/friends/${id}`, data)
}

export function deleteFriend(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/friends/${id}`)
}