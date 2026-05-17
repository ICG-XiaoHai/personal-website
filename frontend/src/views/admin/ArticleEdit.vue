<template>
  <div class="article-edit">
    <PageHeader
      :title="isEditMode ? '编辑文章' : '新建文章'"
      action-text="返回列表"
      :action-route="'/admin/articles'"
    />

    <!-- Loading state for edit mode -->
    <LoadingSpinner v-if="loadingArticle" text="正在加载文章..." />

    <div v-else class="max-w-4xl">
      <n-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-placement="top"
        require-mark-placement="left"
        size="large"
      >
        <!-- Title -->
        <n-form-item path="title" label="文章标题" required>
          <n-input
            v-model:value="form.title"
            placeholder="请输入文章标题"
            :maxlength="200"
            show-count
            @update:value="markDirty"
          />
        </n-form-item>

        <!-- Summary -->
        <n-form-item path="summary" label="文章摘要">
          <n-input
            v-model:value="form.summary"
            type="textarea"
            placeholder="文章摘要（可选）"
            :maxlength="500"
            show-count
            :autosize="{ minRows: 2, maxRows: 4 }"
            @update:value="markDirty"
          />
        </n-form-item>

        <!-- Category -->
        <n-form-item path="categoryId" label="文章分类">
          <n-select
            v-model:value="form.categoryId"
            :options="categoryOptions"
            placeholder="选择分类（可选）"
            clearable
            :loading="loadingCategories"
            @update:value="markDirty"
          />
        </n-form-item>

        <!-- Tags -->
        <n-form-item path="tags" label="标签">
          <n-input
            v-model:value="form.tags"
            placeholder="逗号分隔, 如: Java,Spring"
            @update:value="markDirty"
          />
        </n-form-item>

        <!-- Cover Image -->
        <n-form-item path="coverImage" label="封面图片">
          <div class="flex flex-col gap-3 w-full">
            <div class="flex items-center gap-3">
              <n-input
                v-model:value="form.coverImage"
                placeholder="图片 URL 地址"
                class="flex-1"
                @update:value="markDirty"
              />
              <n-button
                :loading="uploadingCover"
                @click="triggerFileInput"
              >
                上传图片
              </n-button>
              <input
                ref="fileInputRef"
                type="file"
                accept="image/jpeg,image/png,image/webp"
                style="display: none"
                @change="handleFileChange"
              />
            </div>
            <n-image
              v-if="form.coverImage"
              :src="form.coverImage"
              alt="封面预览"
              width="200"
              class="rounded-lg overflow-hidden border border-slate-200 dark:border-slate-700"
              fallback-src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 120'%3E%3Crect fill='%23e2e8f0' width='200' height='120'/%3E%3Ctext x='100' y='65' text-anchor='middle' fill='%2394a3b8' font-size='14'%3E暂无图片%3C/text%3E%3C/svg%3E"
            />
          </div>
        </n-form-item>

        <!-- Status -->
        <n-form-item path="status" label="发布状态">
          <n-radio-group v-model:value="form.status" @update:value="markDirty">
            <n-radio :value="0">草稿</n-radio>
            <n-radio :value="1">发布</n-radio>
          </n-radio-group>
        </n-form-item>

        <!-- Is Top -->
        <n-form-item path="isTop" label="置顶">
          <n-switch v-model:value="form.isTop" @update:value="markDirty" />
          <span class="ml-3 text-sm text-slate-500 dark:text-slate-400">
            {{ form.isTop ? '已置顶，将显示在列表最前面' : '未置顶' }}
          </span>
        </n-form-item>

        <!-- Content (Markdown Editor) -->
        <n-form-item path="content" label="文章内容" required>
          <div class="w-full border border-slate-200 dark:border-slate-700 rounded-lg overflow-hidden">
            <MdEditor
              v-model="form.content"
              :language="'zh-CN'"
              :theme="isDark ? 'dark' : 'light'"
              style="height: 500px;"
              @on-change="markDirty"
            />
          </div>
        </n-form-item>

        <!-- Action Buttons -->
        <div class="flex items-center gap-3 pt-4 border-t border-slate-200 dark:border-slate-700">
          <n-button
            type="primary"
            size="large"
            :loading="submitting"
            @click="handleSubmit"
          >
            {{ submitting ? '保存中...' : (isEditMode ? '更新文章' : '发布文章') }}
          </n-button>
          <n-button
            size="large"
            :disabled="submitting"
            @click="handleCancel"
          >
            取消
          </n-button>
        </div>
      </n-form>
    </div>

    <!-- Unsaved changes confirmation modal -->
    <n-modal v-model:show="showLeaveModal" preset="dialog" title="未保存的更改">
      <template #default>
        <p>你有未保存的更改，确定要离开此页面吗？</p>
      </template>
      <template #action>
        <n-space>
          <n-button @click="stayOnPage">继续编辑</n-button>
          <n-button type="warning" @click="confirmLeave">离开页面</n-button>
        </n-space>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute, onBeforeRouteLeave, type NavigationGuardNext, type RouteLocationNormalized } from 'vue-router'
