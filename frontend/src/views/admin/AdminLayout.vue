<template>
  <n-config-provider :theme="naiveTheme" :theme-overrides="themeOverrides">
    <n-notification-provider>
      <n-message-provider>
        <n-layout has-sider class="min-h-screen transition-colors duration-300">
          <n-layout-sider
            bordered
            :width="240"
            :collapsed-width="64"
            collapse-mode="width"
            :collapsed="collapsed"
            show-trigger="bar"
            :style="{
              '--n-border-color': isDark ? '#334155' : '#e2e8f0',
            }"
            class="transition-all duration-300 ease-bounce-sm"
            @collapse="collapsed = true"
            @expand="collapsed = false"
          >
            <div class="h-16 flex items-center justify-center border-b border-slate-200 dark:border-slate-700 px-4 overflow-hidden transition-all duration-300">
              <div class="flex items-center gap-2 min-w-0">
                <div class="w-8 h-8 rounded-lg bg-primary flex items-center justify-center flex-shrink-0">
                  <svg class="w-5 h-5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zm10 0a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zm10 0a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z" />
                  </svg>
                </div>
                <transition name="fade-slide">
                  <span v-if="!collapsed" class="text-base font-semibold text-slate-900 dark:text-slate-100 whitespace-nowrap">后台管理</span>
                </transition>
              </div>
            </div>

            <n-menu
              :value="activeMenuKey"
              :collapsed="collapsed"
              :options="menuOptions"
              :collapsed-width="64"
              :indent="24"
              @update:value="handleMenuClick"
            />

            <div class="absolute bottom-0 left-0 right-0 border-t border-slate-200 dark:border-slate-700 p-3">
              <button
                class="flex items-center gap-2 rounded-lg p-2 cursor-pointer transition-all duration-150 hover:bg-slate-100 dark:hover:bg-slate-800 group w-full"
                @click="handleLogout"
              >
                <div class="w-8 h-8 rounded-full bg-slate-200 dark:bg-slate-700 flex items-center justify-center flex-shrink-0 group-hover:bg-red-100 dark:group-hover:bg-red-900/30 transition-colors duration-150">
                  <svg class="w-4 h-4 text-slate-500 dark:text-slate-400 group-hover:text-red-500 dark:group-hover:text-red-400 transition-colors duration-150" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                      d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                  </svg>
                </div>
                <transition name="fade-slide">
                  <span v-if="!collapsed" class="text-sm text-slate-500 dark:text-slate-400 group-hover:text-red-500 dark:group-hover:text-red-400 transition-colors duration-150 whitespace-nowrap">退出登录</span>
                </transition>
              </button>
            </div>
          </n-layout-sider>

          <n-layout>
            <n-layout-header bordered class="h-16 flex items-center justify-between px-6 bg-white dark:bg-slate-900 transition-colors duration-300" :style="{ '--n-border-color': isDark ? '#334155' : '#e2e8f0' }">
              <div class="flex items-center gap-3">
                <span class="text-xs font-medium text-slate-400 dark:text-slate-500 uppercase tracking-wider select-none">Dashboard</span>
              </div>

              <div class="flex items-center gap-4">
                <div class="flex items-center gap-3">
                  <div class="w-9 h-9 rounded-full bg-primary/15 dark:bg-primary/20 flex items-center justify-center ring-2 ring-primary/10">
                    <span class="text-sm font-semibold text-primary">{{ adminInitial }}</span>
                  </div>
                  <div class="hidden sm:flex flex-col items-end">
                    <span class="text-sm font-medium text-slate-700 dark:text-slate-200 leading-tight">
                      {{ authStore.username || '管理员' }}
                    </span>
                    <span class="text-xs text-slate-400 dark:text-slate-500 leading-tight">超级管理员</span>
                  </div>
                </div>

                <div class="w-px h-8 bg-slate-200 dark:bg-slate-700 hidden sm:block"></div>

                <n-button
                  text
                  class="!text-slate-400 hover:!text-red-500 dark:!text-slate-500 dark:hover:!text-red-400 !transition-colors !duration-150"
                  @click="handleLogout"
                >
                  <template #icon>
                    <svg class="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                        d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1" />
                    </svg>
                  </template>
                </n-button>
              </div>
            </n-layout-header>

            <n-layout-content class="p-6 bg-slate-50 dark:bg-slate-800 min-h-[calc(100vh-4rem)] transition-colors duration-300">
              <router-view />
            </n-layout-content>
          </n-layout>
        </n-layout>
      </n-message-provider>
    </n-notification-provider>
  </n-config-provider>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, h } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  NConfigProvider, NLayout, NLayoutSider, NLayoutHeader, NLayoutContent,
  NMenu, NButton, NIcon, NMessageProvider, NNotificationProvider,
} from 'naive-ui'
import { useAuthStore } from '@/stores/modules/auth'
import { useNaiveTheme } from '@/composables/useNaiveTheme'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const { naiveTheme, themeOverrides, isDark } = useNaiveTheme()

const collapsed = ref(false)

const adminInitial = computed(() => {
  const name = authStore.username || '管理员'
  return name.charAt(0).toUpperCase()
})

