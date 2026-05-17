<template>
  <section class="max-w-6xl mx-auto px-4">
    <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
      友情链接
      <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
    </h2>

    <LoadingSpinner v-if="loading" text="加载中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchFriends"
    />

    <EmptyState
      v-else-if="friends.length === 0"
      title="暂无友链数据"
      description="站长还没有添加任何友链"
    />

    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
      <a
        v-for="friend in friends"
        :key="friend.id"
        :href="friend.url"
        target="_blank"
        rel="noopener noreferrer"
        class="bg-white dark:bg-slate-800 rounded-card shadow-card border border-slate-100 dark:border-slate-700 overflow-hidden hover:translate-y-[-4px] hover:shadow-card-hover transition-all duration-150 cursor-pointer flex items-center p-5 gap-4"
      >
        <img
          v-if="friend.avatar"
          :src="friend.avatar"
          :alt="friend.name"
          class="w-16 h-16 rounded-full object-cover flex-shrink-0"
        />
        <div
          v-else
          class="w-16 h-16 rounded-full flex-shrink-0 bg-gradient-to-br from-primary/30 to-sky-300/30 dark:from-primary/20 dark:to-sky-400/20 flex items-center justify-center"
        >
          <svg class="w-7 h-7 text-primary/60 dark:text-primary/40" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
              d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1" />
          </svg>
        </div>

        <div class="min-w-0">
          <h3 class="text-lg font-semibold text-slate-900 dark:text-slate-100 truncate">
            {{ friend.name }}
          </h3>
          <p
            v-if="friend.description"
            class="mt-1 text-sm text-slate-500 dark:text-slate-400 line-clamp-2"
          >
            {{ friend.description }}
          </p>
        </div>
      </a>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getFriends } from '@/api/friend'
import type { Friend } from '@/types'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const loading = ref(true)
const error = ref('')
const friends = ref<Friend[]>([])

async function fetchFriends() {
  loading.value = true
  error.value = ''

  try {
    const res = await getFriends()
    const data = res.data?.data
    friends.value = data ?? []
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载友链列表失败'
    error.value = msg
    friends.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchFriends()
})
</script>