import {
  NForm,
  NFormItem,
  NInput,
  NSelect,
  NRadioGroup,
  NRadio,
  NSwitch,
  NButton,
  NSpace,
  NImage,
  NModal,
  useMessage,
  useNotification,
  type FormInst,
  type FormRules,
  type FormItemRule
} from 'naive-ui'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

import { getAdminArticleDetail, createArticle, updateArticle } from '@/api/article'
import { getCategories } from '@/api/category'
import { uploadFile } from '@/api/upload'
import { useDarkMode } from '@/composables/useDarkMode'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import type { ArticleForm, ArticleDetail, Category } from '@/types'

// ---------- Composables ----------
const router = useRouter()
const route = useRoute()
const message = useMessage()
const notification = useNotification()
const { isDark } = useDarkMode()

// ---------- State ----------
const formRef = ref<FormInst | null>(null)
const loadingArticle = ref(false)
const loadingCategories = ref(false)
const submitting = ref(false)
const uploadingCover = ref(false)
const fileInputRef = ref<HTMLInputElement | null>(null)

// Dirty tracking
const isDirty = ref(false)
const initialFormJson = ref<string>('')

// Leave confirmation modal
const showLeaveModal = ref(false)
let pendingLeaveNext: NavigationGuardNext | null = null
let pendingLeaveTo: RouteLocationNormalized | null = null

// ---------- Computed ----------
const articleId = computed<string | null>(() => {
  const id = route.params.id
  if (Array.isArray(id)) return id[0] ?? null
  return id ?? null
})

const isEditMode = computed(() => !!articleId.value)

// ---------- Form Model ----------
const form = ref<ArticleForm>({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  status: 0,
  categoryId: undefined,
  tags: '',
  isTop: false,
})

// ---------- Category Options ----------
const categoryOptions = ref<{ label: string; value: number }[]>([])

// ---------- Form Validation Rules ----------
const rules: FormRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { max: 200, message: '标题不能超过 200 个字符', trigger: 'blur' },
  ],
  content: [
    {
      required: true,
      message: '请输入文章内容',
      trigger: 'blur',
      validator: (_rule: FormItemRule, value: string) => {
        if (!value || value.trim() === '') {
          return new Error('请输入文章内容')
        }
        return true
      },
    },
  ],
  summary: [
    { max: 500, message: '摘要不能超过 500 个字符', trigger: 'blur' },
  ],
}

// ---------- Dirty Tracking ----------
function markDirty(): void {
  isDirty.value = originalFormChanged()
}

function originalFormChanged(): boolean {
  return JSON.stringify(form.value) !== initialFormJson.value
}

function resetDirtyState(): void {
  initialFormJson.value = JSON.stringify(form.value)
  isDirty.value = false
}

// ---------- Data Fetching ----------
async function fetchCategories(): Promise<void> {
  loadingCategories.value = true
  try {
    const response = await getCategories()
    const categories: Category[] = response.data.data
    categoryOptions.value = categories.map((cat) => ({
      label: cat.name,
      value: cat.id,
    }))
  } catch (err: unknown) {
    message.error('加载分类失败: ' + ((err as any)?.message || '未知错误'))
  } finally {
    loadingCategories.value = false
  }
}

