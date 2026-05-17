<template>
  <n-config-provider :theme="naiveTheme" :theme-overrides="themeOverrides">
    <div class="min-h-screen flex items-center justify-center bg-slate-100 dark:bg-slate-800 p-4 transition-colors duration-300">
      <div class="w-full max-w-md animate-fade-in-up">
        <div class="text-center mb-8">
          <div class="mx-auto w-16 h-16 rounded-full bg-primary/20 flex items-center justify-center mb-4 ring-4 ring-primary/10">
            <svg class="w-8 h-8 text-primary" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                d="M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z" />
            </svg>
          </div>
          <h1 class="text-2xl font-bold text-slate-900 dark:text-slate-100">后台管理</h1>
          <p class="mt-2 text-sm text-slate-500 dark:text-slate-400">请使用管理员账号登录</p>
        </div>

        <div
          class="backdrop-blur-xl bg-white/80 dark:bg-slate-900/80 rounded-card shadow-card p-8 border border-slate-200/60 dark:border-slate-700/60 transition-all duration-300 hover:shadow-card-hover"
        >
          <n-form ref="formRef" :model="form" :rules="rules" @submit.prevent>
            <n-form-item path="username" label="用户名">
              <n-input
                v-model:value="form.username"
                placeholder="请输入用户名"
                size="large"
                :disabled="loading"
                class="login-input"
                @keydown.enter="handleLogin"
              />
            </n-form-item>
            <n-form-item path="password" label="密码">
              <n-input
                v-model:value="form.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                :disabled="loading"
                show-password-on="click"
                class="login-input"
                @keydown.enter="handleLogin"
              />
            </n-form-item>

            <n-alert v-if="errorMsg" :title="errorMsg" type="error" class="mb-4" closable @close="errorMsg = ''" />

            <n-button
              type="primary"
              size="large"
              block
              :loading="loading"
              @click="handleLogin"
              class="mt-2 !rounded-btn !font-medium tracking-wider"
              :style="{
                '--n-color': '#38bdf8',
                '--n-color-hover': '#7dd3fc',
                '--n-color-pressed': '#0ea5e9',
                '--n-text-color': '#ffffff',
                '--n-ripple-color': '#38bdf8',
              }"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </n-button>
          </n-form>
        </div>

        <p class="mt-6 text-center text-xs text-slate-400 dark:text-slate-500">
          连续失败 5 次将被锁定 15 分钟
        </p>
      </div>
    </div>
  </n-config-provider>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NConfigProvider, NForm, NFormItem, NInput, NButton, NAlert,
  type FormInst, type FormRules,
} from 'naive-ui'
import { useAuthStore } from '@/stores/modules/auth'
import { useNaiveTheme } from '@/composables/useNaiveTheme'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const { naiveTheme, themeOverrides } = useNaiveTheme()

const formRef = ref<FormInst | null>(null)
const loading = ref(false)
const errorMsg = ref('')

const form = ref({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

onMounted(() => {
  authStore.initialize()
  if (authStore.isLoggedIn) {
    const redirect = route.query.redirect as string
    router.push(redirect || '/admin/dashboard')
  }
})

async function handleLogin() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  loading.value = true
  errorMsg.value = ''

  try {
    await authStore.login({
      username: form.value.username,
      password: form.value.password,
    })
    const redirect = route.query.redirect as string
    router.push(redirect || '/admin/dashboard')
  } catch (err: any) {
    const httpCode = err?.response?.status
    const bizMsg = err?.response?.data?.message || err?.message || ''

    if (bizMsg.includes('锁定')) {
      errorMsg.value = '账户已被锁定，请15分钟后重试'
    } else if (httpCode === 400 || httpCode === 401) {
      errorMsg.value = '用户名或密码错误'
    } else {
      errorMsg.value = bizMsg || '登录失败，请重试'
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.animate-fade-in-up {
  animation: loginFadeInUp 0.2s cubic-bezier(0.2, 0.9, 0.4, 1.1) both;
}

@keyframes loginFadeInUp {
  from {
    opacity: 0;
    transform: translateY(24px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-input :deep(.n-input) {
  --n-border-focus: #38bdf8;
  --n-box-shadow-focus: 0 0 0 3px rgba(56, 189, 248, 0.15);
  --n-caret-color: #38bdf8;
  --n-loading-color: #38bdf8;
}

.login-input :deep(.n-input__border) {
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.login-input :deep(.n-input:focus-within) {
  --n-border: #38bdf8;
}
</style>