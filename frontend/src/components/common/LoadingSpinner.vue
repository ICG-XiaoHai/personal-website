<template>
  <div class="flex flex-col items-center justify-center py-12" :class="sizeClass">
    <div
      class="animate-spin rounded-full border-2 border-slate-200 dark:border-slate-700 border-t-primary"
      :class="spinnerClass"
    ></div>
    <p v-if="text" class="mt-4 text-sm text-slate-500 dark:text-slate-400">{{ text }}</p>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  text?: string
  size?: 'sm' | 'md' | 'lg'
}>(), {
  size: 'md',
})

const sizeClass = computed(() => {
  switch (props.size) {
    case 'sm': return 'py-6'
    case 'lg': return 'py-20'
    default: return 'py-12'
  }
})

const spinnerClass = computed(() => {
  switch (props.size) {
    case 'sm': return 'w-6 h-6'
    case 'lg': return 'w-12 h-12'
    default: return 'w-8 h-8'
  }
})
</script>
