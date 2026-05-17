<template>
  <header class="sticky top-0 z-50 bg-white/80 dark:bg-slate-900/80 backdrop-blur-lg border-b border-slate-200/60 dark:border-slate-800/60 transition-colors duration-300">
    <div class="max-w-6xl mx-auto px-4 h-16 flex items-center justify-between">
      <router-link to="/" class="text-xl font-bold text-slate-900 dark:text-slate-100 hover:text-primary transition-colors duration-150 ease-bounce-sm">
        {{ siteTitle }}
      </router-link>
      <nav class="hidden md:flex items-center gap-6">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="text-sm text-slate-600 dark:text-slate-400 hover:text-primary transition-colors duration-150 ease-bounce-sm relative after:absolute after:bottom-[-4px] after:left-0 after:h-[2px] after:w-0 after:bg-primary after:transition-all after:duration-200 hover:after:w-full"
        >
          {{ item.label }}
        </router-link>
      </nav>
      <div class="md:hidden">
        <button
          class="p-2 text-slate-600 dark:text-slate-400 hover:text-primary transition-colors duration-150 rounded-btn"
          aria-label="菜单"
          :aria-expanded="mobileMenuOpen"
          @click="mobileMenuOpen = !mobileMenuOpen"
        >
          <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 6h16M4 12h16M4 18h16" />
          </svg>
        </button>
      </div>
    </div>
  <transition name="mobile-menu">
      <div
        v-if="mobileMenuOpen"
        class="md:hidden border-t border-slate-200/60 dark:border-slate-800/60 bg-white/95 dark:bg-slate-900/95 backdrop-blur-lg"
      >
        <nav class="max-w-6xl mx-auto px-4 py-3 flex flex-col gap-1">
          <router-link
            v-for="item in navItems"
            :key="item.path"
            :to="item.path"
            class="block px-4 py-2.5 text-sm text-slate-600 dark:text-slate-400 hover:text-primary hover:bg-slate-50 dark:hover:bg-slate-800 rounded-btn transition-colors duration-150"
            @click="mobileMenuOpen = false"
          >
            {{ item.label }}
          </router-link>
        </nav>
      </div>
    </transition>
  </header>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const mobileMenuOpen = ref(false)

withDefaults(defineProps<{
  siteTitle?: string
  navItems?: { label: string; path: string }[]
}>(), {
  siteTitle: '个人网站',
  navItems: () => [],
})
</script>
