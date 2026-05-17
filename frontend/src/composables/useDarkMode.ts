import { ref } from 'vue'

const STORAGE_KEY = 'theme'
const DARK_CLASS = 'dark'

const isDark = ref(false)

/** 从 localStorage 或系统偏好初始化暗色模式 */
function initDarkMode(): void {
  const stored = localStorage.getItem(STORAGE_KEY)
  if (stored === 'dark') {
    isDark.value = true
  } else if (stored === 'light') {
    isDark.value = false
  } else {
    isDark.value = window.matchMedia('(prefers-color-scheme: dark)').matches
  }
  applyDarkMode()
}

/** 应用暗色模式到 DOM */
function applyDarkMode(): void {
  document.documentElement.classList.toggle(DARK_CLASS, isDark.value)
  localStorage.setItem(STORAGE_KEY, isDark.value ? 'dark' : 'light')
}

/** 切换暗色模式 */
function toggleDark(): void {
  isDark.value = !isDark.value
  applyDarkMode()
}

// 初始化
initDarkMode()

// 监听系统主题变化
window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
  if (!localStorage.getItem(STORAGE_KEY)) {
    isDark.value = e.matches
    applyDarkMode()
  }
})

export function useDarkMode() {
  return {
    isDark,
    toggleDark,
  }
}
