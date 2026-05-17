<template>
  <div>
    <PageHeader title="留言管理" />

    <div class="flex items-center gap-4 mb-6">
      <NSelect
        v-model:value="statusFilter"
        :options="statusOptions"
        placeholder="全部状态"
        class="w-32"
        @update:value="handleStatusChange"
      />
    </div>

    <LoadingSpinner v-if="loading" text="加载中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchMessages"
    />

    <EmptyState
      v-else-if="messages.length === 0"
      title="暂无留言"
    />

    <template v-else>
      <NDataTable
        :columns="columns"
        :data="messages"
        :row-key="rowKey"
        :bordered="false"
        :single-line="false"
        size="medium"
      />

      <div class="flex justify-end mt-6">
        <NPagination
          :page="pagination.page"
          :page-size="pagination.size"
          :item-count="pagination.total"
          :page-sizes="[10, 20, 50]"
          show-size-picker
          @update:page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </template>

    <NModal v-model:show="showReviewModal" preset="card" title="审核留言" class="max-w-lg">
      <div class="space-y-4">
        <div class="grid grid-cols-2 gap-4">
          <div>
            <span class="text-xs text-slate-400 dark:text-slate-500">姓名</span>
            <p class="text-sm text-slate-900 dark:text-slate-100 mt-0.5">{{ selectedMessage?.name }}</p>
          </div>
          <div>
            <span class="text-xs text-slate-400 dark:text-slate-500">邮箱</span>
            <p class="text-sm text-slate-900 dark:text-slate-100 mt-0.5">{{ selectedMessage?.email }}</p>
          </div>
        </div>
        <div>
          <span class="text-xs text-slate-400 dark:text-slate-500">时间</span>
          <p class="text-sm text-slate-900 dark:text-slate-100 mt-0.5">{{ selectedMessage ? formatDateTime(selectedMessage.createdAt, 'YYYY-MM-DD HH:mm') : '' }}</p>
        </div>
        <div>
          <span class="text-xs text-slate-400 dark:text-slate-500">内容</span>
          <p class="text-sm text-slate-900 dark:text-slate-100 mt-1 leading-relaxed whitespace-pre-wrap">{{ selectedMessage?.content }}</p>
        </div>

        <div v-if="selectedMessage?.status === 1 && selectedMessage?.replyContent" class="p-3 rounded-lg bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800/30">
          <span class="text-xs text-green-600 dark:text-green-400 font-medium">已回复</span>
          <p class="text-sm text-slate-700 dark:text-slate-300 mt-1 leading-relaxed">{{ selectedMessage?.replyContent }}</p>
          <p v-if="selectedMessage?.repliedAt" class="text-xs text-slate-400 dark:text-slate-500 mt-1">回复于 {{ formatDateTime(selectedMessage.repliedAt, 'YYYY-MM-DD HH:mm') }}</p>
        </div>

        <div>
          <span class="text-xs text-slate-400 dark:text-slate-500">审核结果</span>
          <NRadioGroup v-model:value="reviewForm.status" class="mt-1">
            <NSpace>
              <NRadio :value="1">通过</NRadio>
              <NRadio :value="2">拒绝</NRadio>
            </NSpace>
          </NRadioGroup>
        </div>

        <div>
          <span class="text-xs text-slate-400 dark:text-slate-500">回复内容（可选）</span>
          <NInput
            v-model:value="reviewForm.replyContent"
            type="textarea"
            placeholder="输入回复内容..."
            :rows="4"
            class="mt-1"
          />
        </div>
      </div>

      <template #footer>
        <div class="flex justify-end gap-2">
          <NButton @click="showReviewModal = false">取消</NButton>
          <NButton type="primary" :loading="reviewing" @click="handleReviewSubmit">提交审核</NButton>
        </div>
      </template>
    </NModal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, h, onMounted } from 'vue'
import {
  NDataTable,
  NTag,
  NButton,
  NSelect,
  NPagination,
  NPopconfirm,
  NSpace,
  NModal,
  NRadioGroup,
  NRadio,
  NInput,
  useNotification,
} from 'naive-ui'
import type { ContactMessage, MessageReviewForm } from '@/types'
import { getAdminMessages, reviewMessage, deleteMessage } from '@/api/contact'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'

const notification = useNotification()

const loading = ref(true)
const error = ref('')
const messages = ref<ContactMessage[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
  pages: 0,
})

