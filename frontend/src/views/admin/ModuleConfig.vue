<template>
  <div>
    <h2 class="text-xl font-bold text-slate-900 dark:text-slate-100 mb-6">模块配置</h2>

    <LoadingSpinner
      v-if="loading"
      text="正在加载模块..."
    />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      retry
      @retry="fetchModules"
    />

    <EmptyState
      v-else-if="sortedModules.length === 0"
      title="暂无模块配置"
      description="请先初始化模块数据"
    />

    <div v-else class="space-y-4">
      <n-card
        v-for="(mod, index) in sortedModules"
        :key="mod.moduleKey"
        size="small"
        :class="[
          'bg-white dark:bg-slate-900 transition-opacity',
          !mod.enabled && 'opacity-60',
        ]"
      >
        <div class="flex items-start gap-4">
          <div class="flex-1 min-w-0">
            <div class="flex items-center gap-3 mb-3">
              <span class="text-sm font-semibold text-slate-700 dark:text-slate-200">
                {{ moduleNameMap[mod.moduleKey] || mod.moduleKey }}
              </span>
              <n-switch
                v-model:value="mod.enabled"
                @update:value="() => autoSave(mod)"
              />
              <span class="text-xs text-slate-400 dark:text-slate-500">
                {{ mod.enabled ? '已启用' : '已禁用' }}
              </span>
            </div>

            <div class="mb-3">
              <label class="text-xs text-slate-500 dark:text-slate-400 block mb-1">模块标题</label>
              <n-input
                v-model:value="mod.title"
                :placeholder="defaultTitle(mod.moduleKey)"
                size="small"
                @blur="saveTitle(mod)"
              />
            </div>

            <div
              v-if="hasExtraConfig(mod.moduleKey)"
              class="border-t border-slate-100 dark:border-slate-800 pt-3"
            >
              <label class="text-xs text-slate-500 dark:text-slate-400 block mb-3">额外配置</label>

              <template v-if="mod.moduleKey === 'show_about'">
                <div class="space-y-2">
                  <n-checkbox
                    v-model:checked="mod.extraConfig.show_skills"
                    @update:checked="() => autoSave(mod)"
                  >
                    显示技能列表
                  </n-checkbox>
                  <n-checkbox
                    v-model:checked="mod.extraConfig.show_resume_download"
                    @update:checked="() => autoSave(mod)"
                  >
                    显示简历下载
                  </n-checkbox>
                </div>
              </template>

              <template v-else-if="mod.moduleKey === 'show_blog'">
                <div class="space-y-3">
                  <div class="flex items-center gap-3">
                    <span class="text-xs text-slate-500 dark:text-slate-400 w-20 shrink-0">最多显示</span>
                    <n-input-number
                      v-model:value="mod.extraConfig.max_items"
                      :min="1"
                      :max="20"
                      size="small"
                      style="width: 120px"
                      @update:value="() => autoSave(mod)"
                    />
                    <span class="text-xs text-slate-400 dark:text-slate-500">篇</span>
                  </div>
                  <n-checkbox
                    v-model:checked="mod.extraConfig.show_summary"
                    @update:checked="() => autoSave(mod)"
                  >
                    显示文章摘要
                  </n-checkbox>
                </div>
              </template>

              <template v-else-if="mod.moduleKey === 'show_datetime'">
                <div class="flex items-center gap-3">
                  <span class="text-xs text-slate-500 dark:text-slate-400 w-20 shrink-0">时间格式</span>
                  <n-select
                    v-model:value="mod.extraConfig.format"
                    :options="formatOptions"
                    size="small"
                    style="width: 220px"
                    @update:value="() => autoSave(mod)"
                  />
                </div>
              </template>

              <template v-else-if="mod.moduleKey === 'show_music_player'">
                <div class="space-y-3">
                  <n-checkbox
                    v-model:checked="mod.extraConfig.auto_play"
                    @update:checked="() => autoSave(mod)"
                  >
                    自动播放
                  </n-checkbox>
                  <div class="flex items-center gap-3">
                    <span class="text-xs text-slate-500 dark:text-slate-400 w-20 shrink-0">默认音量</span>
                    <div class="flex items-center gap-2 flex-1 max-w-[200px]">
                      <n-slider
                        v-model:value="mod.extraConfig.default_volume"
                        :min="0"
                        :max="1"
                        :step="0.1"
                        :tooltip="true"
                        :format-tooltip="(v: number) => `${Math.round(v * 100)}%`"
                        @update:value="() => autoSave(mod)"
                      />
                      <span class="text-xs text-slate-500 dark:text-slate-400 w-10 text-right">
                        {{ Math.round(mod.extraConfig.default_volume * 100) }}%
                      </span>
                    </div>
                  </div>
                </div>
              </template>

              <template v-else-if="mod.moduleKey === 'show_projects'">
                <div class="flex items-center gap-3">
                  <span class="text-xs text-slate-500 dark:text-slate-400 w-20 shrink-0">最多显示</span>
                  <n-input-number
                    v-model:value="mod.extraConfig.max_items"
                    :min="1"
                    :max="20"
                    size="small"
                    style="width: 120px"
                    @update:value="() => autoSave(mod)"
                  />
                  <span class="text-xs text-slate-400">个</span>
                </div>
              </template>

              <template v-else-if="mod.moduleKey === 'show_contact'">
                <n-checkbox
                  v-model:checked="mod.extraConfig.show_form"
                  @update:checked="() => autoSave(mod)"
                >
                  显示留言表单
                </n-checkbox>
              </template>
            </div>
          </div>

          <div class="flex flex-col gap-1 shrink-0 pt-1">
            <n-button
              size="tiny"
              quaternary
              :disabled="index === 0"
              aria-label="上移"
              @click="moveUp(index)"
            >
              <template #icon>
                <svg class="w-3 h-3" viewBox="0 0 12 12" fill="currentColor">
                  <path d="M6 3L10 9H2z" />
                </svg>
              </template>
            </n-button>
            <n-button
              size="tiny"
              quaternary
              :disabled="index === sortedModules.length - 1"
              aria-label="下移"
              @click="moveDown(index)"
            >
              <template #icon>
                <svg class="w-3 h-3" viewBox="0 0 12 12" fill="currentColor">
                  <path d="M6 9L2 3h8z" />
                </svg>
              </template>
            </n-button>
          </div>
        </div>
      </n-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import {
  NCard,
  NSwitch,
  NInput,
  NInputNumber,
  NCheckbox,
  NSelect,
  NSlider,
  NButton,
  useMessage,
  type SelectOption,
} from 'naive-ui'
import { getAdminModules, updateModule, updateModuleSort } from '@/api/module'
import { parseExtraConfig } from '@/utils/moduleConfig'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { FrontendModuleConfig } from '@/types'

