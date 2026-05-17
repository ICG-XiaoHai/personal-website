<template>
  <section class="max-w-2xl mx-auto">
    <LoadingSpinner v-if="loading" text="加载音乐..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchPlaylist"
    />

    <EmptyState
      v-else-if="store.playlist.length === 0"
      title="暂无歌曲"
      description="歌曲列表为空，请稍后再来"
    />

    <template v-else>
      <div class="hidden lg:block bg-white dark:bg-slate-800 rounded-card shadow-card p-8">
        <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
          音乐
          <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
        </h2>

        <div class="flex flex-col items-center gap-6">
          <div class="relative w-48 h-48 flex-shrink-0">
            <div
              :class="[
                'w-full h-full rounded-full overflow-hidden shadow-2xl ring-4 ring-slate-100 dark:ring-slate-700',
                store.isPlaying ? 'cd-spin' : 'brightness-75',
              ]"
            >
              <img
                v-if="store.currentSong?.coverUrl"
                :src="store.currentSong.coverUrl"
                :alt="store.currentSong.title"
                class="w-full h-full object-cover"
              />
              <div
                v-else
                class="w-full h-full bg-gradient-to-br from-slate-200 to-slate-300 dark:from-slate-600 dark:to-slate-700 flex items-center justify-center"
              >
                <svg class="w-20 h-20 text-slate-400 dark:text-slate-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3" />
                </svg>
              </div>
            </div>
            <div class="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-5 h-5 bg-white dark:bg-slate-800 rounded-full border-2 border-slate-300 dark:border-slate-600 shadow-inner"></div>
          </div>

          <div class="text-center w-full max-w-sm">
            <h3 class="text-lg font-semibold text-slate-900 dark:text-slate-100 truncate">
              {{ store.currentSong?.title || '未选择歌曲' }}
            </h3>
            <p class="mt-1 text-sm text-slate-500 dark:text-slate-400">
              {{ store.currentSong?.artist || '未知艺术家' }}
            </p>
          </div>

          <div class="w-full max-w-sm flex items-center gap-2">
            <span class="text-xs text-slate-400 dark:text-slate-500 w-10 text-right tabular-nums">
              {{ formatTime(store.currentTime) }}
            </span>
            <n-slider
              :value="store.currentTime"
              :min="0"
              :max="sliderMax"
              :step="0.1"
              :tooltip="false"
              class="flex-1"
              @update:value="onProgressUpdate"
            />
            <span class="text-xs text-slate-400 dark:text-slate-500 w-10 tabular-nums">
              {{ formatTime(store.duration) }}
            </span>
          </div>

          <div class="flex items-center gap-4">
            <n-button
              :disabled="!store.hasPrev"
              quaternary
              size="large"
              @click="store.prev()"
            >
              <svg class="w-6 h-6" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 6h2v12H6zm3.5 6l8.5 6V6z" />
              </svg>
            </n-button>

            <button
              class="w-14 h-14 rounded-full bg-primary hover:bg-sky-500 dark:hover:bg-sky-400 text-white border-0 flex items-center justify-center transition-colors duration-150 focus:outline-none focus:ring-2 focus:ring-sky-300"
              @click="store.togglePlay()"
            >
              <svg v-if="store.isPlaying" class="w-7 h-7" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" />
              </svg>
              <svg v-else class="w-7 h-7 ml-0.5" fill="currentColor" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" />
              </svg>
            </button>

            <n-button
              :disabled="!store.hasNext"
              quaternary
              size="large"
              @click="store.next()"
            >
              <svg class="w-6 h-6" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z" />
              </svg>
            </n-button>
          </div>

          <n-popover trigger="click" placement="top">
            <template #trigger>
              <n-button quaternary size="small" class="!text-slate-400 dark:!text-slate-500">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                    d="M15.536 8.464a5 5 0 010 7.072M17.95 6.05a8 8 0 010 11.9M6.5 8.8l5.5-4v14l-5.5-4H4a2 2 0 01-2-2v-4a2 2 0 012-2h2.5z" />
                </svg>
              </n-button>
            </template>
            <div class="flex items-center gap-2 px-2 py-1" style="width: 160px">
              <svg class="w-4 h-4 text-slate-400 flex-shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M15.536 8.464a5 5 0 010 7.072M12 6.4v11.2M6.5 8.8l5.5-4v14l-5.5-4H4a2 2 0 01-2-2v-4a2 2 0 012-2h2.5z" />
              </svg>
              <n-slider
                :value="store.volume"
                :min="0"
                :max="1"
                :step="0.01"
                :tooltip="false"
                class="flex-1"
                @update:value="onVolumeUpdate"
              />
            </div>
          </n-popover>

          <div
            v-if="lyricLines.length > 0"
            ref="lyricsContainerRef"
            class="w-full max-w-sm h-48 overflow-y-auto overscroll-contain text-center space-y-1.5 py-2 scroll-smooth"
          >
            <p
              v-for="(line, index) in lyricLines"
              :key="index"
              :data-lrc-index="index"
              :data-active="index === currentLrcIndex"
              :class="[
                'cursor-pointer transition-all duration-300 py-0.5',
                index === currentLrcIndex
                  ? 'text-primary font-semibold text-base'
                  : 'text-slate-400 dark:text-slate-500 text-sm hover:text-slate-600 dark:hover:text-slate-300',
              ]"
              @click="onLyricClick(line)"
            >
              {{ line.text }}
            </p>
          </div>

          <div v-else-if="store.currentSong" class="text-sm text-slate-400 dark:text-slate-500">
            暂无歌词
          </div>

          <button
            class="flex items-center gap-1.5 text-sm font-medium text-primary hover:text-sky-500 dark:text-sky-300 dark:hover:text-sky-200 transition-colors duration-150"
            @click="showPlaylist = !showPlaylist"
          >
            播放列表 ({{ store.playlist.length }})
            <svg
              :class="['w-4 h-4 transition-transform duration-200', showPlaylist ? 'rotate-180' : '']"
              fill="none" stroke="currentColor" viewBox="0 0 24 24"
            >
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
            </svg>
          </button>

          <div
            v-if="showPlaylist"
            class="w-full max-w-sm border border-slate-100 dark:border-slate-700 rounded-btn overflow-hidden divide-y divide-slate-100 dark:divide-slate-700"
          >
            <div
              v-for="(song, index) in store.playlist"
              :key="song.id"
              :class="[
                'flex items-center gap-3 px-4 py-3 cursor-pointer transition-colors duration-150 hover:bg-slate-50 dark:hover:bg-slate-700/50',
                index === store.currentIndex ? 'bg-primary/5 dark:bg-primary/10' : '',
              ]"
              @click="store.play(index)"
            >
              <div class="w-8 h-8 rounded-full overflow-hidden flex-shrink-0 bg-slate-100 dark:bg-slate-700">
                <img
                  v-if="song.coverUrl"
                  :src="song.coverUrl"
                  :alt="song.title"
                  class="w-full h-full object-cover"
                />
                <div
                  v-else
                  class="w-full h-full flex items-center justify-center text-slate-400 dark:text-slate-500"
                >
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3" />
                  </svg>
                </div>
              </div>

              <div class="flex-1 min-w-0">
                <p
                  :class="[
                    'text-sm truncate',
                    index === store.currentIndex
                      ? 'text-primary font-medium'
                      : 'text-slate-700 dark:text-slate-300',
                  ]"
                >
                  {{ song.title }}
                </p>
                <p class="text-xs text-slate-400 dark:text-slate-500 truncate">
                  {{ song.artist || '未知艺术家' }}
                </p>
              </div>

              <svg
                v-if="index === store.currentIndex && store.isPlaying"
                class="w-4 h-4 text-primary flex-shrink-0"
                fill="currentColor"
                viewBox="0 0 24 24"
              >
                <path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3A4.5 4.5 0 0014 8.5v7a4.5 4.5 0 001.5-3.5z" />
              </svg>
            </div>
          </div>
        </div>
      </div>

      <div class="lg:hidden bg-white dark:bg-slate-800 rounded-card shadow-card overflow-hidden">
        <div class="flex items-center gap-3 px-4 py-3">
          <div
            :class="[
              'w-12 h-12 rounded-full overflow-hidden flex-shrink-0 shadow-md ring-2 ring-slate-100 dark:ring-slate-700',
              store.isPlaying ? 'cd-spin' : 'brightness-75',
            ]"
          >
            <img
              v-if="store.currentSong?.coverUrl"
              :src="store.currentSong.coverUrl"
              :alt="store.currentSong?.title"
              class="w-full h-full object-cover"
            />
            <div
              v-else
              class="w-full h-full bg-gradient-to-br from-slate-200 to-slate-300 dark:from-slate-600 dark:to-slate-700 flex items-center justify-center"
            >
              <svg class="w-6 h-6 text-slate-400 dark:text-slate-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3" />
              </svg>
            </div>
          </div>

          <div class="flex-1 min-w-0">
            <p class="text-sm font-medium text-slate-900 dark:text-slate-100 truncate">
              {{ store.currentSong?.title || '未选择歌曲' }}
            </p>
            <p class="text-xs text-slate-400 dark:text-slate-500 truncate">
              {{ store.currentSong?.artist || '未知艺术家' }}
            </p>
          </div>

          <div class="flex items-center gap-2">
            <n-button
              :disabled="!store.hasPrev"
              quaternary
              size="tiny"
              @click="store.prev()"
            >
              <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 6h2v12H6zm3.5 6l8.5 6V6z" />
              </svg>
            </n-button>

            <button
              class="w-9 h-9 rounded-full bg-primary hover:bg-sky-500 dark:hover:bg-sky-400 text-white border-0 flex items-center justify-center transition-colors duration-150 focus:outline-none focus:ring-2 focus:ring-sky-300"
              @click="store.togglePlay()"
            >
              <svg v-if="store.isPlaying" class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" />
              </svg>
              <svg v-else class="w-4 h-4 ml-px" fill="currentColor" viewBox="0 0 24 24">
                <path d="M8 5v14l11-7z" />
              </svg>
            </button>

            <n-button
              :disabled="!store.hasNext"
              quaternary
              size="tiny"
              @click="store.next()"
            >
              <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z" />
              </svg>
            </n-button>
          </div>
        </div>

        <div class="px-4 pb-3">
          <n-slider
            :value="store.currentTime"
            :min="0"
            :max="sliderMax"
            :step="0.1"
            :tooltip="false"
            @update:value="onProgressUpdate"
          />
          <div class="flex justify-between -mt-1">
            <span class="text-xs text-slate-400 dark:text-slate-500">
              {{ formatTime(store.currentTime) }}
            </span>
            <span class="text-xs text-slate-400 dark:text-slate-500">
              {{ formatTime(store.duration) }}
            </span>
          </div>
        </div>
      </div>
    </template>

    <audio
      ref="audioRef"
      :src="store.currentSong?.audioUrl ?? undefined"
      :volume="store.volume"
      preload="metadata"
      @timeupdate="onTimeUpdate"
      @loadedmetadata="onLoadedMetadata"
      @ended="onEnded"
      @error="onAudioError"
      @play="onAudioPlay"
      @pause="onAudioPause"
    />
  </section>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { NButton, NSlider, NPopover } from 'naive-ui'
