<template>
  <div class="flex flex-col items-center justify-center py-16 text-center">
    <div class="w-20 h-20 mb-6 rounded-full bg-primary/10 dark:bg-primary/15 flex items-center justify-center ring-1 ring-primary/20">
      <svg class="w-10 h-10 text-primary/50 dark:text-primary/40" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
          d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4" />
      </svg>
    </div>
    <h3 class="text-lg font-medium text-slate-700 dark:text-slate-300">{{ title }}</h3>
    <p v-if="description" class="mt-2 text-sm text-slate-500 dark:text-slate-400 max-w-sm">{{ description }}</p>
    <router-link
      v-if="actionText && actionRoute"
      :to="actionRoute"
      class="mt-6 btn-primary"
    >
      {{ actionText }}
    </router-link>
    <button
      v-else-if="actionText && !actionRoute"
      @click="$emit('action')"
      class="mt-6 btn-primary"
    >
      {{ actionText }}
    </button>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  description?: string
  actionText?: string
  actionRoute?: string
}>()

defineEmits<{
  action: []
}>()
</script>
