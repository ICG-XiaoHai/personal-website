import { computed } from 'vue'
import { darkTheme, type GlobalThemeOverrides } from 'naive-ui'
import { useDarkMode } from './useDarkMode'

/** Naive UI 主题变量覆盖 (天蓝色主色) */
const themeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: '#38bdf8',
    primaryColorHover: '#7dd3fc',
    primaryColorPressed: '#0ea5e9',
    primaryColorSuppl: '#38bdf8',
    borderRadius: '8px',
  },
  Menu: {
    itemColorActive: 'rgba(56,189,248,0.12)',
    itemColorActiveHover: 'rgba(56,189,248,0.18)',
    itemTextColorActive: '#38bdf8',
    itemTextColorActiveHover: '#38bdf8',
    itemIconColorActive: '#38bdf8',
    itemIconColorActiveHover: '#38bdf8',
    itemColorActiveCollapsed: 'rgba(56,189,248,0.12)',
    itemTextColorActiveCollapsed: '#38bdf8',
    itemIconColorActiveCollapsed: '#38bdf8',
    itemColorHover: 'rgba(56,189,248,0.06)',
    itemTextColorHover: '#38bdf8',
    itemIconColorHover: '#38bdf8',
    arrowColorActive: '#38bdf8',
    arrowColorHover: '#38bdf8',
  },
}

export function useNaiveTheme() {
  const { isDark } = useDarkMode()

  const naiveTheme = computed(() => (isDark.value ? darkTheme : null))

  return {
    naiveTheme,
    themeOverrides,
    isDark,
  }
}
