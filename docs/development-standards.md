# 开发规范计划

## 一、代码风格与命名规范

### 1.1 TypeScript / Vue

| 类别 | 规范 | 示例 |
|------|------|------|
| 文件名 | kebab-case | `article-list.vue`, `use-dark-mode.ts` |
| 组件名 | PascalCase | `ArticleList`, `HeroBanner` |
| 变量/函数 | camelCase | `fetchData`, `moduleVisible` |
| 常量 | UPPER_SNAKE_CASE | `MODULE_KEYS`, `MAX_RETRY_COUNT` |
| 类型/接口 | PascalCase | `ArticleSummary`, `PageData<T>` |
| Store | camelCase `useXxxStore` | `useAuthStore` |
| Composable | camelCase `useXxx` | `useDarkMode` |
| 目录名 | kebab-case | `api/`, `composables/`, `views/front/` |

### 1.2 Vue SFC 结构顺序

```vue
<template>
  <!-- 模板 -->
</template>

<script setup lang="ts">
// 1. 导入：Vue 核心 → 第三方库 → 项目内部
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { NButton } from 'naive-ui'
import { getSomeData } from '@/api/some'
import MyComponent from '@/components/MyComponent.vue'

// 2. Props / Emits
interface Props { title: string; count?: number }
const props = withDefaults(defineProps<Props>(), { count: 0 })
const emit = defineEmits<{ update: [value: number] }>()

// 3. 响应式状态
const loading = ref(false)
const data = ref<ItemType[]>([])

// 4. 计算属性
const filtered = computed(() => data.value.filter(...))

// 5. 方法
function handleClick() { /* ... */ }

// 6. 生命周期
onMounted(() => { fetchData() })
</script>

<style scoped>
/* 仅在 Tailwind 无法满足时使用 */
</style>
```

### 1.3 后端 Java

| 类别 | 规范 | 示例 |
|------|------|------|
| 类名 | PascalCase | `ArticleController`, `SiteConfigService` |
| 方法名 | camelCase | `getArticleById()`, `updateModuleConfig()` |
| 常量 | UPPER_SNAKE_CASE | `DEFAULT_PAGE_SIZE` |
| 包名 | 全小写 | `com.example.personalweb.controller` |
| DTO | 后缀 Request/VO/Result | `ArticleRequest`, `ArticleVO`, `Result<T>` |
| Entity | 对应表名 | `Article`, `SiteConfig` |

### 1.4 CSS / Tailwind

- **优先使用 Tailwind 原子类**，避免自定义 CSS
- 暗色模式：所有颜色必须有 `dark:` 变体
- 自定义动画：在 `tailwind.config.js` 中声明，不在 CSS 中硬编码
- `<style scoped>` 仅用于 Tailwind 无法覆盖的复杂场景（如极光背景渐变）

---

## 二、组件开发标准

### 2.1 组件分类

| 类型 | 位置 | 规则 |
|------|------|------|
| 页面视图 | `views/` | 路由入口，负责数据获取和组件组合 |
| 业务组件 | `components/front/` | 独立功能模块，自包含 UI 和数据 |
| 通用组件 | `components/common/` | 跨场景复用，无业务耦合 |
| 后台组件 | `components/admin/` | 后台管理 UI 模式 |

### 2.2 三态覆盖（强制）

每个涉及异步数据的组件**必须**覆盖四种状态：

```vue
<template>
  <div v-if="loading"><LoadingSpinner /></div>
  <div v-else-if="error"><ErrorMessage :message="error" :retry="true" @retry="fetchData" /></div>
  <div v-else-if="!data.length"><EmptyState description="暂无数据" /></div>
  <div v-else>
    <!-- 正常内容 -->
  </div>
</template>
```

### 2.3 Props 设计原则