const message = useMessage()

const loading = ref(true)
const error = ref('')
const modules = ref<FrontendModuleConfig[]>([])

const debounceTimers = new Map<string, ReturnType<typeof setTimeout>>()

const moduleNameMap: Record<string, string> = {
  show_banner: '横幅模块',
  show_about: '关于我模块',
  show_blog: '文章模块',
  show_datetime: '时间日期模块',
  show_music_player: '音乐播放器模块',
  show_projects: '作品模块',
  show_contact: '留言模块',
  show_friends: '友链模块',
}

const defaultTitleMap: Record<string, string> = {
  show_banner: '欢迎来到我的个人网站',
  show_about: '关于我',
  show_blog: '文章列表',
  show_datetime: '时间日期',
  show_music_player: '音乐播放器',
  show_projects: '作品展示',
  show_contact: '给我留言',
  show_friends: '友情链接',
}

const extraConfigKeys: Record<string, Record<string, any>> = {
  show_about: { show_skills: true, show_resume_download: false },
  show_blog: { max_items: 6, show_summary: true },
  show_datetime: { format: 'YYYY-MM-DD HH:mm:ss' },
  show_music_player: { auto_play: false, default_volume: 0.5 },
  show_projects: { max_items: 6 },
  show_contact: { show_form: true },
}

