import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { FrontendModuleConfig } from '@/types'

/**
 * 前台模块配置 Store
 * 缓存从后端获取的模块配置（enabled / sortOrder / extraConfig）
 */
export const useFrontendModulesStore = defineStore('frontendModules', () => {
  const modules = ref<FrontendModuleConfig[]>([])
  const loading = ref(false)

  /** 已启用且按 sortOrder 排序的模块列表 */
  const enabledSortedModules = computed(() =>
    modules.value
      .filter((m) => m.enabled)
      .sort((a, b) => a.sortOrder - b.sortOrder)
  )

  /** 根据 moduleKey 获取单个模块配置 */
  function getModuleConfig(key: string): FrontendModuleConfig | undefined {
    return modules.value.find((m) => m.moduleKey === key)
  }

  /** 设置模块列表 */
  function setModules(list: FrontendModuleConfig[]) {
    modules.value = list
  }

  return {
    modules,
    loading,
    enabledSortedModules,
    getModuleConfig,
    setModules,
  }
})
