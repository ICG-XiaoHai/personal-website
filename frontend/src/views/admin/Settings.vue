<template>
  <div>
    <PageHeader title="站点设置" />

    <LoadingSpinner v-if="loading" text="加载配置中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="loadConfig"
    />

    <div v-else>
      <NTabs v-model:value="activeTab" type="line" animated>
        <NTabPane name="basic" tab="基本信息">
          <div class="max-w-2xl mt-6 flex flex-col gap-5">
            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                站点标题
              </label>
              <NInput
                v-model:value="form.site_title"
                placeholder="请输入站点标题"
                :maxlength="100"
                show-count
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                站点描述
              </label>
              <NInput
                v-model:value="form.site_description"
                type="textarea"
                placeholder="请输入站点描述"
                :maxlength="300"
                show-count
                :autosize="{ minRows: 2, maxRows: 4 }"
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                站点关键词
              </label>
              <NInput
                v-model:value="form.site_keywords"
                placeholder="多个关键词用逗号分隔，如：个人博客,全栈,Java,Vue"
                :maxlength="200"
                show-count
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                头像 URL
              </label>
              <NInput
                v-model:value="form.avatar_url"
                placeholder="请输入头像图片 URL 地址"
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                GitHub 地址
              </label>
              <NInput
                v-model:value="form.github_url"
                placeholder="https://github.com/yourname"
              />
            </div>
          </div>
        </NTabPane>

        <NTabPane name="about" tab="关于页面">
          <div class="mt-6">
            <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
              关于内容（Markdown）
            </label>
            <p class="text-xs text-slate-400 dark:text-slate-500 mb-3">
              支持 Markdown 语法，可插入图片、链接、代码块等
            </p>
            <div class="w-full border border-slate-200 dark:border-slate-700 rounded-lg overflow-hidden">
              <MdEditor
                v-model="form.about_content"
                :language="'zh-CN'"
                :theme="isDark ? 'dark' : 'light'"
                style="height: 480px;"
              />
            </div>
          </div>
        </NTabPane>

        <NTabPane name="footer" tab="页脚">
          <div class="max-w-2xl mt-6 flex flex-col gap-5">
            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                页脚版权信息
              </label>
              <NInput
                v-model:value="form.footer_copyright"
                placeholder="如：© 2026 我的名字"
                :maxlength="100"
                show-count
              />
            </div>

            <div>
              <label class="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                备案信息
              </label>
              <NInput
                v-model:value="form.beian_info"
                placeholder="如：京ICP备12345678号"
                :maxlength="100"
                show-count
              />
            </div>
          </div>
        </NTabPane>
      </NTabs>

      <div class="mt-8 pt-6 border-t border-slate-200 dark:border-slate-700 flex justify-end">
        <NButton
          type="primary"
          size="large"
          :loading="saving"
          @click="saveConfig"
        >
          {{ saving ? '保存中...' : '保存设置' }}
        </NButton>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NTabs, NTabPane, NInput, NButton, useNotification } from 'naive-ui'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

import { getAdminSiteConfig, updateSiteConfig } from '@/api/siteConfig'
import { useNaiveTheme } from '@/composables/useNaiveTheme'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { SiteConfig } from '@/types'

const notification = useNotification()
const { isDark } = useNaiveTheme()

const loading = ref(true)
const error = ref<string | null>(null)
const saving = ref(false)
const activeTab = ref('basic')

const form = ref<SiteConfig>({
  site_title: '',
  site_description: '',
  site_keywords: '',
  avatar_url: '',
  github_url: '',
  about_content: '',
  footer_copyright: '',
  beian_info: '',
})

async function loadConfig(): Promise<void> {
  loading.value = true
  error.value = null

  try {
    const response = await getAdminSiteConfig()
    const data = response.data.data
    if (data) {
      form.value = {
        site_title: data.site_title || '',
        site_description: data.site_description || '',
        site_keywords: data.site_keywords || '',
        avatar_url: data.avatar_url || '',
        github_url: data.github_url || '',
        about_content: data.about_content || '',
        footer_copyright: data.footer_copyright || '',
        beian_info: data.beian_info || '',
      }
    }
  } catch (err: unknown) {
    error.value = (err as Error)?.message || '加载配置失败，请检查网络连接'
  } finally {
    loading.value = false
  }
}

async function saveConfig(): Promise<void> {
  saving.value = true

  try {
    const configs: Record<string, string> = {
      site_title: form.value.site_title,
      site_description: form.value.site_description,
      site_keywords: form.value.site_keywords,
      avatar_url: form.value.avatar_url,
      github_url: form.value.github_url,
      about_content: form.value.about_content,
      footer_copyright: form.value.footer_copyright,
      beian_info: form.value.beian_info,
    }

    await updateSiteConfig(configs)

    notification.success({
      title: '保存成功',
      description: '站点设置已更新',
      duration: 3000,
    })
  } catch (err: unknown) {
    notification.error({
      title: '保存失败',
      description: (err as Error)?.message || '保存配置失败，请稍后重试',
      duration: 5000,
    })
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadConfig()
})
</script>

<style scoped>
:deep(.n-tabs-nav) {
  border-bottom: 1px solid var(--n-border-color, #e2e8f0);
}
</style>