async function fetchArticle(): Promise<void> {
  if (!articleId.value) return

  loadingArticle.value = true
  try {
    const response = await getAdminArticleDetail(Number(articleId.value))
    const article = response.data.data as ArticleDetail & { status: number }

    form.value = {
      title: article.title || '',
      summary: article.summary || '',
      content: article.content || '',
      coverImage: article.coverImage || '',
      status: article.status ?? 0,
      categoryId: article.categoryId ?? undefined,
      tags: Array.isArray(article.tags) ? article.tags.join(',') : (article.tags || ''),
      isTop: article.isTop ?? false,
    }

    resetDirtyState()
  } catch (err: unknown) {
    message.error('加载文章失败: ' + ((err as any)?.message || '未知错误'))
    router.push('/admin/articles')
  } finally {
    loadingArticle.value = false
  }
}

// ---------- Image Upload ----------
function triggerFileInput(): void {
  fileInputRef.value?.click()
}

async function handleFileChange(event: Event): Promise<void> {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  const allowedTypes = ['image/jpeg', 'image/png', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    notification.error({ title: '格式错误', description: '仅支持 JPG、PNG、WebP 格式的图片' })
    input.value = ''
    return
  }

  if (file.size > 5 * 1024 * 1024) {
    notification.error({ title: '文件过大', description: '图片大小不能超过 5MB' })
    input.value = ''
    return
  }

  uploadingCover.value = true
  try {
    const response = await uploadFile(file, 'image')
    const result = response.data.data
    form.value.coverImage = result.url
    markDirty()
    notification.success({ title: '上传成功', description: '封面图片已更新' })
  } catch (err: unknown) {
    notification.error({ title: '上传失败', description: (err as any)?.message || '未知错误' })
  } finally {
    uploadingCover.value = false
    input.value = ''
  }
}

// ---------- Submit ----------
async function handleSubmit(): Promise<void> {
  // Validate form
  try {
    await formRef.value?.validate()
  } catch {
    message.warning('请填写必填项：标题和内容')
    return
  }

  // Additional content validation (empty markdown)
  if (!form.value.content || form.value.content.trim() === '') {
    message.warning('请输入文章内容')
    return
  }

  submitting.value = true

  const payload = { ...form.value, categoryId: form.value.categoryId ?? undefined }

  try {
    if (isEditMode.value) {
      await updateArticle(Number(articleId.value), payload)
      message.success('文章更新成功')
    } else {
      await createArticle(payload)
      message.success('文章发布成功')
    }
    resetDirtyState()
    router.push('/admin/articles')
  } catch (err: unknown) {
    message.error('保存失败: ' + ((err as any)?.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

// ---------- Cancel ----------
function handleCancel(): void {
  if (isDirty.value) {
    showLeaveModal.value = true
    pendingLeaveTo = null
    pendingLeaveNext = null
    // We need a synthetic "next" for the modal flow
    return
  }
  router.push('/admin/articles')
}

// ---------- Modal actions ----------
function stayOnPage(): void {
  showLeaveModal.value = false
  if (pendingLeaveNext) {
    pendingLeaveNext(false)
    pendingLeaveNext = null
    pendingLeaveTo = null
  }
}

function confirmLeave(): void {
  showLeaveModal.value = false
  if (pendingLeaveNext) {
    pendingLeaveNext()
    pendingLeaveNext = null
    pendingLeaveTo = null
  } else {
    // Direct cancel case
    router.push('/admin/articles')
  }
}

// ---------- Route Leave Guard ----------
onBeforeRouteLeave((to, from, next) => {
  // Always allow leaving after successful submit (dirty already reset)
  if (!isDirty.value) {
    next()
    return
  }

  // Check if form actually changed compared to initial state
  if (!originalFormChanged()) {
    next()
    return
  }

  // Show confirmation
  pendingLeaveNext = next
  pendingLeaveTo = to
  showLeaveModal.value = true
})

// ---------- Lifecycle ----------
onMounted(async () => {
  await fetchCategories()

  if (isEditMode.value) {
    await fetchArticle()
  } else {
    // In create mode, capture initial form state
    resetDirtyState()
  }
})
</script>

<style scoped>
.article-edit {
  @apply pb-8;
}
</style>
