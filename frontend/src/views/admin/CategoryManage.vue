<template>
  <div>
    <PageHeader
      title="分类管理"
      action-text="新建分类"
      @action="openCreateModal"
    />

    <!-- Loading State -->
    <LoadingSpinner
      v-if="loading"
      text="正在加载分类..."
    />

    <!-- Error State -->
    <ErrorMessage
      v-else-if="error"
      :message="error"
      retry
      @retry="fetchCategories"
    />

    <!-- Empty State -->
    <EmptyState
      v-else-if="categories.length === 0"
      title="暂无分类"
      description="点击上方按钮创建第一个分类"
      action-text="新建分类"
      @action="openCreateModal"
    />

    <!-- Data Table -->
    <n-data-table
      v-else
      :columns="columns"
      :data="categories"
      :bordered="true"
      :single-line="false"
      size="small"
      class="bg-white dark:bg-slate-900 rounded-card"
    />

    <!-- Create / Edit Modal -->
    <n-modal
      v-model:show="modalVisible"
      :title="isEditing ? '编辑分类' : '新建分类'"
      preset="card"
      style="width: 480px"
      :mask-closable="false"
      @after-leave="resetForm"
    >
      <n-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-placement="left"
        label-width="80"
        require-mark-placement="right-hanging"
      >
        <n-form-item path="name" label="名称">
          <n-input
            v-model:value="form.name"
            placeholder="分类名称"
            :maxlength="50"
            show-count
          />
        </n-form-item>
        <n-form-item path="slug" label="标识">
          <n-input
            v-model:value="form.slug"
            placeholder="URL友好标识"
            :maxlength="50"
            show-count
          />
        </n-form-item>
        <n-form-item path="sortOrder" label="排序">
          <n-input-number
            v-model:value="form.sortOrder"
            :min="0"
            placeholder="数字越小越靠前"
            style="width: 100%"
          />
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
  NButton,
  NPopconfirm,
  NSpace,
  useMessage,
  type DataTableColumns,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { getCategories, createCategory, updateCategory, deleteCategory } from '@/api/category'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { Category, CategoryForm } from '@/types'

const message = useMessage()

// ==================== Data State ====================
const categories = ref<Category[]>([])
const loading = ref(true)
const error = ref('')

// ==================== Modal / Form State ====================
const modalVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const formRef = ref<FormInst | null>(null)

const form = reactive<CategoryForm>({
  name: '',
  slug: '',
  sortOrder: 0,
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '名称不能超过50个字符', trigger: 'blur' },
  ],
  slug: [
    { required: true, message: '请输入分类标识', trigger: 'blur' },
    { max: 50, message: '标识不能超过50个字符', trigger: 'blur' },
  ],
  sortOrder: [
    { type: 'number', required: false, message: '排序值必须为数字', trigger: 'blur' },
  ],
}

// ==================== Table Columns ====================
const columns: DataTableColumns<Category> = [
  {
    title: '名称',
    key: 'name',
    sorter: true,
  },
  {
    title: '标识',
    key: 'slug',
  },
  {
    title: '排序',
    key: 'sortOrder',
    width: 80,
    align: 'center',
    sorter: (a: Category, b: Category) => a.sortOrder - b.sortOrder,
  },
  {
    title: '文章数',
    key: 'articleCount',
    width: 100,
    align: 'center',
    render(row: Category) {
      return row.articleCount ?? 0
    },
  },
  {
    title: '创建时间',
    key: 'createdAt',
    width: 180,
    render(row: Category) {
      return row.createdAt ? formatDateTime(row.createdAt, 'YYYY-MM-DD HH:mm') : '-'
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 160,
    align: 'center',
    render(row: Category) {
      return h(NSpace, { justify: 'center' }, {
        default: () => [
          h(
            NButton,
            {
              size: 'small',
              quaternary: true,
              type: 'primary',
              onClick: () => openEditModal(row),
            },
            { default: () => '编辑' }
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
                    quaternary: true,
                    type: 'error',
                  },
                  { default: () => '删除' }
                ),
              default: () => '确定删除该分类吗？',
            }
          ),
        ],
      })
    },
  },
]

// ==================== Lifecycle ====================
onMounted(() => {
  fetchCategories()
})

// ==================== Methods ====================
async function fetchCategories() {
  loading.value = true
  error.value = ''

  try {
    const res = await getCategories()
    const data = res.data?.data
    categories.value = data ?? []
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载分类失败'
    error.value = msg
  } finally {
    loading.value = false
  }
}

function openCreateModal() {
  isEditing.value = false
  editingId.value = null
  form.name = ''
  form.slug = ''
  form.sortOrder = 0
  modalVisible.value = true
}

function openEditModal(row: Category) {
  isEditing.value = true
  editingId.value = row.id
  form.name = row.name
  form.slug = row.slug
  form.sortOrder = row.sortOrder
  modalVisible.value = true
}

function resetForm() {
  form.name = ''
  form.slug = ''
  form.sortOrder = 0
  editingId.value = null
  isEditing.value = false
  formRef.value?.restoreValidation()
}

async function handleSubmit() {
  // Validate form
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true

  const payload: CategoryForm = {
    name: form.name.trim(),
    slug: form.slug.trim(),
    sortOrder: form.sortOrder,
  }

  try {
    if (isEditing.value && editingId.value !== null) {
      await updateCategory(editingId.value, payload)
      message.success('分类更新成功')
    } else {
      await createCategory(payload)
      message.success('分类创建成功')
    }
    modalVisible.value = false
    await fetchCategories()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    message.error(msg)
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await deleteCategory(id)
    message.success('分类已删除')
    await fetchCategories()
  } catch (err: unknown) {
    const msg: string = (err as any)?.response?.data?.message || (err as any)?.message || ''
    if (
      msg.includes('文章') ||
      msg.includes('articles') ||
      (err as any)?.response?.status === 400
    ) {
      message.error('该分类下有文章，无法删除')
    } else {
      message.error(msg || '删除失败')
    }
  }
}
</script>
