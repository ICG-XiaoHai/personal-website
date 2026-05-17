<template>
  <div class="bg-white dark:bg-slate-800 rounded-card shadow-card p-6 md:p-8 max-w-md mx-auto text-center transition-colors duration-300 animate-fade-in-up">
    <div class="flex items-center justify-center gap-3 mb-4">
      <svg class="w-6 h-6 text-primary shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
        <circle cx="12" cy="12" r="10" />
        <polyline points="12 6 12 12 16 14" />
      </svg>
      <span class="text-sm text-slate-500 dark:text-slate-400 font-medium tracking-wide uppercase">当前时间</span>
    </div>
    <p class="text-3xl md:text-4xl font-mono tabular-nums font-light text-slate-800 dark:text-slate-100 tracking-wide">
      {{ timeStr }}
    </p>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'

interface Props {
  format?: string
}

const props = withDefaults(defineProps<Props>(), {
  format: 'YYYY-MM-DD HH:mm:ss',
})

const timeStr = ref('')
let timer: ReturnType<typeof setInterval> | null = null

function pad(num: number): string {
  return num.toString().padStart(2, '0')
}

function formatTime(date: Date, fmt: string): string {
  const year = date.getFullYear()
  const month = pad(date.getMonth() + 1)
  const day = pad(date.getDate())
  const hours = pad(date.getHours())
  const minutes = pad(date.getMinutes())
  const seconds = pad(date.getSeconds())

  return fmt
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

function updateTime() {
  timeStr.value = formatTime(new Date(), props.format)
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})

watch(() => props.format, () => {
  updateTime()
})
</script>