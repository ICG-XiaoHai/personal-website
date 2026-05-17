<template>
  <section class="max-w-6xl mx-auto px-4">
    <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
      最新文章
      <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
    </h2>

    <LoadingSpinner v-if="loading" text="加载中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchArticles"
    />

    <EmptyState
      v-else-if="articles.length === 0"
      title="暂无文章"
    />

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <article
        v-for="article in articles"
        :key="article.id"
        class="bg-white dark:bg-slate-800 rounded-card shadow-card border border-slate-100 dark:border-slate-700 overflow-hidden hover:translate-y-[-4px] hover:shadow-card-hover transition-all duration-150"
      >
        <router-link :to="`/article/${article.id}`">
          <img
            v-if="article.coverImage"
            :src="article.coverImage"
            :alt="article.title"
            class="h-48 w-full object-cover rounded-t-card"
          />
          <div
            v-else
            class="h-48 w-full bg-gradient-to-br from-primary/20 to-sky-200/20 dark:from-primary/10 dark:to-sky-300/10 flex items-center justify-center"
          >
            <svg class="w-12 h-12 text-primary/40 dark:text-primary/30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                d="M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z" />
            </svg>
          </div>
        </router-link>

        <div class="p-5">
          <router-link :to="`/article/${article.id}`">
            <h3 class="text-lg font-semibold text-slate-900 dark:text-slate-100 truncate hover:text-primary transition-colors duration-150">
              {{ article.title }}
            </h3>
          </router-link>

          <p
            v-if="showSummary && article.summary"
            class="mt-2 text-sm text-slate-500 dark:text-slate-400 line-clamp-2"
          >
            {{ article.summary }}
          </p>

          <div class="mt-4 flex justify-between items-center">
            <span class="text-xs text-slate-400 dark:text-slate-500">
              {{ formatDate(article.publishedAt) }}
            </span>
            <span
              v-if="article.categoryName"
              class="px-2.5 py-0.5 bg-primary/10 text-primary dark:bg-primary/20 dark:text-sky-300 rounded-full text-xs font-medium"
            >
              {{ article.categoryName }}
            </span>
          </div>
        </div>
      </article>
    </div>

    <div v-if="!loading && articles.length > 0" class="mt-10 text-center">
      <router-link
        to="/"
        class="inline-flex items-center gap-1.5 text-primary hover:text-sky-500 dark:text-sky-300 dark:hover:text-sky-200 text-sm font-medium transition-colors duration-150"
      >
        查看全部
        <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
        </svg>
      </router-link>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getArticles } from '@/api/article'
import type { ArticleSummary } from '@/types'
import { formatDateTime } from '@/utils/dateTime'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface Props {
  maxItems?: number
  showSummary?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  maxItems: 6,
  showSummary: true,
})

const loading = ref(true)
const error = ref('')
const articles = ref<ArticleSummary[]>([])

function formatDate(dateStr: string | null): string {
  if (!dateStr) return ''
  return formatDateTime(dateStr, 'YYYY-MM-DD')
}

async function fetchArticles() {
  loading.value = true
  error.value = ''

  try {
    const res = await getArticles({ page: 1, size: props.maxItems })
    const data = res.data?.data
    articles.value = data?.records ?? []
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载文章列表失败'
    error.value = msg
    articles.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchArticles()
})
</script>