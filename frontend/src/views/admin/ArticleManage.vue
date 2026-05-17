<template>
  <div>
    <PageHeader title="文章管理" action-text="新建文章" action-route="/admin/articles/edit" />

    <!-- 搜索与筛选 -->
    <div class="flex items-center gap-4 mb-6">
      <NInput
        v-model:value="searchKeyword"
        placeholder="搜索文章标题..."
        clearable
        class="max-w-xs"
        @update:value="handleSearch"
      />
      <NSelect
        v-model:value="statusFilter"
        :options="statusOptions"
        placeholder="全部状态"
        class="w-32"
        @update:value="handleStatusChange"
      />
    </div>

    <!-- 加载状态 -->
    <LoadingSpinner v-if="loading" text="加载中..." />

    <!-- 错误状态 -->
    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchArticles"
    />

    <!-- 空状态 -->
    <EmptyState
      v-else-if="articles.length === 0"
      title="暂无文章"
      description="还没有创建任何文章，点击上方按钮开始创作"
      action-text="新建文章"
      action-route="/admin/articles/edit"
    />

    <!-- 文章表格 -->
    <template v-else>
      <NDataTable
        :columns="columns"
        :data="articles"
        :row-key="rowKey"
        :bordered="false"
        :single-line="false"
        size="medium"
      />

      <!-- 分页 -->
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, h, onMounted, onUnmounted, computed, type VNode } from 'vue'
import { useRouter } from 'vue-router'
import {
  NDataTable,
  NTag,
  NButton,
  NInput,
  NSelect,
  NPagination,
  NPopconfirm,
  NSpace,
  NIcon,
  useMessage,
} from 'naive-ui'
import type { ArticleAdminItem } from '@/types'
import { getAdminArticles, deleteArticle } from '@/api/article'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'

const router = useRouter()
const message = useMessage()

// ========== 状态 ==========
const loading = ref(true)
const error = ref('')
const articles = ref<ArticleAdminItem[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
  pages: 0,
})

const searchKeyword = ref('')
const statusFilter = ref<number | undefined>(undefined)

const deletingIds = ref(new Set<number>())

let debounceTimer: ReturnType<typeof setTimeout> | null = null

const statusOptions: Array<{ label: string; value: number | undefined }> = [
  { label: '全部', value: undefined },
  { label: '草稿', value: 0 },
  { label: '已发布', value: 1 },
]

// ========== 行标识函数 ==========
function rowKey(row: ArticleAdminItem): number {
  return row.id
}

// ========== 数据获取 ==========
async function fetchArticles() {
  loading.value = true
  error.value = ''

  try {
    const params: { page: number; size: number; status?: number; keyword?: string } = {
      page: pagination.page,
      size: pagination.size,
    }
    if (statusFilter.value !== undefined) {
      params.status = statusFilter.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }

    const res = await getAdminArticles(params)
    const data = res.data?.data

    if (!data) {
      articles.value = []
      pagination.total = 0
      return
    }

    articles.value = data.records
    pagination.total = data.total
    pagination.page = data.page
    pagination.size = data.size
    pagination.pages = data.pages
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载文章列表失败'
    error.value = msg
    articles.value = []
  } finally {
    loading.value = false
  }
}

// ========== 搜索（300ms 防抖） ==========
function handleSearch() {
  if (debounceTimer) clearTimeout(debounceTimer)
  debounceTimer = setTimeout(() => {
    pagination.page = 1
    fetchArticles()
  }, 300)
}

// ========== 状态筛选变更 ==========
function handleStatusChange() {
  pagination.page = 1
  fetchArticles()
}

// ========== 分页变更 ==========
function handlePageChange(page: number) {
  pagination.page = page
  fetchArticles()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchArticles()
}

// ========== 编辑跳转 ==========
function handleEdit(id: number) {
  router.push(`/admin/articles/edit/${id}`)
}

// ========== 删除 ==========
async function handleDelete(id: number) {
  deletingIds.value.add(id)
  try {
    await deleteArticle(id)
    message.success('删除成功')

    // 如果当前页删空了且不是第一页，回到上一页
    if (articles.value.length === 1 && pagination.page > 1) {
      pagination.page--
    }
    await fetchArticles()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '删除失败'
    message.error(msg)
  } finally {
    deletingIds.value.delete(id)
  }
}

// ========== 表格列定义 ==========
const columns = computed(() => [
  {
    title: '标题',
    key: 'title',
    ellipsis: { tooltip: true },
    render(row: ArticleAdminItem): VNode {
      return h(
        'a',
        {
          class: 'text-primary hover:underline cursor-pointer font-medium',
          onClick: () => handleEdit(row.id),
        },
        row.title,
      )
    },
  },
  {
    title: '状态',
    key: 'status',
    width: 90,
    render(row: ArticleAdminItem): VNode {
      return h(
        NTag,
        {
          type: row.status === 1 ? 'success' : 'default',
          size: 'small',
          bordered: false,
        },
        { default: () => (row.status === 1 ? '已发布' : '草稿') },
      )
    },
  },
  {
    title: '分类',
    key: 'categoryName',
    width: 120,
    ellipsis: { tooltip: true },
  },
  {
    title: '标签',
    key: 'tags',
    width: 180,
    ellipsis: { tooltip: true },
    render(row: ArticleAdminItem): string {
      return (row.tags && row.tags.length > 0) ? row.tags.join(', ') : '-'
    },
  },
  {
    title: '阅读量',
    key: 'viewCount',
    width: 100,
    align: 'center' as const,
    render(row: ArticleAdminItem): VNode {
      return h(
        'span',
        { class: 'inline-flex items-center gap-1 text-slate-500' },
        [
          h(NIcon, { size: 16, component: EyeIcon }),
          h('span', null, String(row.viewCount)),
        ],
      )
    },
  },
  {
    title: '更新时间',
    key: 'updatedAt',
    width: 170,
    render(row: ArticleAdminItem): string {
      return formatDateTime(row.updatedAt)
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: ArticleAdminItem): VNode {
      return h(
        NSpace,
        { size: 'small' },
        {
          default: () => [
            h(
              NButton,
              {
                size: 'small',
                onClick: () => handleEdit(row.id),
              },
              { default: () => '编辑' },
            ),
            h(
              NPopconfirm,
              {
                onPositiveClick: () => handleDelete(row.id),
              },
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
                default: () => '确定删除这篇文章吗？',
              },
            ),
          ],
        },
      )
    },
  },
])

// ========== 眼睛图标 ==========
const EyeIcon = () =>
  h('svg', { class: 'w-4 h-4', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
    h('path', {
      'stroke-linecap': 'round',
      'stroke-linejoin': 'round',
      'stroke-width': '2',
      d: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z',
    }),
    h('path', {
      'stroke-linecap': 'round',
      'stroke-linejoin': 'round',
      'stroke-width': '2',
      d: 'M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z',
    }),
  ])

// ========== 初始化 ==========
onMounted(() => {
  fetchArticles()
})

onUnmounted(() => {
  if (debounceTimer) clearTimeout(debounceTimer)
})
</script>