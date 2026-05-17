<template>
  <div>
    <PageHeader title="仪表盘" />

    <LoadingSpinner v-if="loading" text="加载统计数据..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchStats"
    />

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div class="stats-card">
        <div class="stats-card-accent accent-blue"></div>
        <div class="stats-card-body">
          <div class="stats-card-icon icon-blue">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M19 20H5a2 2 0 01-2-2V6a2 2 0 012-2h10a2 2 0 012 2v1m2 13a2 2 0 01-2-2V7m2 13a2 2 0 002-2V9a2 2 0 00-2-2h-2m-4-3H9M7 16h6M7 8h6v4H7V8z" />
            </svg>
          </div>
          <div>
            <p class="stats-card-label">文章总数</p>
            <p class="stats-card-value">{{ stats.articleCount }}</p>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-card-accent accent-green"></div>
        <div class="stats-card-body">
          <div class="stats-card-icon icon-green">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
            </svg>
          </div>
          <div>
            <p class="stats-card-label">作品总数</p>
            <p class="stats-card-value">{{ stats.projectCount }}</p>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-card-accent accent-orange"></div>
        <div class="stats-card-body">
          <div class="stats-card-icon icon-orange">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
            </svg>
          </div>
          <div>
            <p class="stats-card-label">待审留言</p>
            <p class="stats-card-value">{{ stats.pendingMessageCount }}</p>
          </div>
        </div>
      </div>

      <div class="stats-card">
        <div class="stats-card-accent accent-purple"></div>
        <div class="stats-card-body">
          <div class="stats-card-icon icon-purple">
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
          </div>
          <div>
            <p class="stats-card-label">最后登录</p>
            <p class="stats-card-value text-base">{{ formattedLastLogin }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import { getStats } from '@/api/dashboard'
import { formatDateTime } from '@/utils/dateTime'
import type { DashboardData } from '@/types'

const loading = ref(true)
const error = ref('')
const stats = ref<DashboardData>({
  articleCount: 0,
  projectCount: 0,
  pendingMessageCount: 0,
  lastLoginTime: '',
})

const formattedLastLogin = computed(() => {
  if (!stats.value.lastLoginTime) return '-'
  return formatDateTime(stats.value.lastLoginTime)
})

async function fetchStats() {
  loading.value = true
  error.value = ''

  try {
    const res = await getStats()
    const data = res.data?.data
    if (data) {
      stats.value = data
    }
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载统计数据失败'
    error.value = msg
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.stats-card {
  @apply relative bg-white dark:bg-slate-800 rounded-xl shadow-sm hover:shadow-md transition-shadow duration-200 overflow-hidden;
}

.stats-card-accent {
  @apply absolute top-0 left-0 right-0 h-1;
}

.accent-blue {
  @apply bg-sky-500;
}

.accent-green {
  @apply bg-emerald-500;
}

.accent-orange {
  @apply bg-amber-500;
}

.accent-purple {
  @apply bg-violet-500;
}

.stats-card-body {
  @apply flex items-center gap-4 p-6 pt-5;
}

.stats-card-icon {
  @apply w-12 h-12 rounded-xl flex items-center justify-center flex-shrink-0;
}

.icon-blue {
  @apply bg-sky-50 dark:bg-sky-500/10 text-sky-600 dark:text-sky-400;
}

.icon-green {
  @apply bg-emerald-50 dark:bg-emerald-500/10 text-emerald-600 dark:text-emerald-400;
}

.icon-orange {
  @apply bg-amber-50 dark:bg-amber-500/10 text-amber-600 dark:text-amber-400;
}

.icon-purple {
  @apply bg-violet-50 dark:bg-violet-500/10 text-violet-600 dark:text-violet-400;
}

.stats-card-label {
  @apply text-sm text-slate-500 dark:text-slate-400;
}

.stats-card-value {
  @apply mt-1 text-2xl font-bold text-slate-900 dark:text-slate-100;
}
</style>