<template>
  <div>
    <PageHeader
      title="友链管理"
      action-text="新建友链"
      @action="openCreateModal"
    />

    <LoadingSpinner v-if="loading" text="加载友链列表..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchFriends"
    />

    <EmptyState
      v-else-if="friends.length === 0 && !loading"
      title="暂无友链"
      description="还没有创建任何友链，点击上方按钮添加"
      action-text="新建友链"
      @action="openCreateModal"
    />

    <template v-else>
      <n-data-table
        :columns="columns"
        :data="friends"
        :row-key="(row: Friend) => row.id"
        :bordered="false"
        :single-line="false"
        size="medium"
      />

      <div class="flex justify-end mt-6">
        <n-pagination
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

    <n-modal
      v-model:show="modalVisible"
      :title="isEditing ? '编辑友链' : '新建友链'"
      preset="card"
      style="width: 520px"
      :mask-closable="false"
      @after-leave="resetForm"
    >
      <n-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-placement="left"
        label-width="100"
        require-mark-placement="right-hanging"
      >
        <n-form-item path="name" label="名称">
          <n-input
            v-model:value="form.name"
            placeholder="友链名称"
            :maxlength="100"
          />
        </n-form-item>

        <n-form-item path="url" label="链接">
          <n-input
            v-model:value="form.url"
            placeholder="https://example.com"
          />
        </n-form-item>

        <n-form-item path="avatar" label="头像">
          <n-input
            v-model:value="form.avatar"
            placeholder="头像图片URL（可选）"
          />
        </n-form-item>

        <n-form-item path="description" label="描述">
          <n-input
            v-model:value="form.description"
            placeholder="友链描述（可选）"
            type="textarea"
            :rows="3"
            :maxlength="500"
            show-count
          />
        </n-form-item>

        <n-form-item path="sortOrder" label="排序">
          <n-input-number
            v-model:value="form.sortOrder"
            :min="0"
            :max="9999"
            placeholder="数字越小越靠前"
            style="width: 100%"
          />
        </n-form-item>

        <n-form-item path="enabled" label="启用">
          <n-switch :value="!!form.enabled" @update:value="(val: boolean) => form.enabled = val ? 1 : 0" />
        </n-form-item>
      </n-form>

      <template #footer>
        <n-space justify="end">
          <n-button @click="modalVisible = false">取消</n-button>
          <n-button
            type="primary"
            :loading="submitting"
            @click="handleSubmit"
          >
            {{ isEditing ? '保存' : '创建' }}
          </n-button>
        </n-space>
      </template>
    </n-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, h } from 'vue'
