<template>
  <div class="flex flex-col items-center justify-center py-12 text-center">
    <div class="w-16 h-16 mb-4 rounded-full bg-red-50 dark:bg-red-900/20 flex items-center justify-center ring-1 ring-red-200 dark:ring-red-800/30">
      <svg class="w-8 h-8 text-red-400 dark:text-red-300" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
          d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-2.5L13.732 4c-.77-.833-1.964-.833-2.732 0L4.082 16.5c-.77.833.192 2.5 1.732 2.5z" />
      </svg>
    </div>
    <p class="text-sm text-slate-600 dark:text-slate-400">{{ message }}</p>
    <button
      v-if="retry"
      @click="$emit('retry')"
      class="mt-4 btn-primary text-sm gap-1.5"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15" />
      </svg>
      重试
    </button>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  message: string
  retry?: boolean
}>()

defineEmits<{
  retry: []
}>()
</script>
