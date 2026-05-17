<template>
  <div>
    <PageHeader
      title="歌曲管理"
      action-text="新建歌曲"
      @action="openCreateModal"
    />

    <LoadingSpinner v-if="loading" text="加载歌曲列表..." />

    <ErrorMessage
      v-else-if="error"
      :message="error"
      :retry="true"
      @retry="fetchSongs"
    />

    <EmptyState
      v-else-if="songs.length === 0 && !loading"
      title="暂无歌曲"
      description="还没有添加任何歌曲，点击上方按钮添加"
      action-text="新建歌曲"
      @action="openCreateModal"
    />

    <template v-else>
      <n-data-table
        :columns="columns"
        :data="paginatedSongs"
        :row-key="(row: MusicSong) => row.id"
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
      :title="isEditing ? '编辑歌曲' : '新建歌曲'"
      preset="card"
      style="width: 600px"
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
        <n-form-item path="title" label="歌曲名">
          <n-input
            v-model:value="form.title"
            placeholder="歌曲名称"
            :maxlength="100"
          />
        </n-form-item>

        <n-form-item path="artist" label="艺术家">
          <n-input
            v-model:value="form.artist"
            placeholder="艺术家名称"
            :maxlength="100"
          />
        </n-form-item>

        <n-form-item path="coverUrl" label="封面图片">
          <div class="flex gap-2 w-full">
            <n-input
              v-model:value="form.coverUrl"
              placeholder="封面图片URL"
              class="flex-1"
            />
            <n-button @click="triggerCoverInput" secondary>
              上传
            </n-button>
            <input
              ref="coverInputRef"
              type="file"
              accept="image/*"
              class="hidden"
              @change="handleCoverFileChange"
            />
          </div>
        </n-form-item>

        <n-form-item path="audioUrl" label="音频文件">
          <div class="flex gap-2 w-full">
            <n-input
              v-model:value="form.audioUrl"
              placeholder="音频文件URL"
              class="flex-1"
            />
            <n-button @click="triggerAudioInput" secondary>
              上传音频
            </n-button>
            <input
              ref="audioInputRef"
              type="file"
              accept="audio/mp3,audio/mpeg,audio/mp4,audio/flac"
              class="hidden"
              @change="handleAudioFileChange"
            />
          </div>
          <div v-if="uploadLoading" class="mt-2 text-xs text-sky-600 dark:text-sky-400">
            文件上传中...
          </div>
        </n-form-item>

        <n-form-item path="lrcContent" label="LRC 歌词">
          <n-input
            v-model:value="form.lrcContent"
            placeholder="LRC格式歌词内容（可选）"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 12 }"
          />
        </n-form-item>

        <n-form-item path="duration" label="时长(秒)">
          <n-input-number
            v-model:value="form.duration"
            :min="0"
            :max="9999"
            placeholder="歌曲时长（秒）"
            style="width: 100%"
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
import { ref, reactive, computed, onMounted, h } from 'vue'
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
  NPopover,
  useNotification,
  type DataTableColumns,
  type FormInst,
  type FormRules,
} from 'naive-ui'
import { getAdminSongs, getAdminSongDetail, createSong, updateSong, deleteSong } from '@/api/music'
import { uploadFile } from '@/api/upload'
import { formatDateTime } from '@/utils/dateTime'
import PageHeader from '@/components/admin/PageHeader.vue'
import LoadingSpinner from '@/components/common/LoadingSpinner.vue'
import EmptyState from '@/components/common/EmptyState.vue'
import ErrorMessage from '@/components/common/ErrorMessage.vue'
import type { MusicSong, MusicSongForm } from '@/types'

const notification = useNotification()

