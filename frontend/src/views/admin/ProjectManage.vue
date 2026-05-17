<template>
  <div>
    <PageHeader
      title="作品管理"
      action-text="新建作品"
      @action="openCreateModal"
    />

    <LoadingSpinner v-if="loading" text="加载中..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchProjects"
    />

    <EmptyState
      v-else-if="projects.length === 0 && !loading"
      title="暂无作品"
      description="还没有创建任何作品，点击上方按钮添加"
      action-text="新建作品"
      @action="openCreateModal"
    />

    <template v-else>
      <n-data-table
        :columns="columns"
        :data="projects"
        :row-key="(row: Project) => row.id"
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
      :title="isEditing ? '编辑作品' : '新建作品'"
      preset="card"
      style="width: 560px"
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
            placeholder="作品名称"
            :maxlength="100"
          />
        </n-form-item>

        <n-form-item path="coverImage" label="封面图片">
          <div class="flex gap-2 w-full">
            <n-input
              v-model:value="form.coverImage"
              placeholder="图片URL地址"
              class="flex-1"
            />
            <n-button @click="triggerFileInput" secondary>
              上传
            </n-button>
            <input
              ref="fileInputRef"
              type="file"
              accept="image/*"
              class="hidden"
              @change="handleFileChange"
            />
          </div>
        </n-form-item>

        <n-form-item path="description" label="描述">
          <n-input
            v-model:value="form.description"
            placeholder="作品简介"
            type="textarea"
            :rows="3"
            :maxlength="500"
            show-count
          />
        </n-form-item>

        <n-form-item path="techStack" label="技术栈">
          <n-input
            v-model:value="form.techStack"
            placeholder="多个用逗号分隔，如 Vue,Spring Boot"
          />
        </n-form-item>

        <n-form-item path="projectUrl" label="演示地址">
          <n-input
            v-model:value="form.projectUrl"
            placeholder="https://example.com"
          />
        </n-form-item>

        <n-form-item path="sourceUrl" label="源码地址">
          <n-input
            v-model:value="form.sourceUrl"
            placeholder="https://github.com/example"
          />
        </n-form-item>

        <n-form-item path="sortWeight" label="排序权重">
          <n-input-number
            v-model:value="form.sortWeight"
            :min="0"
            :max="9999"
            placeholder="数字越大越靠前"
            style="width: 100%"
          />
        </n-form-item>

        <n-form-item path="enabled" label="启用">
          <n-switch v-model:value="form.enabled" />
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
import { getAdminProjects, getProjectById, createProject, updateProject, deleteProject } from '@/api/project'
import { uploadFile } from '@/api/upload'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { Project, ProjectForm } from '@/types'

const notification = useNotification()

const loading = ref(true)
const error = ref('')
const projects = ref<Project[]>([])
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
const fileInputRef = ref<HTMLInputElement | null>(null)
const uploadLoading = ref(false)

const form = reactive<ProjectForm>({
  name: '',
  coverImage: '',
  description: '',
  techStack: '',
  projectUrl: '',
  sourceUrl: '',
  sortWeight: 0,
  enabled: true,
})

const rules: FormRules = {
  name: [
    { required: true, message: '请输入作品名称', trigger: 'blur' },
    { max: 100, message: '名称不能超过100个字符', trigger: 'blur' },
  ],
  description: [
    { max: 500, message: '描述不能超过500个字符', trigger: 'blur' },
  ],
  techStack: [
    { max: 200, message: '技术栈不能超过200个字符', trigger: 'blur' },
  ],
  projectUrl: [
    { type: 'url', message: '请输入正确的URL地址', trigger: 'blur' },
  ],
  sourceUrl: [
    { type: 'url', message: '请输入正确的URL地址', trigger: 'blur' },
  ],
  sortWeight: [
    { type: 'number', required: true, message: '请输入排序权重', trigger: 'blur' },
  ],
}

