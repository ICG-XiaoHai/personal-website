<template>
  <section class="max-w-6xl mx-auto px-4">
    <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
      给我留言
      <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
    </h2>

    <div class="bg-white dark:bg-slate-800 rounded-card shadow-card p-6 md:p-8 mb-8">
      <n-form ref="formRef" :model="form" :rules="rules">
        <n-form-item path="name">
          <n-input
            v-model:value="form.name"
            placeholder="请输入您的姓名"
            :disabled="submitting"
          />
        </n-form-item>
        <n-form-item path="email">
          <n-input
            v-model:value="form.email"
            placeholder="请输入您的邮箱"
            :disabled="submitting"
          />
        </n-form-item>
        <n-form-item path="content">
          <n-input
            v-model:value="form.content"
            type="textarea"
            placeholder="请输入留言内容"
            :maxlength="2000"
            show-count
            :disabled="submitting"
            :autosize="{ minRows: 4, maxRows: 8 }"
          />
        </n-form-item>
        <n-form-item>
          <n-button
            type="primary"
            :loading="submitting"
            @click="handleSubmit"
          >
            提交留言
          </n-button>
        </n-form-item>
      </n-form>
    </div>

    <h3 class="relative mb-6 text-xl font-semibold text-slate-800 dark:text-slate-200">
      最新留言
      <span class="absolute -bottom-1 left-0 w-8 h-0.5 bg-primary rounded-full"></span>
    </h3>

    <LoadingSpinner v-if="loading" text="加载留言中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchMessages"
    />

    <EmptyState
      v-else-if="messages.length === 0"
      title="暂无留言"
      description="快来成为第一个留言的人吧"
    />

    <div v-else class="space-y-4">
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="bg-white dark:bg-slate-800 rounded-card shadow-card border border-slate-100 dark:border-slate-700 p-5"
      >
        <div class="flex items-start gap-3">
          <div class="w-10 h-10 rounded-full bg-gradient-to-br from-primary/30 to-sky-300/30 dark:from-primary/20 dark:to-sky-400/20 flex items-center justify-center flex-shrink-0">
            <span class="text-sm font-semibold text-primary/70 dark:text-primary/50">
              {{ msg.name.charAt(0).toUpperCase() }}
            </span>
          </div>
          <div class="min-w-0 flex-1">
            <div class="flex items-center gap-2">
              <span class="text-sm font-semibold text-slate-800 dark:text-slate-200">
                {{ msg.name }}
              </span>
              <span class="text-xs text-slate-400 dark:text-slate-500">
                {{ formatTime(msg.createdAt) }}
              </span>
            </div>
            <p class="mt-2 text-sm text-slate-600 dark:text-slate-300 leading-relaxed whitespace-pre-wrap">
              {{ msg.content }}
            </p>

            <div
              v-if="msg.replyContent"
              class="mt-3 pl-4 border-l-2 border-primary/40 dark:border-primary/30"
            >
              <div class="flex items-center gap-2 mb-1">
                <span class="text-xs font-medium text-primary dark:text-sky-400">站长回复</span>
                <span v-if="msg.repliedAt" class="text-xs text-slate-400 dark:text-slate-500">
                  {{ formatTime(msg.repliedAt) }}
                </span>
              </div>
              <p class="text-sm text-slate-500 dark:text-slate-400 leading-relaxed">
                {{ msg.replyContent }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <div v-if="hasMore" class="text-center pt-2">
        <button
          class="px-6 py-2 text-sm text-primary hover:text-sky-500 dark:text-sky-300 dark:hover:text-sky-200 border border-primary/30 dark:border-primary/20 rounded-lg hover:border-primary dark:hover:border-sky-300 transition-colors duration-150"
          @click="loadMore"
        >
          加载更多
        </button>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { NForm, NFormItem, NInput, NButton, useMessage, type FormInst, type FormRules } from 'naive-ui'
import { submitContact, getPublicMessages } from '@/api/contact'
import type { ContactForm as ContactFormType, ContactMessage } from '@/types'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import EmptyState from '@/components/common/EmptyState.vue'

const message = useMessage()

const formRef = ref<FormInst | null>(null)
const submitting = ref(false)

const form = ref<ContactFormType>({
  name: '',
  email: '',
  content: '',
})

const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

const rules: FormRules = {
  name: [
    { required: true, message: '请输入您的姓名', trigger: 'blur' },
    { max: 20, message: '姓名不能超过20个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入您的邮箱', trigger: 'blur' },
    { pattern: emailRegex, message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
  content: [
    { required: true, message: '请输入留言内容', trigger: 'blur' },
    { max: 2000, message: '留言内容不能超过2000个字符', trigger: 'blur' },
  ],
}

const loading = ref(true)
const error = ref('')
const messages = ref<ContactMessage[]>([])

const currentPage = ref(1)
const totalPages = ref(0)
const hasMore = ref(false)
const PAGE_SIZE = 10

function formatTime(dateStr: string): string {
  if (!dateStr) return ''
  const d = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes} 分钟前`
  if (hours < 24) return `${hours} 小时前`
  if (days < 7) return `${days} 天前`

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const name = form.value.name.trim()
    const email = form.value.email.trim()
    const content = form.value.content.trim()

    await submitContact({ name, email, content })
    message.success('留言提交成功，等待审核后展示')
    form.value = { name: '', email: '', content: '' }
    formRef.value?.restoreValidation()
  } catch (err: any) {
    const msg = err?.response?.data?.message || err?.message || '提交失败，请稍后重试'
    message.error(msg)
  } finally {
    submitting.value = false
  }
}

async function fetchMessages() {
  loading.value = true
  error.value = ''

  try {
    const res = await getPublicMessages(currentPage.value, PAGE_SIZE)
    const data = res.data?.data
    if (data) {
      messages.value = data.records
      totalPages.value = data.pages
      hasMore.value = data.page < data.pages
    }
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载留言失败'
    error.value = msg
    messages.value = []
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  currentPage.value++
  try {
    const res = await getPublicMessages(currentPage.value, PAGE_SIZE)
    const data = res.data?.data
    if (data) {
      messages.value = [...messages.value, ...data.records]
      hasMore.value = data.page < data.pages
    }
  } catch (err: unknown) {
    currentPage.value--
  }
}

onMounted(() => {
  fetchMessages()
})
</script>