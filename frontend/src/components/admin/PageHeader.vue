<template>
  <div class="flex items-center justify-between mb-6">
    <h1 class="text-2xl font-bold text-slate-900 dark:text-slate-100">{{ title }}</h1>
    <router-link
      v-if="actionText && actionRoute"
      :to="actionRoute"
      class="btn-primary"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
      </svg>
      {{ actionText }}
    </router-link>
    <button
      v-else-if="actionText"
      class="btn-primary"
      @click="$emit('action')"
    >
      <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
      </svg>
      {{ actionText }}
    </button>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  actionText?: string
  actionRoute?: string
}>()

defineEmits<{
  action: []
}>()
</script>
