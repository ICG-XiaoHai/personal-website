<template>
  <div class="max-w-2xl mx-auto space-y-6">
    <div class="bg-white dark:bg-slate-800 rounded-2xl border border-slate-200 dark:border-slate-700 p-6 transition-colors duration-300">
      <div class="flex items-center gap-4 mb-6">
        <div class="w-14 h-14 rounded-full bg-primary/15 dark:bg-primary/20 flex items-center justify-center ring-2 ring-primary/10">
          <span class="text-xl font-bold text-primary">{{ accountInfo ? accountInfo.username.charAt(0).toUpperCase() : 'A' }}</span>
        </div>
        <div>
          <h2 class="text-lg font-semibold text-slate-900 dark:text-slate-100">账号信息</h2>
          <p class="text-sm text-slate-500 dark:text-slate-400">管理您的账号和密码</p>
        </div>
      </div>

      <div v-if="loading" class="flex justify-center py-8">
        <n-spin size="small" />
      </div>

      <div v-else-if="accountInfo" class="space-y-3">
        <div class="flex justify-between items-center py-2.5 border-b border-slate-100 dark:border-slate-700">
          <span class="text-sm text-slate-500 dark:text-slate-400">用户名</span>
          <span class="text-sm font-medium text-slate-900 dark:text-slate-100">{{ maskUsername(accountInfo.username) }}</span>
        </div>
        <div class="flex justify-between items-center py-2.5 border-b border-slate-100 dark:border-slate-700">
          <span class="text-sm text-slate-500 dark:text-slate-400">角色</span>
          <span class="text-sm font-medium text-slate-900 dark:text-slate-100">超级管理员</span>
        </div>
        <div class="flex justify-between items-center py-2.5 border-b border-slate-100 dark:border-slate-700" v-if="accountInfo.lastLoginTime">
          <span class="text-sm text-slate-500 dark:text-slate-400">最后登录</span>
          <span class="text-sm font-medium text-slate-900 dark:text-slate-100">{{ formatTime(accountInfo.lastLoginTime) }}</span>
        </div>
        <div class="flex justify-between items-center py-2.5" v-if="accountInfo.createdAt">
          <span class="text-sm text-slate-500 dark:text-slate-400">创建时间</span>
          <span class="text-sm font-medium text-slate-900 dark:text-slate-100">{{ formatTime(accountInfo.createdAt) }}</span>
        </div>
      </div>
    </div>

    <div class="bg-white dark:bg-slate-800 rounded-2xl border border-slate-200 dark:border-slate-700 p-6 transition-colors duration-300">
      <h3 class="text-base font-semibold text-slate-900 dark:text-slate-100 mb-4">修改用户名</h3>
      <n-form ref="usernameFormRef" :model="usernameForm" :rules="usernameRules" label-placement="top">
        <n-form-item path="newUsername" label="新用户名">
          <n-input
            v-model:value="usernameForm.newUsername"
            placeholder="请输入新用户名（3-20位字母或数字）"
            :maxlength="20"
            :disabled="usernameSubmitting"
          />
        </n-form-item>
        <div class="flex justify-end">
          <n-button
            type="primary"
            :loading="usernameSubmitting"
            :disabled="!usernameForm.newUsername.trim()"
            @click="handleUpdateUsername"
          >
            保存用户名
          </n-button>
        </div>
      </n-form>
    </div>

    <div class="bg-white dark:bg-slate-800 rounded-2xl border border-slate-200 dark:border-slate-700 p-6 transition-colors duration-300">
      <h3 class="text-base font-semibold text-slate-900 dark:text-slate-100 mb-4">修改密码</h3>
      <n-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-placement="top">
        <n-form-item path="oldPassword" label="当前密码">
          <n-input
            v-model:value="passwordForm.oldPassword"
            type="password"
            placeholder="请输入当前密码"
            show-password-on="click"
            :disabled="passwordSubmitting"
          />
        </n-form-item>
        <n-form-item path="newPassword" label="新密码">
          <n-input
            v-model:value="passwordForm.newPassword"
            type="password"
            placeholder="8-32位，至少包含字母和数字"
            show-password-on="click"
            :disabled="passwordSubmitting"
          />
        </n-form-item>
        <n-form-item path="confirmPassword" label="确认新密码">
          <n-input
            v-model:value="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password-on="click"
            :disabled="passwordSubmitting"
          />
        </n-form-item>
        <div class="flex justify-end">
          <n-button
            type="primary"
            :loading="passwordSubmitting"
            :disabled="!passwordForm.oldPassword || !passwordForm.newPassword || !passwordForm.confirmPassword"
            @click="handleChangePassword"
          >
            修改密码
          </n-button>
        </div>
      </n-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  NForm, NFormItem, NInput, NButton, NSpin,
  type FormInst, type FormRules,
} from 'naive-ui'
import { useMessage, useDialog } from 'naive-ui'
import { getAccountInfo, updateUsername, changePassword } from '@/api/account'
import { useAuthStore } from '@/stores/modules/auth'
import type { AccountInfo } from '@/types'

