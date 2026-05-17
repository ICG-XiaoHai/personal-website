import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { MusicSong } from '@/types'

/**
 * 音乐播放器 Store
 * 管理播放状态、当前歌曲、播放列表、播放进度
 */
export const useMusicPlayerStore = defineStore('musicPlayer', () => {
  // ========== 状态 ==========
  const playlist = ref<MusicSong[]>([])
  const currentIndex = ref(-1)
  const isPlaying = ref(false)
  const currentTime = ref(0)
  const duration = ref(0)
  const volume = ref(0.6)

  // ========== 计算属性 ==========
  const currentSong = computed<MusicSong | null>(() =>
    currentIndex.value >= 0 && currentIndex.value < playlist.value.length
      ? playlist.value[currentIndex.value]
      : null
  )

  const hasPrev = computed(() => currentIndex.value > 0)
  const hasNext = computed(() => currentIndex.value < playlist.value.length - 1)

  const progress = computed(() =>
    duration.value > 0 ? (currentTime.value / duration.value) * 100 : 0
  )

  // ========== 方法 ==========
  function setPlaylist(songs: MusicSong[]) {
    playlist.value = songs
    if (songs.length > 0 && currentIndex.value === -1) {
      currentIndex.value = 0
    }
  }

  function play(index?: number) {
    if (index !== undefined && index >= 0 && index < playlist.value.length) {
      currentIndex.value = index
    }
    isPlaying.value = true
  }

  function pause() {
    isPlaying.value = false
  }

  function togglePlay() {
    isPlaying.value = !isPlaying.value
  }

  function next() {
    if (hasNext.value) {
      currentIndex.value++
      isPlaying.value = true
    }
  }

  function prev() {
    if (hasPrev.value) {
      currentIndex.value--
      isPlaying.value = true
    }
  }

  function seek(time: number) {
    currentTime.value = time
  }

  function setDuration(d: number) {
    duration.value = d
  }

  function setVolume(v: number) {
    volume.value = Math.max(0, Math.min(1, v))
  }

  return {
    playlist,
    currentIndex,
    isPlaying,
    currentTime,
    duration,
    volume,
    currentSong,
    hasPrev,
    hasNext,
    progress,
    setPlaylist,
    play,
    pause,
    togglePlay,
    next,
    prev,
    seek,
    setDuration,
    setVolume,
  }
})
