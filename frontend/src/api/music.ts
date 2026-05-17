import request from './request'
import type { ApiResponse, MusicSong, MusicSongForm, PageData } from '@/types'

export function getPlaylist(limit?: number) {
  return request.get<ApiResponse<MusicSong[]>>('/api/front/music/playlist', {
    params: limit ? { limit } : undefined,
  })
}

export function getAdminSongs(page: number, size: number) {
  return request.get<ApiResponse<PageData<MusicSong>>>('/api/admin/music/songs', {
    params: { page, size },
  })
}

export function getAdminSongDetail(id: number) {
  return request.get<ApiResponse<MusicSong>>(`/api/admin/music/songs/${id}`)
}

export function createSong(data: MusicSongForm) {
  return request.post<ApiResponse<MusicSong>>('/api/admin/music/songs', data)
}

export function updateSong(id: number, data: Partial<MusicSongForm>) {
  return request.put<ApiResponse<null>>(`/api/admin/music/songs/${id}`, data)
}

export function deleteSong(id: number) {
  return request.delete<ApiResponse<null>>(`/api/admin/music/songs/${id}`)
}