const statusFilter = ref<number | undefined>(undefined)
const deletingIds = ref(new Set<number>())

const showReviewModal = ref(false)
const selectedMessage = ref<ContactMessage | null>(null)
const reviewForm = reactive<MessageReviewForm>({
  status: 1,
  replyContent: '',
})
const reviewing = ref(false)

const statusOptions: Array<{ label: string; value: number | undefined }> = [
  { label: '全部', value: undefined },
  { label: '待审核', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已拒绝', value: 2 },
]

const statusMap: Record<number, { label: string; type: 'warning' | 'success' | 'error' | 'default' }> = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已通过', type: 'success' },
  2: { label: '已拒绝', type: 'error' },
}

function rowKey(row: ContactMessage): number {
  return row.id
}

async function fetchMessages() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminMessages(pagination.page, pagination.size, statusFilter.value)
    const data = res.data?.data

    if (!data) {
      messages.value = []
      pagination.total = 0
      return
    }

    messages.value = data.records
    pagination.total = data.total
    pagination.page = data.page
    pagination.size = data.size
    pagination.pages = data.pages
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载留言列表失败'
    error.value = msg
    messages.value = []
  } finally {
    loading.value = false
  }
}

function handleStatusChange() {
  pagination.page = 1
  fetchMessages()
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchMessages()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchMessages()
}

function handleReview(row: ContactMessage) {
  selectedMessage.value = row
  reviewForm.status = row.status === 0 ? 1 : row.status
  reviewForm.replyContent = row.replyContent || ''
  showReviewModal.value = true
}

async function handleReviewSubmit() {
  if (!selectedMessage.value) return

  reviewing.value = true
  try {
    await reviewMessage(selectedMessage.value.id, {
      status: reviewForm.status,
      replyContent: reviewForm.replyContent || undefined,
    })
    notification.success({
      title: '审核成功',
      duration: 3000,
    })
    showReviewModal.value = false
    await fetchMessages()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '审核失败'
    notification.error({
      title: '审核失败',
      content: msg,
      duration: 3000,
    })
  } finally {
    reviewing.value = false
  }
}

async function handleDelete(id: number) {
  deletingIds.value.add(id)
  try {
    await deleteMessage(id)
    notification.success({
      title: '留言删除成功',
      duration: 3000,
    })

    if (messages.value.length === 1 && pagination.page > 1) {
      pagination.page--
    }
    await fetchMessages()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '删除失败'
    notification.error({
      title: '删除失败',
      content: msg,
      duration: 3000,
    })
  } finally {
    deletingIds.value.delete(id)
  }
}

const columns = computed(() => [
  {
    title: 'ID',
    key: 'id',
    width: 60,
    align: 'center' as const,
  },
  {
    title: '姓名',
    key: 'name',
    width: 120,
  },
  {
    title: '邮箱',
    key: 'email',
    width: 180,
    ellipsis: { tooltip: true },
  },
  {
    title: '内容',
    key: 'content',
    ellipsis: { tooltip: true },
    render(row: ContactMessage): string {
      return row.content.length > 50 ? row.content.slice(0, 50) + '...' : row.content
    },
  },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row: ContactMessage) {
      const statusInfo = statusMap[row.status] || { label: '未知', type: 'default' as const }
      return h(
        NTag,
        { type: statusInfo.type, size: 'small', bordered: false },
        { default: () => statusInfo.label },
      )
    },
  },
  {
    title: '时间',
    key: 'createdAt',
    width: 160,
    render(row: ContactMessage): string {
      return formatDateTime(row.createdAt, 'YYYY-MM-DD HH:mm')
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: ContactMessage) {
      return h(
        NSpace,
        { size: 'small' },
        {
          default: () => [
            h(
              NButton,
              { size: 'small', onClick: () => handleReview(row) },
              { default: () => '审核' },
            ),
            h(
              NPopconfirm,
              { onPositiveClick: () => handleDelete(row.id) },
              {
                trigger: () =>
                  h(
                    NButton,
                    {
                      size: 'small',
                      type: 'error',
                      loading: deletingIds.value.has(row.id),
                    },
                    { default: () => '删除' },
                  ),
                default: () => '确定删除这条留言吗？',
              },
            ),
          ],
        },
      )
    },
  },
])

onMounted(() => {
  fetchMessages()
})
</script>