const formatOptions: SelectOption[] = [
  { label: 'YYYY-MM-DD HH:mm:ss', value: 'YYYY-MM-DD HH:mm:ss' },
  { label: 'YYYY-MM-DD', value: 'YYYY-MM-DD' },
  { label: 'HH:mm:ss', value: 'HH:mm:ss' },
]

const sortedModules = computed(() => {
  return [...modules.value].sort((a, b) => a.sortOrder - b.sortOrder)
})

function getDefaultExtraConfig(moduleKey: string): Record<string, any> {
  return { ...extraConfigKeys[moduleKey] } || {}
}

function defaultTitle(moduleKey: string): string {
  return defaultTitleMap[moduleKey] || ''
}

function hasExtraConfig(moduleKey: string): boolean {
  return moduleKey in extraConfigKeys
}

function autoSave(mod: FrontendModuleConfig) {
  const key = mod.moduleKey
  const previousEnabled = mod.enabled
  const previousExtraConfig = { ...mod.extraConfig }
  const existing = debounceTimers.get(key)
  if (existing) {
    clearTimeout(existing)
  }

  debounceTimers.set(
    key,
    setTimeout(async () => {
      debounceTimers.delete(key)
      try {
        await updateModule(key, {
          enabled: mod.enabled,
          extraConfig: mod.extraConfig,
        })
        message.success(`${moduleNameMap[key] || key} 已保存`)
      } catch (err: unknown) {
        mod.enabled = previousEnabled
        mod.extraConfig = previousExtraConfig
        const msg =
          (err as any)?.response?.data?.message ||
          (err as any)?.message ||
          '保存失败'
        message.error(msg)
      }
    }, 500)
  )
}

async function saveTitle(mod: FrontendModuleConfig) {
  const original = modules.value.find((m) => m.moduleKey === mod.moduleKey)
  if (original && original.title === mod.title) return

  try {
    await updateModule(mod.moduleKey, { title: mod.title })
    message.success('标题已保存')
  } catch (err: unknown) {
    const msg =
      (err as any)?.response?.data?.message ||
      (err as any)?.message ||
      '保存标题失败'
    message.error(msg)
    if (original) {
      mod.title = original.title
    }
  }
}

async function moveUp(index: number) {
  if (index === 0) return
  await swapSortOrders(index, index - 1)
}

async function moveDown(index: number) {
  const list = sortedModules.value
  if (index >= list.length - 1) return
  await swapSortOrders(index, index + 1)
}

async function swapSortOrders(a: number, b: number) {
  const list = sortedModules.value
  const itemA = list[a]
  const itemB = list[b]

  const tmpSort = itemA.sortOrder
  itemA.sortOrder = itemB.sortOrder
  itemB.sortOrder = tmpSort

  const orders = modules.value.map((m) => ({
    moduleKey: m.moduleKey,
    sortOrder:
      m.moduleKey === itemA.moduleKey
        ? itemA.sortOrder
        : m.moduleKey === itemB.moduleKey
          ? itemB.sortOrder
          : m.sortOrder,
  }))

  try {
    await updateModuleSort({ orders })
  } catch (err: unknown) {
    const tmp = itemA.sortOrder
    itemA.sortOrder = itemB.sortOrder
    itemB.sortOrder = tmp

    const msg =
      (err as any)?.response?.data?.message ||
      (err as any)?.message ||
      '排序更新失败'
    message.error(msg)
  }
}

async function fetchModules() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminModules()
    const data = res.data?.data ?? []
    modules.value = data.map((m: FrontendModuleConfig) => {
      const backendExtra = parseExtraConfig((m as any).extraConfig)
      return {
        ...m,
        enabled: !!(m as any).enabled,
        extraConfig: backendExtra && Object.keys(backendExtra).length > 0
          ? { ...getDefaultExtraConfig(m.moduleKey), ...backendExtra }
          : getDefaultExtraConfig(m.moduleKey),
      }
    })
  } catch (err: unknown) {
    const msg =
      (err as any)?.response?.data?.message ||
      (err as any)?.message ||
      '加载模块配置失败'
    error.value = msg
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchModules()
})
</script>