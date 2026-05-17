<template>
  <div>
    <PageHeader title="操作日志" />

    <LoadingSpinner v-if="loading" text="加载操作日志..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchLogs"
    />

    <EmptyState
      v-else-if="logs.length === 0"
      title="暂无操作日志"
      description="还没有任何操作记录"
    />

    <template v-else>
      <div class="filter-bar">
        <n-select
          v-model:value="selectedOperation"
          :options="operationOptions"
          placeholder="全部操作类型"
          clearable
          style="width: 200px"
          @update:value="handleFilterChange"
        />
      </div>

      <n-data-table
        :columns="columns"
        :data="logs"
        :row-key="(row: OperationLog) => row.id"
        :bordered="false"
        :single-line="false"
        size="medium"
      />

      <div class="flex justify-end mt-6">
        <n-pagination
          :page="pagination.page"
          :page-size="pagination.size"
          :item-count="pagination.total"
          :page-sizes="[20, 50, 100]"
          show-size-picker
          @update:page="handlePageChange"
          @update:page-size="handlePageSizeChange"
        />
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, h } from 'vue'
import { NDataTable, NSelect, NTag, NPagination, type DataTableColumns } from 'naive-ui'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import { getLogs } from '@/api/log'
import { formatDateTime } from '@/utils/dateTime'
import type { OperationLog } from '@/types'

const loading = ref(true)
const error = ref('')
const logs = ref<OperationLog[]>([])
const selectedOperation = ref<string | null>(null)
const pagination = reactive({
  page: 1,
  size: 20,
  total: 0,
})

const operationOptions = [
  { label: '全部操作类型', value: '' },
  { label: 'DELETE_ARTICLE', value: 'DELETE_ARTICLE' },
  { label: 'DELETE_PROJECT', value: 'DELETE_PROJECT' },
  { label: 'DELETE_MUSIC', value: 'DELETE_MUSIC' },
  { label: 'UPDATE_MODULE', value: 'UPDATE_MODULE' },
  { label: 'DELETE_MESSAGE', value: 'DELETE_MESSAGE' },
  { label: 'DELETE_FRIEND', value: 'DELETE_FRIEND' },
]

function getOperationTagType(operation: string) {
  const deleteTypes = ['DELETE_ARTICLE', 'DELETE_PROJECT', 'DELETE_MUSIC', 'DELETE_MESSAGE', 'DELETE_FRIEND']
  if (deleteTypes.includes(operation)) return 'error' as const
  if (operation === 'UPDATE_MODULE') return 'warning' as const
  return 'default' as const
}

const columns = computed<DataTableColumns<OperationLog>>(() => [
  {
    title: 'ID',
    key: 'id',
    width: 80,
    align: 'center',
  },
  {
    title: '操作类型',
    key: 'operation',
    width: 160,
    render(row: OperationLog) {
      return h(NTag, { type: getOperationTagType(row.operation), size: 'small', bordered: false }, { default: () => row.operation })
    },
  },
  {
    title: '管理员ID',
    key: 'adminUserId',
    width: 100,
    align: 'center',
  },
  {
    title: '详情',
    key: 'detail',
    ellipsis: { tooltip: true },
    render(row: OperationLog) {
      if (!row.detail) return h('span', { class: 'text-slate-400 text-sm' }, '-')
      return h('code', { class: 'text-xs text-slate-600 dark:text-slate-300 bg-slate-100 dark:bg-slate-700 px-1.5 py-0.5 rounded' }, row.detail)
    },
  },
  {
    title: 'IP 地址',
    key: 'ipAddress',
    width: 140,
    render(row: OperationLog) {
      if (!row.ipAddress) return h('span', { class: 'text-slate-400 text-sm' }, '-')
      return h('span', { class: 'text-sm font-mono text-slate-500 dark:text-slate-400' }, row.ipAddress)
    },
  },
  {
    title: '操作时间',
    key: 'createdAt',
    width: 170,
    render(row: OperationLog) {
      return formatDateTime(row.createdAt)
    },
  },
])

async function fetchLogs() {
  loading.value = true
  error.value = ''

  try {
    const res = await getLogs(pagination.page, pagination.size, selectedOperation.value || undefined)
    const data = res.data?.data

    if (!data) {
      logs.value = []
      pagination.total = 0
      return
    }

    logs.value = data.records || []
    pagination.total = data.total
    pagination.page = data.page
    pagination.size = data.size
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载操作日志失败'
    error.value = msg
    logs.value = []
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchLogs()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchLogs()
}

function handleFilterChange() {
  pagination.page = 1
  fetchLogs()
}

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.filter-bar {
  @apply mb-4;
}
</style>