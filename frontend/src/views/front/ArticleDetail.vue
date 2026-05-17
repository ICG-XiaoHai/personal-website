<template>
  <div class="min-h-screen bg-slate-50 dark:bg-slate-900">
    <!-- 加载状态 -->
    <div v-if="loading" class="max-w-3xl mx-auto px-4">
      <LoadingSpinner text="加载文章..." size="lg" />
    </div>

    <!-- 错误状态 (404) -->
    <div v-else-if="notFound" class="max-w-3xl mx-auto px-4 py-16">
      <ErrorMessage message="文章不存在" />
      <div class="flex justify-center mt-4">
        <router-link
          to="/"
          class="inline-flex items-center gap-1.5 text-sm text-primary hover:text-primary/80 transition-colors"
        >
          <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          返回首页
        </router-link>
      </div>
    </div>

    <!-- 错误状态 (其他错误) -->
    <div v-else-if="error" class="max-w-3xl mx-auto px-4 py-16">
      <ErrorMessage :message="error" :retry="true" @retry="fetchArticle" />
    </div>

    <!-- 内容渲染 -->
    <template v-else-if="article">
      <!-- 文章头图 -->
      <div v-if="article.coverImage" class="w-full h-64 md:h-80 lg:h-96 overflow-hidden">
        <img
          :src="article.coverImage"
          :alt="article.title"
          class="w-full h-full object-cover"
        />
      </div>

      <!-- 主体区域：文章内容 + TOC -->
      <div class="max-w-6xl mx-auto px-4 py-8 lg:py-12">
        <div class="lg:grid lg:grid-cols-[1fr_240px] lg:gap-10">
          <!-- 文章内容列 -->
          <div class="min-w-0">
            <!-- 文章元数据 -->
            <header class="mb-8">
              <h1 class="text-3xl md:text-4xl font-bold text-slate-900 dark:text-slate-100 leading-tight">
                {{ article.title }}
              </h1>
              <div class="mt-4 flex flex-wrap items-center gap-3 text-sm text-slate-500 dark:text-slate-400">
                <time :datetime="article.publishedAt || article.createdAt">
                  {{ formatDate(article.publishedAt || article.createdAt) }}
                </time>
                <span v-if="article.categoryName" class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-primary/10 dark:bg-primary/20 text-primary text-xs font-medium">
                  {{ article.categoryName }}
                </span>
                <span class="inline-flex items-center gap-1">
                  <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" />
                  </svg>
                  {{ article.viewCount }} 阅读
                </span>
              </div>
              <div v-if="article.tags && article.tags.length > 0" class="mt-3 flex flex-wrap gap-2">
                <span
                  v-for="tag in article.tags"
                  :key="tag"
                  class="inline-flex px-2.5 py-0.5 rounded-md bg-slate-100 dark:bg-slate-800 text-xs text-slate-600 dark:text-slate-300"
                >
                  #{{ tag }}
                </span>
              </div>
            </header>

            <!-- 移动端 TOC 折叠面板 -->
            <details v-if="tocItems.length > 0" class="mb-8 lg:hidden bg-white dark:bg-slate-800 rounded-xl border border-slate-200 dark:border-slate-700">
              <summary class="px-4 py-3 cursor-pointer text-sm font-medium text-slate-700 dark:text-slate-300 select-none">
                目录
              </summary>
              <nav class="px-4 pb-3 border-t border-slate-100 dark:border-slate-700">
                <ul class="pt-3 space-y-1.5">
                  <li
                    v-for="item in tocItems"
                    :key="item.id"
                    :class="[
                      'text-sm transition-colors',
                      item.level === 3 ? 'pl-4' : '',
                      activeTocId === item.id
                        ? 'text-primary font-medium'
                        : 'text-slate-500 dark:text-slate-400 hover:text-slate-800 dark:hover:text-slate-200'
                    ]"
                  >
                    <a
                      :href="`#${item.id}`"
                      class="block py-0.5 truncate"
                      @click.prevent="scrollToHeading(item.id)"
                    >
                      {{ item.text }}
                    </a>
                  </li>
                </ul>
              </nav>
            </details>

            <!-- Markdown 渲染正文 -->
            <article
              class="bg-white dark:bg-slate-800 rounded-xl border border-slate-200 dark:border-slate-700 p-6 md:p-10"
            >
              <div
                ref="contentRef"
                class="prose prose-slate dark:prose-invert max-w-none
                  prose-headings:scroll-mt-24
                  prose-a:text-sky-600 dark:prose-a:text-primary prose-a:no-underline hover:prose-a:underline
                  prose-img:rounded-xl prose-img:shadow-md
                  prose-pre:bg-slate-900 dark:prose-pre:bg-slate-950
                  prose-code:text-primary prose-code:before:content-none prose-code:after:content-none
                  prose-blockquote:border-l-primary
                "
                v-html="html"
              ></div>
            </article>

            <!-- 上一篇 / 下一篇 导航 -->
            <nav v-if="article.prevArticle || article.nextArticle" class="mt-8 grid grid-cols-1 sm:grid-cols-2 gap-4">
              <router-link
                v-if="article.prevArticle"
                :to="`/article/${article.prevArticle.id}`"
                class="group flex items-start gap-3 p-4 rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:border-primary/30 dark:hover:border-primary/30 hover:shadow-md transition-all"
              >
                <svg class="w-5 h-5 mt-0.5 shrink-0 text-slate-400 dark:text-slate-500 group-hover:text-primary transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
                </svg>
                <div class="min-w-0">
                  <span class="text-xs text-slate-400 dark:text-slate-500">上一篇</span>
                  <p class="text-sm font-medium text-slate-700 dark:text-slate-300 group-hover:text-primary transition-colors truncate">
                    {{ article.prevArticle.title }}
                  </p>
                </div>
              </router-link>
              <div v-else class="hidden sm:block"></div>
              <router-link
                v-if="article.nextArticle"
                :to="`/article/${article.nextArticle.id}`"
                class="group flex items-start justify-end gap-3 p-4 rounded-xl bg-white dark:bg-slate-800 border border-slate-200 dark:border-slate-700 hover:border-primary/30 dark:hover:border-primary/30 hover:shadow-md transition-all sm:text-right"
              >
                <div class="min-w-0">
                  <span class="text-xs text-slate-400 dark:text-slate-500">下一篇</span>
                  <p class="text-sm font-medium text-slate-700 dark:text-slate-300 group-hover:text-primary transition-colors truncate">
                    {{ article.nextArticle.title }}
                  </p>
                </div>
                <svg class="w-5 h-5 mt-0.5 shrink-0 text-slate-400 dark:text-slate-500 group-hover:text-primary transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 5l7 7-7 7" />
                </svg>
              </router-link>
            </nav>
          </div>

          <!-- 桌面端 TOC 侧边栏 -->
          <aside v-if="tocItems.length > 0" class="hidden lg:block">
            <div class="sticky top-24">
              <h4 class="text-sm font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-4">
                目录
              </h4>
              <nav>
                <ul class="space-y-1.5">
                  <li
                    v-for="item in tocItems"
                    :key="item.id"
                    :class="[
                      'text-sm transition-colors',
                      item.level === 3 ? 'pl-4' : '',
                      activeTocId === item.id
                        ? 'text-primary font-medium'
                        : 'text-slate-500 dark:text-slate-400 hover:text-slate-800 dark:hover:text-slate-200'
                    ]"
                  >
                    <a
                      :href="`#${item.id}`"
                      class="block py-1 truncate transition-colors border-l-2 pl-3"
                      :class="activeTocId === item.id
                        ? 'border-primary'
                        : 'border-transparent hover:border-slate-300 dark:hover:border-slate-600'"
                      @click.prevent="scrollToHeading(item.id)"
                    >
                      {{ item.text }}
                    </a>
                  </li>
                </ul>
              </nav>
            </div>
          </aside>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getArticleDetail } from '@/api/article'