1. **使用 TypeScript interface** 定义 props
2. **所有非必填 props 使用 `?`** + `withDefaults` 提供默认值
3. **布尔 props 使用 `??`** 而非 `||`（避免 `false` 被替换）
4. **复杂类型使用函数返回默认值**：
   ```ts
   withDefaults(defineProps<{
     items: ItemType[]
   }>(), {
     items: () => []
   })
   ```

### 2.4 响应式最佳实践

```ts
// ✅ 推荐：解构时保留响应式
const { token, username } = storeToRefs(authStore)

// ✅ 推荐：computed 而非方法中计算
const filtered = computed(() => data.value.filter(...))

// ❌ 避免：reactive + getter 用于 ref 绑定（useIntersectionObserver 不兼容）
const refs = reactive({})  // ❌
refs[key] = (el) => { /* ... */ }  // ❌

// ✅ 正确：使用独立的 ref
const moduleRefs: Record<string, ReturnType<typeof ref<HTMLElement | null>>> = {}
moduleRefs[key] = ref<HTMLElement | null>(null)
```

### 2.5 事件处理规范

- 子 → 父通信使用 `defineEmits`，命名使用 camelCase
- 跨组件通信使用 Pinia Store
- 避免 `$parent` / `$refs` 直接操作

---

## 三、版本控制流程

### 3.1 分支策略

```
main            # 生产就绪代码
  └── develop   # 开发主分支
       ├── feature/xxx       # 功能开发分支
       ├── bugfix/xxx        # Bug 修复分支
       └── hotfix/xxx        # 紧急修复分支（从 main 创建）
```

### 3.2 Commit 规范

使用 Conventional Commits 格式：

```
<type>(<scope>): <description>

type:
  feat     - 新功能
  fix      - Bug 修复
  docs     - 文档更新
  style    - 代码格式（不影响功能）
  refactor - 重构
  perf     - 性能优化
  test     - 测试
  chore    - 构建/工具变动

示例：
  feat(frontend): 添加音乐播放器组件
  fix(homepage): 修复 IntersectionObserver 未触发导致的模块不可见
  docs: 更新 API 接口规范文档
```

### 3.3 Code Review 检查清单

- [ ] TypeScript 类型正确，无 `any` 滥用
- [ ] 组件覆盖了加载/错误/空数据/正常四种状态
- [ ] 所有颜色有 `dark:` 暗色模式变体
- [ ] API 调用有 `try/catch` 错误处理
- [ ] 无 `console.log` 遗留（使用 `console.warn` / `console.error`）
- [ ] 无硬编码的字符串/数字（提取为常量或配置）
- [ ] extraConfig 使用了 `parseExtraConfig()` 解析

---

## 四、测试规范

### 4.1 测试策略

| 层级 | 工具 | 覆盖目标 |
|------|------|----------|
| 单元测试 | Vitest + Vue Test Utils | 工具函数、composable、Store |
| 组件测试 | Vitest + Vue Test Utils | 组件渲染、事件、状态覆盖 |
| E2E 测试 | Playwright / Cypress | 关键用户流程 |

### 4.2 测试文件命名

```
src/
├── utils/
│   ├── moduleConfig.ts
│   └── __tests__/
│       └── moduleConfig.spec.ts
├── composables/
│   ├── useDarkMode.ts
│   └── __tests__/
│       └── useDarkMode.spec.ts
└── components/
    └── front/
        ├── HeroBanner.vue
        └── __tests__/
            └── HeroBanner.spec.ts
```

### 4.3 推荐测试用例

**工具函数测试**：
```ts
// utils/__tests__/moduleConfig.spec.ts
import { describe, it, expect } from 'vitest'
import { parseExtraConfig } from '../moduleConfig'

describe('parseExtraConfig', () => {
  it('解析 JSON 字符串', () => {
    expect(parseExtraConfig('{"max_items":6}'))
      .toEqual({ max_items: 6 })
  })

  it('处理 null 返回 null', () => {
    expect(parseExtraConfig(null)).toBeNull()
  })

  it('处理对象直接返回', () => {
    const obj = { max_items: 6 }
    expect(parseExtraConfig(obj)).toBe(obj)
  })

  it('处理非法 JSON 返回 null', () => {
    expect(parseExtraConfig('{invalid}')).toBeNull()
  })
})
```