function resolveTechStack(stack: string[] | null): string[] {
  if (!stack) return []
  if (Array.isArray(stack)) return stack
  try {
    const parsed = JSON.parse(stack)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function ensureBoolean(val: unknown): boolean {
  return val === 1 || val === true
}

const columns: DataTableColumns<Project> = [
  {
    title: '封面',
    key: 'coverImage',
    width: 72,
    align: 'center',
    render(row: Project) {
      if (row.coverImage) {
        return h(NImage, {
          src: row.coverImage,
          width: 40,
          height: 40,
          style: { borderRadius: '6px', objectFit: 'cover' },
          previewDisabled: true,
        })
      }
      return h(
        'div',
        {
          class: 'w-10 h-10 rounded-md bg-slate-100 dark:bg-slate-700 flex items-center justify-center',
        },
        h(
          'svg',
          { class: 'w-5 h-5 text-slate-400', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' },
          h('path', {
            'stroke-linecap': 'round',
            'stroke-linejoin': 'round',
            'stroke-width': '2',
            d: 'M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z',
          }),
        ),
      )
    },
  },
  {
    title: '名称',
    key: 'name',
    ellipsis: { tooltip: true },
  },
  {
    title: '技术栈',
    key: 'techStack',
    width: 220,
    render(row: Project) {
      const stacks = resolveTechStack(row.techStack)
      if (stacks.length === 0) {
        return h('span', { class: 'text-slate-400 text-sm' }, '-')
      }
      return h(
        NSpace,
        { size: 'small', wrap: false },
        {
          default: () =>
            stacks.map((tech) =>
              h(NTag, { size: 'small', bordered: false }, { default: () => tech }),
            ),
        },
      )
    },
  },
  {
    title: '排序权重',
    key: 'sortWeight',
    width: 100,
    align: 'center',
  },
  {
    title: '启用',
    key: 'enabled',
    width: 80,
    align: 'center',
    render(row: Project) {
      return h(NSwitch, {
        value: ensureBoolean(row.enabled),
        size: 'small',
        onUpdateValue: (val: boolean) => handleEnabledToggle(row.id, val),
      })
    },
  },
  {
    title: '更新时间',
    key: 'updatedAt',
    width: 170,
    render(row: Project) {
      return formatDateTime(row.updatedAt)
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: Project) {
      return h(
        NSpace,
        { size: 'small' },
        {
          default: () => [
            h(
              NButton,
              {
                size: 'small',
                onClick: () => openEditModal(row.id),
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
                    },
                    { default: () => '删除' },
                  ),
                default: () => '确定删除该作品吗？',
              },
            ),
          ],
        },
      )
    },
  },
]

async function fetchProjects() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminProjects(pagination.page, pagination.size)
    const data = res.data?.data

    if (!data) {
      projects.value = []
      pagination.total = 0
      return
    }

    projects.value = (data.records || []).map((item: Project) => ({
      ...item,
      enabled: ensureBoolean(item.enabled),
    }))
    pagination.total = data.total
    pagination.page = data.page
    pagination.size = data.size
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载作品列表失败'
    error.value = msg
    projects.value = []
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchProjects()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchProjects()
}

function openCreateModal() {
  isEditing.value = false
  editingId.value = null
  form.name = ''
  form.coverImage = ''
  form.description = ''
  form.techStack = ''
  form.projectUrl = ''
  form.sourceUrl = ''
  form.sortWeight = 0
  form.enabled = true
  modalVisible.value = true
}

async function openEditModal(id: number) {
  isEditing.value = true
  editingId.value = id

  try {
    const res = await getProjectById(id)
    const data = res.data?.data
    if (data) {
      form.name = data.name || ''
      form.coverImage = data.coverImage || ''
      form.description = data.description || ''
      form.techStack = resolveTechStack(data.techStack).join(', ')
      form.projectUrl = data.projectUrl || ''
      form.sourceUrl = data.sourceUrl || ''
      form.sortWeight = data.sortWeight ?? 0
      form.enabled = ensureBoolean(data.enabled)
    }
    modalVisible.value = true
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '获取作品详情失败'
    notification.error({ title: '错误', description: msg })
  }
}

function resetForm() {
  form.name = ''
  form.coverImage = ''
  form.description = ''
  form.techStack = ''
  form.projectUrl = ''
  form.sourceUrl = ''
  form.sortWeight = 0
  form.enabled = true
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

  const payload: ProjectForm = {
    name: form.name.trim(),
    coverImage: form.coverImage || undefined,
    description: form.description || undefined,
    techStack: form.techStack || undefined,
    projectUrl: form.projectUrl || undefined,
    sourceUrl: form.sourceUrl || undefined,
    sortWeight: form.sortWeight ?? 0,
    enabled: form.enabled,
  }

  try {
    if (isEditing.value && editingId.value !== null) {
      await updateProject(editingId.value, payload)
      notification.success({ title: '成功', description: '作品更新成功' })
    } else {
      await createProject(payload)
      notification.success({ title: '成功', description: '作品创建成功' })
    }
    modalVisible.value = false
    await fetchProjects()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await deleteProject(id)
    notification.success({ title: '成功', description: '作品删除成功' })

    if (projects.value.length === 1 && pagination.page > 1) {
      pagination.page--
    }
    await fetchProjects()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '删除失败'
    notification.error({ title: '错误', description: msg })
  }
}

async function handleEnabledToggle(id: number, enabled: boolean) {
  try {
    await updateProject(id, { enabled } as Partial<ProjectForm>)
    notification.success({ title: '成功', description: enabled ? '作品已启用' : '作品已禁用' })
    await fetchProjects()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
    await fetchProjects()
  }
}

function triggerFileInput() {
  fileInputRef.value?.click()
}

async function handleFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  uploadLoading.value = true
  try {
    const res = await uploadFile(file, 'image')
    const url = res.data?.data?.url
    if (url) {
      form.coverImage = url
      notification.success({ title: '成功', description: '图片上传成功' })
    }
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '上传失败'
    notification.error({ title: '错误', description: msg })
  } finally {
    uploadLoading.value = false
    target.value = ''
  }
}

onMounted(() => {
  fetchProjects()
})
</script>