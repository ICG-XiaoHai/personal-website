<template>
  <section class="max-w-6xl mx-auto px-4">
    <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
      作品展示
      <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
    </h2>

    <LoadingSpinner v-if="loading" text="加载中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchProjects"
    />

    <EmptyState
      v-else-if="projects.length === 0"
      title="暂无作品"
    />

    <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
      <div
        v-for="project in projects"
        :key="project.id"
        class="bg-white dark:bg-slate-800 rounded-card shadow-card border border-slate-100 dark:border-slate-700 overflow-hidden hover:translate-y-[-4px] hover:shadow-card-hover transition-all duration-150"
      >
        <img
          v-if="project.coverImage"
          :src="project.coverImage"
          :alt="project.name"
          class="h-48 w-full object-cover"
        />
        <div
          v-else
          class="h-48 w-full bg-gradient-to-br from-primary/20 to-sky-200/20 dark:from-primary/10 dark:to-sky-300/10 flex items-center justify-center"
        >
          <svg class="w-12 h-12 text-primary/40 dark:text-primary/30" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
              d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
          </svg>
        </div>

        <div class="p-5">
          <h3 class="text-lg font-semibold text-slate-900 dark:text-slate-100 truncate">
            {{ project.name }}
          </h3>

          <p
            v-if="project.description"
            class="mt-2 text-sm text-slate-500 dark:text-slate-400 line-clamp-2"
          >
            {{ project.description }}
          </p>

          <div v-if="resolvedTechStack(project.techStack).length > 0" class="mt-3 flex flex-wrap gap-1.5">
            <NTag
              v-for="tech in resolvedTechStack(project.techStack)"
              :key="tech"
              size="small"
              :bordered="false"
            >
              {{ tech }}
            </NTag>
          </div>

          <div class="mt-4 flex items-center gap-3">
            <a
              v-if="project.projectUrl"
              :href="project.projectUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="inline-flex items-center gap-1 text-sm text-primary hover:text-sky-500 dark:text-sky-300 dark:hover:text-sky-200 transition-colors duration-150"
            >
              <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14" />
              </svg>
              演示
            </a>
            <a
              v-if="project.sourceUrl"
              :href="project.sourceUrl"
              target="_blank"
              rel="noopener noreferrer"
              class="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-700 dark:text-slate-400 dark:hover:text-slate-200 transition-colors duration-150"
            >
              <svg class="w-4 h-4" fill="currentColor" viewBox="0 0 24 24">
                <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
              </svg>
              源码
            </a>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NTag } from 'naive-ui'
import { getProjects } from '@/api/project'
import type { Project } from '@/types'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import EmptyState from '@/components/common/EmptyState.vue'

interface Props {
  maxItems?: number
}

const props = withDefaults(defineProps<Props>(), { maxItems: 6 })

const loading = ref(true)
const error = ref('')
const projects = ref<Project[]>([])

function resolvedTechStack(stack: string[] | null): string[] {
  if (!stack) return []
  if (Array.isArray(stack)) return stack
  try {
    const parsed = JSON.parse(stack)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

async function fetchProjects() {
  loading.value = true
  error.value = ''

  try {
    const res = await getProjects(props.maxItems)
    const data = res.data?.data
    projects.value = data ?? []
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载作品列表失败'
    error.value = msg
    projects.value = []
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProjects()
})
</script>