const router = useRouter()
const message = useMessage()
const dialog = useDialog()
const authStore = useAuthStore()

const loading = ref(true)
const accountInfo = ref<AccountInfo | null>(null)
const usernameSubmitting = ref(false)
const passwordSubmitting = ref(false)
const usernameFormRef = ref<FormInst | null>(null)
const passwordFormRef = ref<FormInst | null>(null)

const usernameForm = reactive({ newUsername: '' })
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const usernameRules: FormRules = {
  newUsername: [
    { required: true, message: '请输入新用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在3-20个字符之间', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '用户名只能包含字母、数字和下划线',
      trigger: 'blur',
    },
  ],
}

const validatePasswordComplex = (_rule: unknown, value: string): boolean => {
  if (!value) return true
  if (value.length < 8) {
    throw new Error('新密码长度至少为8位')
  }
  if (!/[a-zA-Z]/.test(value)) {
    throw new Error('新密码需包含至少一个字母')
  }
  if (!/[0-9]/.test(value)) {
    throw new Error('新密码需包含至少一个数字')
  }
  return true
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { validator: validatePasswordComplex, trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_rule: unknown, value: string) => {
        if (value !== passwordForm.newPassword) {
          throw new Error('两次输入的密码不一致')
        }
        return true
      },
      trigger: 'blur',
    },
  ],
}

function maskUsername(name: string): string {
  if (name.length <= 2) return name
  if (name.length === 3) return name.charAt(0) + '*' + name.charAt(2)
  return name.charAt(0) + '***' + name.charAt(name.length - 1)
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

async function fetchAccountInfo() {
  loading.value = true
  try {
    const res = await getAccountInfo()
    accountInfo.value = res.data.data
  } catch (err: unknown) {
    const msg = (err as any)?.message || '获取账号信息失败'
    message.error(msg)
  } finally {
    loading.value = false
  }
}

async function handleUpdateUsername() {
  try {
    await usernameFormRef.value?.validate()
  } catch {
    return
  }

  const newName = usernameForm.newUsername.trim()
  const currentName = accountInfo.value?.username

  if (newName === currentName) {
    message.warning('新用户名与当前用户名相同')
    return
  }

  usernameSubmitting.value = true
  try {
    await updateUsername(newName)
    message.success('用户名修改成功，即将跳转到登录页')
    setTimeout(() => {
      authStore.logout()
      router.push('/admin/login')
    }, 1500)
  } catch (err: unknown) {
    const msg = (err as any)?.message || '修改用户名失败'
    message.error(msg)
  } finally {
    usernameSubmitting.value = false
  }
}

async function handleChangePassword() {
  try {
    await passwordFormRef.value?.validate()
  } catch {
    return
  }

  if (passwordForm.newPassword === passwordForm.oldPassword) {
    message.warning('新密码不能与当前密码相同')
    return
  }

  passwordSubmitting.value = true
  try {
    await changePassword(passwordForm.oldPassword, passwordForm.newPassword)
    message.success('密码修改成功，即将跳转到登录页')
    setTimeout(() => {
      authStore.logout()
      router.push('/admin/login')
    }, 1500)
  } catch (err: unknown) {
    const msg = (err as any)?.message || '修改密码失败'
    message.error(msg)
  } finally {
    passwordSubmitting.value = false
  }
}

onMounted(() => {
  fetchAccountInfo()
})
</script>