import { getPlaylist } from '@/api/music'
import { useMusicPlayerStore } from '@/stores/modules/musicPlayer'
import { parseLrc, findCurrentLrcIndex } from '@/utils/lrcParser'
import type { LrcLine } from '@/utils/lrcParser'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface Props {
  maxItems?: number
  defaultVolume?: number
}
const props = withDefaults(defineProps<Props>(), {
  maxItems: 6,
  defaultVolume: 0.6,
})

const store = useMusicPlayerStore()

const loading = ref(true)
const error = ref('')
const audioRef = ref<HTMLAudioElement | null>(null)
const lyricsContainerRef = ref<HTMLElement | null>(null)
const showPlaylist = ref(false)
const lyricLines = ref<LrcLine[]>([])
const audioErrorCount = ref(0)

const sliderMax = computed(() => {
  const d = store.duration
  return isFinite(d) && d > 0 ? d : 1
})

const currentLrcIndex = computed(() => {
  if (!lyricLines.value.length) return -1
  return findCurrentLrcIndex(lyricLines.value, store.currentTime)
})

function formatTime(seconds: number): string {
  if (!isFinite(seconds) || seconds < 0) return '00:00'
  const m = Math.floor(seconds / 60)
  const s = Math.floor(seconds % 60)
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

function onTimeUpdate() {
  if (audioRef.value) {
    store.seek(audioRef.value.currentTime)
  }
}

function onLoadedMetadata() {
  if (audioRef.value && isFinite(audioRef.value.duration)) {
    store.setDuration(audioRef.value.duration)
  }
}

function onEnded() {
  if (store.hasNext) {
    store.next()
  } else {
    store.pause()
    if (audioRef.value) {
      audioRef.value.currentTime = 0
    }
    store.seek(0)
  }
}

function onAudioError() {
  audioErrorCount.value++
  if (audioErrorCount.value < 3 && store.hasNext) {
    store.next()
  } else {
    store.pause()
  }
}

function onAudioPlay() {
  if (!store.isPlaying) {
    store.play()
  }
}

function onAudioPause() {
  if (store.isPlaying && audioRef.value && !audioRef.value.ended) {
    store.pause()
  }
}

function onProgressUpdate(val: number) {
  store.seek(val)
  if (audioRef.value) {
    audioRef.value.currentTime = val
  }
}

function onVolumeUpdate(val: number) {
  store.setVolume(val)
  if (audioRef.value) {
    audioRef.value.volume = val
  }
}

function onLyricClick(line: LrcLine) {
  if (audioRef.value) {
    audioRef.value.currentTime = line.time
    store.seek(line.time)
  }
}

function scrollToActiveLine() {
  nextTick(() => {
    if (!lyricsContainerRef.value) return
    const activeEl = lyricsContainerRef.value.querySelector('[data-active="true"]')
    if (activeEl) {
      const container = lyricsContainerRef.value
      const containerRect = container.getBoundingClientRect()
      const activeRect = activeEl.getBoundingClientRect()
      const scrollTop = container.scrollTop + (activeRect.top - containerRect.top) - (containerRect.height / 2) + (activeRect.height / 2)
      container.scrollTo({ top: scrollTop, behavior: 'smooth' })
    }
  })
}

watch(currentLrcIndex, () => {
  scrollToActiveLine()
})

watch(() => store.currentSong, () => {
  if (store.currentSong?.lrcContent) {
    lyricLines.value = parseLrc(store.currentSong.lrcContent)
  } else {
    lyricLines.value = []
  }
  audioErrorCount.value = 0
})

watch(() => store.currentSong, async (song) => {
  if (!audioRef.value || !song) return
  audioRef.value.load()
  if (store.isPlaying) {
    try {
      await audioRef.value.play()
    } catch {
      store.pause()
    }
  }
})

watch(() => store.isPlaying, async (playing) => {
  if (!audioRef.value) return
  if (playing) {
    try {
      await audioRef.value.play()
    } catch {
      store.pause()
    }
  } else {
    audioRef.value.pause()
  }
})

watch(() => store.volume, (v) => {
  if (audioRef.value) {
    audioRef.value.volume = v
  }
})

async function fetchPlaylist() {
  loading.value = true
  error.value = ''

  try {
    const res = await getPlaylist(props.maxItems)
    const songs = res.data?.data ?? []
    store.setPlaylist(songs)
  } catch (err: unknown) {
    const msg =
      (err as any)?.response?.data?.message ||
      (err as any)?.message ||
      '加载歌曲列表失败'
    error.value = msg
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  store.setVolume(props.defaultVolume)
  if (audioRef.value) {
    audioRef.value.volume = props.defaultVolume
  }
  fetchPlaylist()
})

onUnmounted(() => {
  if (audioRef.value) {
    audioRef.value.pause()
    audioRef.value.removeAttribute('src')
    audioRef.value.load()
  }
})
</script>

<style scoped>
@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.cd-spin {
  animation: spin 8s linear infinite;
}
</style>