import { renderMarkdown } from '@/composables/useMarkdown'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { ArticleDetail as ArticleDetailType } from '@/types'

const route = useRoute()

const article = ref<ArticleDetailType | null>(null)
const loading = ref(true)
const notFound = ref(false)
const error = ref('')
const contentRef = ref<HTMLElement | null>(null)
const activeTocId = ref('')
const html = ref('')

interface TocItem {
  id: string
  text: string
  level: number
}

const tocItems = ref<TocItem[]>([])

let observer: IntersectionObserver | null = null

function formatDate(dateStr: string): string {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function buildTocFromDom(): TocItem[] {
  if (!contentRef.value) return []
  const headings = contentRef.value.querySelectorAll('h2, h3')
  const items: TocItem[] = []
  headings.forEach((heading, index) => {
    const id = heading.id || `heading-${index}`
    if (!heading.id) {
      heading.id = id
    }
    items.push({
      id,
      text: heading.textContent || '',
      level: heading.tagName === 'H2' ? 2 : 3,
    })
  })
  return items
}

function scrollToHeading(id: string) {
  const el = document.getElementById(id)
  if (el) {
    el.scrollIntoView({ behavior: 'smooth' })
  }
}

function setupObserver() {
  if (!contentRef.value) return

  const headings = contentRef.value.querySelectorAll('h2, h3')
  if (headings.length === 0) return

  observer = new IntersectionObserver(
    (entries) => {
      for (const entry of entries) {
        if (entry.isIntersecting) {
          activeTocId.value = entry.target.id
          break
        }
      }
    },
    {
      rootMargin: '-80px 0px -60% 0px',
      threshold: 0.1,
    }
  )

  headings.forEach((heading) => {
    observer!.observe(heading)
  })
}

function cleanupObserver() {
  if (observer) {
    observer.disconnect()
    observer = null
  }
}

async function fetchArticle() {
  const id = Number(route.params.id)
  if (!id || isNaN(id)) {
    notFound.value = true
    loading.value = false
    return
  }

  loading.value = true
  notFound.value = false
  error.value = ''

  try {
    const res = await getArticleDetail(id)
    const data = res.data.data
    if (!data) {
      notFound.value = true
    } else {
      article.value = data
      const rawHtml = renderMarkdown(data.content)
      html.value = rawHtml

      await nextTick()
      tocItems.value = buildTocFromDom()
      setupObserver()
    }
  } catch (err: any) {
    if (err?.response?.status === 404) {
      notFound.value = true
    } else {
      error.value = err?.response?.data?.message || err?.message || '加载文章失败，请稍后重试'
    }
  } finally {
    loading.value = false
  }
}

watch(
  () => route.params.id,
  () => {
    cleanupObserver()
    fetchArticle()
  }
)

onMounted(() => {
  fetchArticle()
})

onBeforeUnmount(() => {
  cleanupObserver()
})
</script>