const loading = ref(true)
const error = ref('')
const songs = ref<MusicSong[]>([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const modalVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const submitting = ref(false)
const uploadLoading = ref(false)
const formRef = ref<FormInst | null>(null)
const coverInputRef = ref<HTMLInputElement | null>(null)
const audioInputRef = ref<HTMLInputElement | null>(null)

const form = reactive<MusicSongForm>({
  title: '',
  artist: '',
  coverUrl: '',
  audioUrl: '',
  lrcContent: '',
  duration: 0,
  sortOrder: 0,
  enabled: true,
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入歌曲名称', trigger: 'blur' },
    { max: 100, message: '歌曲名不能超过100个字符', trigger: 'blur' },
  ],
  artist: [
    { max: 100, message: '艺术家不能超过100个字符', trigger: 'blur' },
  ],
  audioUrl: [
    { required: true, message: '请输入音频URL或上传音频文件', trigger: 'blur' },
  ],
  duration: [
    { type: 'number', message: '请输入有效的时长', trigger: 'blur' },
  ],
  sortOrder: [
    { type: 'number', message: '请输入有效的排序序号', trigger: 'blur' },
  ],
}

function formatDuration(seconds: number | null | undefined): string {
  if (seconds == null || seconds <= 0) return '-'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${String(s).padStart(2, '0')}`
}

function truncateText(text: string | null | undefined, maxLen: number): string {
  if (!text) return ''
  return text.length > maxLen ? text.slice(0, maxLen) + '...' : text
}

function ensureBoolean(val: unknown): boolean {
  return val === 1 || val === true
}

const paginatedSongs = computed(() => {
  return songs.value
})

const columns: DataTableColumns<MusicSong> = [
  {
    title: 'ID',
    key: 'id',
    width: 60,
    align: 'center',
  },
  {
    title: '封面',
    key: 'coverUrl',
    width: 72,
    align: 'center',
    render(row: MusicSong) {
      if (row.coverUrl) {
        return h(NImage, {
          src: row.coverUrl,
          width: 48,
          height: 48,
          style: { borderRadius: '8px', objectFit: 'cover' },
          previewDisabled: true,
        })
      }
      return h(
        'div',
        { class: 'w-12 h-12 rounded-lg bg-slate-100 dark:bg-slate-700 flex items-center justify-center' },
        h(
          'svg',
          { class: 'w-5 h-5 text-slate-400', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' },
          h('path', {
            'stroke-linecap': 'round',
            'stroke-linejoin': 'round',
            'stroke-width': '2',
            d: 'M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3',
          }),
        ),
      )
    },
  },
  {
    title: '歌曲名',
    key: 'title',
    ellipsis: { tooltip: true },
  },
  {
    title: '艺术家',
    key: 'artist',
    width: 150,
    ellipsis: { tooltip: true },
    render(row: MusicSong) {
      if (!row.artist) return h('span', { class: 'text-slate-400 text-sm' }, '-')
      return row.artist
    },
  },
  {
    title: '歌词',
    key: 'lrcContent',
    width: 200,
    render(row: MusicSong) {
      if (!row.lrcContent) return h('span', { class: 'text-slate-400 text-sm' }, '-')
      const truncated = truncateText(row.lrcContent, 30)
      return h(
        NPopover,
        { trigger: 'hover', width: 'trigger', style: 'max-width: 360px; max-height: 200px; overflow-y: auto' },
        {
          trigger: () =>
            h('span', { class: 'text-sm text-slate-500 dark:text-slate-400 cursor-default' }, truncated),
          default: () =>
            h('pre', { class: 'text-xs whitespace-pre-wrap font-mono' }, row.lrcContent || ''),
        },
      )
    },
  },
  {
    title: '时长',
    key: 'duration',
    width: 80,
    align: 'center',
    render(row: MusicSong) {
      return formatDuration(row.duration)
    },
  },
  {
    title: '排序',
    key: 'sortOrder',
    width: 80,
    align: 'center',
  },
  {
    title: '启用',
    key: 'enabled',
    width: 80,
    align: 'center',
    render(row: MusicSong) {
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
    width: 160,
    render(row: MusicSong) {
      return formatDateTime(row.updatedAt || '')
    },
  },
  {
    title: '操作',
    key: 'actions',
    width: 150,
    render(row: MusicSong) {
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
                default: () => '确定删除该歌曲吗？',
              },
            ),
          ],
        },
      )
    },
  },
]

async function fetchSongs() {
  loading.value = true
  error.value = ''

  try {
    const res = await getAdminSongs(pagination.page, pagination.size)
    const data = res.data?.data

    if (!data) {
      songs.value = []
      pagination.total = 0
      return
    }

    songs.value = (data.records || []).map((item: MusicSong) => ({
      ...item,
      enabled: ensureBoolean(item.enabled),
    }))
    pagination.total = data.total || 0
    pagination.page = data.page || pagination.page
    pagination.size = data.size || pagination.size
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '加载歌曲列表失败'
    error.value = msg
    songs.value = []
    pagination.total = 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number) {
  pagination.page = page
  fetchSongs()
}

function handlePageSizeChange(size: number) {
  pagination.size = size
  pagination.page = 1
  fetchSongs()
}

function openCreateModal() {
  isEditing.value = false
  editingId.value = null
  form.title = ''
  form.artist = ''
  form.coverUrl = ''
  form.audioUrl = ''
  form.lrcContent = ''
  form.duration = 0
  form.sortOrder = 0
  form.enabled = true
  modalVisible.value = true
}

async function openEditModal(id: number) {
  isEditing.value = true
  editingId.value = id

  try {
    const res = await getAdminSongDetail(id)
    const data = res.data?.data
    if (data) {
      form.title = data.title || ''
      form.artist = data.artist || ''
      form.coverUrl = data.coverUrl || ''
      form.audioUrl = data.audioUrl || ''
      form.lrcContent = data.lrcContent || ''
      form.duration = data.duration ?? 0
      form.sortOrder = data.sortOrder ?? 0
      form.enabled = ensureBoolean(data.enabled)
    }
    modalVisible.value = true
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '获取歌曲详情失败'
    notification.error({ title: '错误', description: msg })
  }
}

function resetForm() {
  form.title = ''
  form.artist = ''
  form.coverUrl = ''
  form.audioUrl = ''
  form.lrcContent = ''
  form.duration = 0
  form.sortOrder = 0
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

  const payload: MusicSongForm = {
    title: form.title.trim(),
    artist: form.artist || undefined,
    coverUrl: form.coverUrl || undefined,
    audioUrl: form.audioUrl.trim(),
    lrcContent: form.lrcContent || undefined,
    duration: form.duration ?? 0,
    sortOrder: form.sortOrder ?? 0,
    enabled: form.enabled,
  }

  try {
    if (isEditing.value && editingId.value !== null) {
      await updateSong(editingId.value, payload)
      notification.success({ title: '成功', description: '歌曲更新成功' })
    } else {
      await createSong(payload)
      notification.success({ title: '成功', description: '歌曲创建成功' })
    }
    modalVisible.value = false
    await fetchSongs()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id: number) {
  try {
    const res = await deleteSong(id)
    const details = (res.data as any)?.data as {
      deletedFiles?: string[]
      missingFiles?: string[]
    } | undefined

    let description = '歌曲记录已从数据库中永久删除'
    if (details) {
      const deletedCount = (details.deletedFiles || []).length
      const missingCount = (details.missingFiles || []).length
      if (deletedCount > 0) {
        description += `，同时清理了 ${deletedCount} 个关联文件`
      }
      if (missingCount > 0) {
        description += `，${missingCount} 个文件未找到（可能已被手动删除）`
      }
    }

    notification.success({
      title: '删除成功',
      description,
      duration: 4000,
    })

    if (songs.value.length === 1 && pagination.page > 1) {
      pagination.page--
    }
    await fetchSongs()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '删除失败'
    notification.error({ title: '删除失败', description: msg, duration: 5000 })
  }
}

async function handleEnabledToggle(id: number, enabled: boolean) {
  try {
    await updateSong(id, { enabled } as Partial<MusicSongForm>)
    notification.success({ title: '成功', description: enabled ? '歌曲已启用' : '歌曲已禁用' })
    await fetchSongs()
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '操作失败'
    notification.error({ title: '错误', description: msg })
    await fetchSongs()
  }
}

function triggerCoverInput() {
  coverInputRef.value?.click()
}

function triggerAudioInput() {
  audioInputRef.value?.click()
}

async function handleCoverFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  uploadLoading.value = true
  try {
    const res = await uploadFile(file, 'image')
    const url = res.data?.data?.url
    if (url) {
      form.coverUrl = url
      notification.success({ title: '成功', description: '封面上传成功' })
    }
  } catch (err: unknown) {
    const msg = (err as any)?.response?.data?.message || (err as any)?.message || '上传失败'
    notification.error({ title: '错误', description: msg })
  } finally {
    uploadLoading.value = false
    target.value = ''
  }
}

async function handleAudioFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  const allowedExtensions = ['.mp3', '.mp4', '.flac']
  const fileName = file.name.toLowerCase()
  const isValidExt = allowedExtensions.some(ext => fileName.endsWith(ext))
  if (!isValidExt) {
    notification.error({ title: '格式错误', description: '仅支持 mp3/mp4/flac 格式的音频文件' })
    target.value = ''
    return
  }

  const maxSize = 100 * 1024 * 1024
  if (file.size > maxSize) {
    notification.error({ title: '文件过大', description: `音频文件最大支持 100MB，当前 ${(file.size / 1024 / 1024).toFixed(1)}MB` })
    target.value = ''
    return
  }

  uploadLoading.value = true
  try {
    const res = await uploadFile(file, 'music')
    const url = res.data?.data?.url
    if (url) {
      form.audioUrl = url
      notification.success({ title: '成功', description: '音频上传成功' })
    }
  } catch (err: unknown) {
    const axiosErr = err as any
    let msg = '上传失败'
    if (axiosErr?.response?.data?.message) {
      msg = axiosErr.response.data.message
    } else if (axiosErr?.message?.includes('Network Error')) {
      msg = '网络连接失败，请检查后端服务是否运行，或文件是否过大'
    } else if (axiosErr?.message) {
      msg = axiosErr.message
    }
    notification.error({ title: '上传失败', description: msg })
  } finally {
    uploadLoading.value = false
    target.value = ''
  }
}

onMounted(() => {
  fetchSongs()
})
</script>