**Composable 测试**：
```ts
// composables/__tests__/useDarkMode.spec.ts
import { describe, it, expect } from 'vitest'
import { useDarkMode } from '../useDarkMode'

describe('useDarkMode', () => {
  it('默认跟随系统偏好', () => {
    const { isDark } = useDarkMode()
    expect(typeof isDark.value).toBe('boolean')
  })
})
```

**组件测试**：
```ts
// components/common/__tests__/LoadingSpinner.spec.ts
import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import LoadingSpinner from '../LoadingSpinner.vue'

describe('LoadingSpinner', () => {
  it('渲染默认文本', () => {
    const wrapper = mount(LoadingSpinner)
    expect(wrapper.text()).toContain('加载中')
  })

  it('渲染自定义文本', () => {
    const wrapper = mount(LoadingSpinner, {
      props: { text: '请稍候...' }
    })
    expect(wrapper.text()).toContain('请稍候...')
  })
})
```

---

## 五、发布规范

### 5.1 版本号规则（SemVer）

```
v<MAJOR>.<MINOR>.<PATCH>

MAJOR - 不兼容的 API 修改
MINOR - 向下兼容的功能新增
PATCH - 向下兼容的 Bug 修复

示例：
  v1.0.0  初始版本
  v1.1.0  新增音乐播放器
  v1.1.1  修复 IntersectionObserver Bug
  v2.0.0  架构重构，不兼容旧版
```

### 5.2 发布前检查清单

- [ ] `npm run build` 前端构建成功
- [ ] `mvn compile` 后端编译成功
- [ ] `npx vue-tsc --noEmit` 类型检查通过
- [ ] 所有新增功能在三态（加载/错误/空数据）下正常显示
- [ ] 暗色模式切换正常
- [ ] 无控制台错误（Console Error）
- [ ] API 错误有友好提示
- [ ] 新功能文档已更新

### 5.3 构建命令

```bash
# 前端
cd frontend
npm run build          # 输出到 dist/

# 后端
cd backend
mvn clean package      # 输出到 target/personal-web-1.0.0.jar
```

### 5.4 部署流程

1. 前端 `dist/` 复制到后端 `src/main/resources/static/`（或由 WebMvcConfig 指向上层目录）
2. 后端打包为 JAR：`mvn clean package -DskipTests`
3. 上传 JAR 到服务器
4. 启动：`java -jar personal-web-1.0.0.jar --spring.profiles.active=prod`
5. 健康检查：`curl http://localhost:8080/api/front/site-config`

---

## 六、项目结构约定

### 6.1 新增 API 模块

```ts
// api/newFeature.ts
import request from './request'
import type { ApiResponse, NewFeatureType } from '@/types'

export function getNewFeature(id: number) {
  return request.get<ApiResponse<NewFeatureType>>(`/api/front/new-feature/${id}`)
}
```

### 6.2 新增 Store 模块

```ts
// stores/modules/newFeature.ts
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useNewFeatureStore = defineStore('newFeature', () => {
  const data = ref<ItemType[]>([])

  async function fetchData() { /* ... */ }

  return { data, fetchData }
})
```

### 6.3 新增工具函数

- 放置在 `utils/` 目录
- 导出纯函数，不依赖 Vue 响应式
- 添加单元测试 `utils/__tests__/`

### 6.4 目录禁止事项

- ❌ 不在 `components/` 中放置页面级组件（放入 `views/`）
- ❌ 不在 `utils/` 中放置依赖 Vue 响应式的逻辑（放入 `composables/`）
- ❌ 不在组件中直接操作 `localStorage`（使用 `utils/storage.ts`）
- ❌ 不在前台组件中 import 管理后台专用库