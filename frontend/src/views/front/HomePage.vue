<template>
  <div class="min-h-screen bg-slate-50 dark:bg-slate-900">
    <div v-if="loading" class="flex items-center justify-center min-h-screen">
      <LoadingSpinner text="加载中..." size="lg" />
    </div>

    <div v-else-if="error" class="flex items-center justify-center min-h-screen">
      <ErrorMessage :message="error" :retry="true" @retry="fetchData" />
    </div>

    <template v-else>
      <HeroBanner
        :avatar-url="siteConfig?.avatar_url"
        :site-title="siteConfig?.site_title"
        :site-description="siteConfig?.site_description"
      />

      <main class="max-w-6xl mx-auto px-4 py-8 md:py-12 space-y-8 md:space-y-16">
        <div
          v-for="(mod, index) in enabledModules"
          :key="mod.id"
          :ref="(el: unknown) => { setModuleRef(mod.moduleKey, el) }"
          class="transition-all duration-500 ease-out"
          :class="moduleVisible[mod.moduleKey] ? 'opacity-100 translate-y-0' : 'opacity-0 translate-y-8'"
          :style="{ transitionDelay: `${index * 100}ms` }"
        >
          <component
            :is="resolveComponent(mod.moduleKey)"
            v-bind="getModuleProps(mod)"
          />
        </div>
      </main>

      <AppFooter
        :copyright="siteConfig?.footer_copyright"
        :beian-info="siteConfig?.beian_info"
        :github-url="siteConfig?.github_url"
      />
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive, markRaw } from 'vue'
import { useIntersectionObserver } from '@vueuse/core'
import { getFrontendModules } from '@/api/module'
import { getSiteConfig } from '@/api/siteConfig'
import { parseExtraConfig } from '@/utils/moduleConfig'
import type { FrontendModuleConfig, SiteConfig } from '@/types'
import HeroBanner from '@/components/front/HeroBanner.vue'
import AboutMe from '@/components/front/AboutMe.vue'
import ArticleList from '@/components/front/ArticleList.vue'
import DateTimeWidget from '@/components/front/DateTimeWidget.vue'
import MusicPlayer from '@/components/front/MusicPlayer.vue'
import ProjectList from '@/components/front/ProjectList.vue'
import ContactForm from '@/components/front/ContactForm.vue'
import FriendLinks from '@/components/front/FriendLinks.vue'
import AppFooter from '@/components/common/AppFooter.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'

const loading = ref(true)
const error = ref('')
const modules = ref<FrontendModuleConfig[]>([])
const siteConfig = ref<SiteConfig | null>(null)

const moduleComponentMap = new Map<string, any>([
  ['show_about', markRaw(AboutMe)],
  ['show_blog', markRaw(ArticleList)],
  ['show_datetime', markRaw(DateTimeWidget)],
  ['show_projects', markRaw(ProjectList)],
  ['show_music_player', markRaw(MusicPlayer)],
  ['show_contact', markRaw(ContactForm)],
  ['show_friends', markRaw(FriendLinks)],
])

function resolveComponent(moduleKey: string) {
  const comp = moduleComponentMap.get(moduleKey)
  if (!comp) {
    console.warn(`[HomePage] Unknown moduleKey: ${moduleKey}`)
  }
  return comp || 'div'
}

const enabledModules = computed(() =>
  modules.value
    .filter(m => m.enabled)
    .sort((a, b) => a.sortOrder - b.sortOrder)
)

function getModuleProps(module: FrontendModuleConfig): Record<string, any> {
  switch (module.moduleKey) {
    case 'show_about':
      return {
        aboutContent: siteConfig.value?.about_content || '',
        extraConfig: module.extraConfig || {},
      }
    case 'show_blog':
      return {
        maxItems: module.extraConfig?.max_items || 6,
        showSummary: module.extraConfig?.show_summary ?? true,
      }
    case 'show_datetime':
      return {
        format: module.extraConfig?.format || 'YYYY-MM-DD HH:mm:ss',
      }
    case 'show_projects':
      return {
        maxItems: module.extraConfig?.max_items || 6,
      }
    case 'show_music_player':
      return {
        maxItems: module.extraConfig?.max_items || 6,
        defaultVolume: module.extraConfig?.default_volume ?? 0.6,
      }
    default:
      return {}
  }
}

const moduleRefs: Record<string, ReturnType<typeof ref<HTMLElement | null>>> = {}
const moduleVisible = reactive<Record<string, boolean>>({})

function setModuleRef(key: string, el: unknown) {
  if (moduleRefs[key]) {
    moduleRefs[key].value = el as HTMLElement | null
  }
}

const MODULE_KEYS = ['show_about', 'show_blog', 'show_datetime', 'show_projects', 'show_music_player', 'show_contact', 'show_friends']

MODULE_KEYS.forEach(key => {
  moduleVisible[key] = false
  moduleRefs[key] = ref<HTMLElement | null>(null)
  useIntersectionObserver(
    moduleRefs[key],
    ([{ isIntersecting }]) => {
      if (isIntersecting) {
        moduleVisible[key] = true
      }
    },
    { threshold: 0.1 }
  )
})



async function fetchData() {
  loading.value = true
  error.value = ''

  try {
    const [modulesRes, configRes] = await Promise.all([
      getFrontendModules(),
      getSiteConfig(),
    ])

    const rawModules = modulesRes.data?.data ?? []

    modules.value = rawModules.map((m: FrontendModuleConfig) => ({
      ...m,
      extraConfig: parseExtraConfig((m as any).extraConfig) || {},
    }))

    siteConfig.value = configRes.data?.data ?? null
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '页面加载失败，请稍后重试'
    error.value = msg
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>