import {
  NDataTable,
  NModal,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NSwitch,
  NButton,
  NTag,
  NPopconfirm,
  NPagination,
  NSpace,
  NImage,
  useNotification,
  type DataTableColumns,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { getAdminFriends, getFriendById, createFriend, updateFriend, deleteFriend } from '@/api/friend'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { Friend, FriendForm } from '@/types'

const notification = useNotification()

const loading = ref(true)
const error = ref('')
const friends = ref<Friend[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const modalVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInst | null>(null)

const form = reactive<FriendForm>({
  name: '',
  url: '',
  avatar: '',
  description: '',
  sortOrder: 0,
  enabled: 1,
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入友链名称', trigger: 'blur' },
    { max: 100, message: '名称不能超过100个字符', trigger: 'blur' },
  ],
  url: [
    { required: true, message: '请输入链接地址', trigger: 'blur' },
    { type: 'url', message: '请输入正确的URL地址', trigger: 'blur' },
    { max: 255, message: '链接不能超过255个字符', trigger: 'blur' },
  ],
  avatar: [
    { type: 'url', message: '请输入正确的图片URL地址', trigger: 'blur' },
  ],
  description: [
    { max: 500, message: '描述不能超过500个字符', trigger: 'blur' },
  ],
  sortOrder: [
    { type: 'number', required: true, message: '请输入排序序号', trigger: 'blur' },
  ],
}

function ensureBoolean(val: unknown): boolean {
  return val === 1 || val === true
}

const columns: DataTableColumns<Friend> = [
  {
    title: '头像',
    key: 'avatar',
    width: 64,
    align: 'center',
    render(row: Friend) {
      if (row.avatar) {
        return h(NImage, {
          src: row.avatar,
          width: 36,
          height: 36,
          style: { borderRadius: '50%', objectFit: 'cover' },
          previewDisabled: true,
          fallbackSrc: 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%2394a3b8"%3E%3Cpath d="M4 4h16v2H4V4zm0 7h16v2H4v-2zm0 7h16v2H4v-2z"/%3E%3C/svg%3E',
        })
      }
      return h(
        'div',
        { class: 'w-9 h-9 rounded-full bg-slate-200 dark:bg-slate-700 flex items-center justify-center' },
        h('span', { class: 'text-xs text-slate-400 font-medium' }, row.name?.charAt(0)?.toUpperCase() || '?'),
      )
    },
  },
  {
    title: '名称',
    key: 'name',
    ellipsis: { tooltip: true },
  },
  {
    title: '链接',
    key: 'url',
    width: 180,
    ellipsis: { tooltip: true },
    render(row: Friend) {
      return h(
        'a',
        {
          href: row.url,
          target: '_blank',
          rel: 'noopener noreferrer',
          class: 'text-sky-600 dark:text-sky-400 hover:underline text-sm',
        },
        row.url,
      )
    },
  },
  {
    title: '描述',
    key: 'description',
    width: 200,
    ellipsis: { tooltip: true },
    render(row: Friend) {
      if (!row.description) return h('span', { class: 'text-slate-400 text-sm' }, '-')
      return row.description
    },
  },
  {
    title: '排序',
    key: 'sortOrder',
    width: 100,
    align: 'center',
    render(row: Friend) {
      return h(NInputNumber, {
        value: row.sortOrder ?? 0,
        size: 'small',
        min: 0,
        max: 9999,
        style: 'width: 80px',
        onUpdateValue: (val: number | null) => {
          if (val !== null) {
            updateFriend(row.id, { sortOrder: val } as Partial<FriendForm>).then(() => {
              fetchFriends()
            }).catch((err: unknown) => {
              const msg = (err as any)?.response?.data?.message || (err as any)?.message || '更新排序失败'
              notification.error({ title: '错误', description: msg })
            })
          }
        },
      })
    },
  },
  {
    title: '启用',
    key: 'enabled',
    width: 80,
    align: 'center',
    render(row: Friend) {
      return h(NSwitch, {
        value: ensureBoolean(row.enabled),
        size: 'small',
        onUpdateValue: (val: boolean) => handleEnabledToggle(row.id, val),
      })
    },
  },
  {
    title: '创建时间',
    key: 'createdAt',
    width: 160,
    render(row: Friend) {
      return formatDateTime(row.createdAt)
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: Friend) {
      return h(
        NSpace,
        { size: 'small' },
        {
          default: () => [
            h(
              NButton,
              { size: 'small', onClick: () => openEditModal(row.id) },
              { default: () => '编辑' },
            ),
            h(
              NPopconfirm,
              { onPositiveClick: () => handleDelete(row.id) },
              {
                trigger: () =>
                  h(NButton, { size: 'small', type: 'error' }, { default: () => '删除' }),
                default: () => '确定删除该友链吗？',
              },
            ),
          ],
        },
      )
    },
  },
]

async function fetchFriends() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminFriends(pagination.page, pagination.size)
    const data = res.data?.data

    if (!data) {
      friends.value = []
      pagination.total = 0
      return
    }

    friends.value = data.records || []
    pagination.total = data.total
    pagination.page = data.page
    pagination.size = data.size
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载友链列表失败'
    error.value = msg
    friends.value = []
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchFriends()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchFriends()
}

function openCreateModal() {
  isEditing.value = false
  editingId.value = null
  form.name = ''
  form.url = ''
  form.avatar = ''
  form.description = ''
  form.sortOrder = 0
  form.enabled = 1
  modalVisible.value = true
}

async function openEditModal(id: number) {
  isEditing.value = true
  editingId.value = id

  try {
    const res = await getFriendById(id)
    const data = res.data?.data
    if (data) {
      form.name = data.name || ''
      form.url = data.url || ''
      form.avatar = data.avatar || ''
      form.description = data.description || ''
      form.sortOrder = data.sortOrder ?? 0
      form.enabled = data.enabled
    }
    modalVisible.value = true
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '获取友链详情失败'
    notification.error({ title: '错误', description: msg })
  }
}

function resetForm() {
  form.name = ''
  form.url = ''
  form.avatar = ''
  form.description = ''
  form.sortOrder = 0
  form.enabled = 1
  editingId.value = null
  isEditing.value = false
  formRef.value?.restoreValidation()
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true

  const payload: FriendForm = {
    name: form.name.trim(),
    url: form.url.trim(),
    avatar: form.avatar || undefined,
    description: form.description || undefined,
    sortOrder: form.sortOrder ?? 0,
    enabled: form.enabled,
  }

  try {
    if (isEditing.value && editingId.value !== null) {
      await updateFriend(editingId.value, payload)
      notification.success({ title: '成功', description: '友链更新成功' })
    } else {
      await createFriend(payload)
      notification.success({ title: '成功', description: '友链创建成功' })
    }
    modalVisible.value = false
    await fetchFriends()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await deleteFriend(id)
    notification.success({ title: '成功', description: '友链删除成功' })

    if (friends.value.length === 1 && pagination.page > 1) {
      pagination.page--
    }
    await fetchFriends()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '删除失败'
    notification.error({ title: '错误', description: msg })
  }
}

async function handleEnabledToggle(id: number, enabled: boolean) {
  try {
    await updateFriend(id, { enabled: enabled ? 1 : 0 })
    notification.success({ title: '成功', description: enabled ? '友链已启用' : '友链已禁用' })
    await fetchFriends()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
    await fetchFriends()
  }
}

onMounted(() => {
  fetchFriends()
})
</script>