const renderIcon = (iconName: string) => {
  const icons: Record<string, () => ReturnType<typeof h>> = {
    dashboard: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M4 6a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2V6zm10 0a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2V6zM4 16a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2H6a2 2 0 01-2-2v-2zm10 0a2 2 0 012-2h2a2 2 0 012 2v2a2 2 0 01-2 2h-2a2 2 0 01-2-2v-2z' })
    ]),
    article: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M19 20H5a2 2 0 01-2-2V6a2 2 0 012-2h10a2 2 0 012 2v1m2 13a2 2 0 01-2-2V7m2 13a2 2 0 002-2V9a2 2 0 00-2-2h-2m-4-3H9M7 16h6M7 8h6v4H7V8z' })
    ]),
    category: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M7 7h.01M7 3h5c.512 0 1.024.195 1.414.586l7 7a2 2 0 010 2.828l-7 7a2 2 0 01-2.828 0l-7-7A1.994 1.994 0 013 12V7a4 4 0 014-4z' })
    ]),
    project: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4' })
    ]),
    music: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 19V6l12-3v13M9 19c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zm12-3c0 1.105-1.343 2-3 2s-3-.895-3-2 1.343-2 3-2 3 .895 3 2zM9 10l12-3' })
    ]),
    modules: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M4 6h16M4 12h16M4 18h16' })
    ]),
    log: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M9 5H7a2 2 0 00-2 2v10a2 2 0 002 2h8a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-3 7h3m-3 4h3m-6-4h.01M9 16h.01' })
    ]),
    friend: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1' })
    ]),
    message: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z' })
    ]),
    settings: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M10.325 4.317c.426-1.756 2.924-1.756 3.35 0a1.724 1.724 0 002.573 1.066c1.543-.94 3.31.826 2.37 2.37a1.724 1.724 0 001.066 2.573c1.756.426 1.756 2.924 0 3.35a1.724 1.724 0 00-1.066 2.573c.94 1.543-.826 3.31-2.37 2.37a1.724 1.724 0 00-2.573 1.066c-.426 1.756-2.924 1.756-3.35 0a1.724 1.724 0 00-2.573-1.066c-1.543.94-3.31-.826-2.37-2.37a1.724 1.724 0 00-1.066-2.573c-1.756-.426-1.756-2.924 0-3.35a1.724 1.724 0 001.066-2.573c-.94-1.543.826-3.31 2.37-2.37.996.608 2.296.07 2.572-1.065z' }),
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M15 12a3 3 0 11-6 0 3 3 0 016 0z' })
    ]),
    account: () => h('svg', { class: 'w-5 h-5', fill: 'none', stroke: 'currentColor', viewBox: '0 0 24 24' }, [
      h('path', { 'stroke-linecap': 'round', 'stroke-linejoin': 'round', 'stroke-width': '2', d: 'M16 7a4 4 0 11-8 0 4 4 0 018 0zM12 14a7 7 0 00-7 7h14a7 7 0 00-7-7z' })
    ]),
  }
  return () => h(NIcon, null, { default: icons[iconName] || icons.dashboard })
}

const menuOptions = [
  { label: '仪表盘', key: '/admin/dashboard', icon: renderIcon('dashboard') },
  { label: '文章管理', key: '/admin/articles', icon: renderIcon('article') },
  { label: '分类管理', key: '/admin/categories', icon: renderIcon('category') },
  { label: '作品管理', key: '/admin/projects', icon: renderIcon('project') },
  { label: '音乐管理', key: '/admin/music', icon: renderIcon('music') },
  { label: '模块配置', key: '/admin/modules', icon: renderIcon('modules') },
  { label: '留言管理', key: '/admin/messages', icon: renderIcon('message') },
  { label: '操作日志', key: '/admin/logs', icon: renderIcon('log') },
  { label: '友链管理', key: '/admin/friends', icon: renderIcon('friend') },
  { label: '站点设置', key: '/admin/settings', icon: renderIcon('settings') },
  { label: '账号设置', key: '/admin/account', icon: renderIcon('account') },
]

const activeMenuKey = computed(() => {
  const path = route.path
  if (path.startsWith('/admin/articles')) return '/admin/articles'
  if (path.startsWith('/admin/categories')) return '/admin/categories'
  if (path.startsWith('/admin/projects')) return '/admin/projects'
  if (path.startsWith('/admin/music')) return '/admin/music'
  if (path.startsWith('/admin/modules')) return '/admin/modules'
  if (path.startsWith('/admin/messages')) return '/admin/messages'
  if (path.startsWith('/admin/logs')) return '/admin/logs'
  if (path.startsWith('/admin/friends')) return '/admin/friends'
  if (path.startsWith('/admin/account')) return '/admin/account'
  return path
})

function handleMenuClick(key: string) {
  router.push(key)
}

function handleLogout() {
  authStore.logout()
  router.push('/admin/login')
}

onMounted(() => {
  authStore.initialize()
  if (!authStore.isLoggedIn) {
    router.push({ name: 'AdminLogin', query: { redirect: route.fullPath } })
  }
})
</script>

<style scoped>
.fade-slide-enter-active {
  transition: opacity 0.2s ease, transform 0.2s cubic-bezier(0.2, 0.9, 0.4, 1.1);
}

.fade-slide-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(-8px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-4px);
}
</style>