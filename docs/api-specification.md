# API 接口调用规范

## 1. 统一响应格式

所有后端 API 返回统一格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
```

### 错误码约定

| HTTP Status | code | 含义 | 前端处理 |
|-------------|------|------|----------|
| 200 | 200 | 成功 | 返回 data |
| 200 | 400 | 参数错误 | Promise.reject，业务层处理 |
| 200 | 404 | 资源不存在 | Promise.reject，业务层处理 |
| 401 | - | 未登录/Token 过期 | 清除 token → 跳转登录页 |
| 403 | - | 无权限 | 控制台警告 |
| 500 | - | 服务器错误 | 控制台错误 + ErrorMessage 组件 |

## 2. Axios 实例配置

```ts
// api/request.ts
const request = axios.create({
  baseURL: '/',          // 开发环境通过 Vite 代理转发
  timeout: 15000,        // 15 秒超时
  headers: { 'Content-Type': 'application/json' }
})
```

### 请求拦截器
自动从 `localStorage` 读取 JWT Token 并注入 `Authorization` 头：
```ts
const token = localStorage.getItem('token')
if (token) config.headers.Authorization = `Bearer ${token}`
```

### 响应拦截器
- 业务错误（`code !== 200`）→ `Promise.reject`
- 401 → 清除 Token + 跳转 `/admin/login`
- 500 → 控制台错误

## 3. API 模块列表

### 3.1 认证 API（`api/auth.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `login(data)` | POST | `/api/admin/auth/login` | 管理员登录 |
| `getCurrentUser()` | GET | `/api/admin/auth/current` | 获取当前用户信息 |

**调用示例**：
```ts
import { login } from '@/api/auth'
const res = await login({ username: 'admin', password: '123456' })
const { token, username } = res.data.data
```

### 3.2 前台模块 API（`api/module.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getFrontendModules()` | GET | `/api/front/modules` | 获取启用的前台模块 |
| `getAdminModules()` | GET | `/api/admin/modules` | 获取所有模块（含禁用） |
| `updateModule(key, data)` | PUT | `/api/admin/modules/{key}` | 更新单个模块 |
| `updateModuleSort(data)` | PUT | `/api/admin/modules/sort` | 批量更新排序 |

**extraConfig 处理**：
```ts
// 后端返回的 extraConfig 是 JSON 字符串，前端需要解析
import { parseExtraConfig } from '@/utils/moduleConfig'

modules.value = res.data.data.map(m => ({
  ...m,
  extraConfig: parseExtraConfig(m.extraConfig) || {}
}))
```

### 3.3 站点配置 API（`api/siteConfig.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getSiteConfig()` | GET | `/api/front/site-config` | 前台获取站点配置 |
| `getAdminSiteConfig()` | GET | `/api/admin/site-config` | 后台获取站点配置 |
| `updateSiteConfig(configs)` | PUT | `/api/admin/site-config` | 批量更新配置 |

**configs 格式**：
```ts
{ configs: { 'site_title': '我的网站', 'avatar_url': '...' } }
```

### 3.4 文章 API（`api/article.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getFrontArticles(page, size, categoryId?)` | GET | `/api/front/articles` | 前台文章列表 |
| `getArticleDetail(id)` | GET | `/api/front/articles/{id}` | 文章详情 |
| `getAdminArticles(page, size, status?)` | GET | `/api/admin/articles` | 后台文章管理 |
| `getArticleById(id)` | GET | `/api/admin/articles/{id}` | 后台获取文章 |
| `createArticle(data)` | POST | `/api/admin/articles` | 创建文章 |
| `updateArticle(id, data)` | PUT | `/api/admin/articles/{id}` | 更新文章 |
| `deleteArticle(id)` | DELETE | `/api/admin/articles/{id}` | 删除文章 |

### 3.5 分类 API（`api/category.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getFrontCategories()` | GET | `/api/front/categories` | 前台分类列表 |
| `getAdminCategories()` | GET | `/api/admin/categories` | 后台分类管理 |
| `createCategory(data)` | POST | `/api/admin/categories` | 创建分类 |
| `updateCategory(id, data)` | PUT | `/api/admin/categories/{id}` | 更新分类 |
| `deleteCategory(id)` | DELETE | `/api/admin/categories/{id}` | 删除分类 |

### 3.6 项目 API（`api/project.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getProjects(size)` | GET | `/api/front/projects` | 前台项目列表 |
| `getAdminProjects(page, size)` | GET | `/api/admin/projects` | 后台项目管理 |
| `getProjectById(id)` | GET | `/api/admin/projects/{id}` | 获取单个项目 |
| `createProject(data)` | POST | `/api/admin/projects` | 创建项目 |
| `updateProject(id, data)` | PUT | `/api/admin/projects/{id}` | 更新项目 |
| `deleteProject(id)` | DELETE | `/api/admin/projects/{id}` | 删除项目 |

### 3.7 音乐 API（`api/music.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `getPlaylist()` | GET | `/api/front/music/playlist` | 获取播放列表 |
| `getAdminSongs(page, size)` | GET | `/api/admin/music` | 后台歌曲管理 |
| `getSongById(id)` | GET | `/api/admin/music/{id}` | 获取单个歌曲 |
| `createSong(data)` | POST | `/api/admin/music` | 创建歌曲 |
| `updateSong(id, data)` | PUT | `/api/admin/music/{id}` | 更新歌曲 |
| `deleteSong(id)` | DELETE | `/api/admin/music/{id}` | 删除歌曲 |

### 3.8 留言 API（`api/contact.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `submitContact(data)` | POST | `/api/front/contact` | 提交留言 |
| `getAdminMessages(page, size, status?)` | GET | `/api/admin/contact` | 后台留言管理 |
| `reviewMessage(id, data)` | PUT | `/api/admin/contact/{id}/review` | 审核/回复 |
| `deleteMessage(id)` | DELETE | `/api/admin/contact/{id}` | 删除留言 |

### 3.9 文件上传 API（`api/upload.ts`）

| 函数 | 方法 | 路径 | 说明 |
|------|------|------|------|
| `uploadFile(file, type)` | POST | `/api/admin/upload` | 上传文件 |

**调用示例**：
```ts
import { uploadFile } from '@/api/upload'

async function handleFileChange(event: Event) {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (!file) return
  const res = await uploadFile(file, 'image')
  coverImage.value = res.data.data.url
}
```

## 4. 前端调用规范

### 4.1 标准数据获取模式

```ts
const loading = ref(true)
const error = ref('')
const data = ref<DataType[]>([])

async function fetchData() {
  loading.value = true
  error.value = ''

  try {
    const res = await apiCall()
    data.value = res.data.data ?? []
  } catch (err: unknown) {
    error.value = (err as any)?.response?.data?.message
      || (err as any)?.message
      || '加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(() => { fetchData() })
```

### 4.2 错误处理层级

```
第一层：API 响应拦截器（统一 HTTP 错误处理）
    ↓
第二层：业务层 catch（显示用户友好错误信息）
    ↓
第三层：组件 ErrorMessage（重试按钮）
```

### 4.3 响应数据访问路径

所有 API 返回 `AxiosResponse<ApiResponse<T>>`，数据路径为：
```ts
const res = await someApi()
const actualData: T = res.data.data
```

### 4.4 TypeScript 类型使用

```ts
import type { ArticleSummary, ApiResponse, PageData } from '@/types'

// API 函数声明类型
export function getFrontArticles(page: number, size: number) {
  return request.get<ApiResponse<PageData<ArticleSummary>>>(
    '/api/front/articles', { params: { page, size } }
  )
}

// 调用侧类型推导
const res = await getFrontArticles(1, 10)
const articles: ArticleSummary[] = res.data.data.records
```

## 5. 常见问题

### 5.1 extraConfig JSON 字符串

后端 `extraConfig` 字段在 Java 中是 `String` 类型，存储 JSON 字符串。Jackson 序列化后前端收到的是字符串而非对象。**必须在所有使用处调用 `parseExtraConfig()` 解析**。

### 5.2 分页数据格式

列表接口返回 `PageData<T>` 格式：
```ts
interface PageData<T> {
  records: T[]     // 数据列表
  total: number    // 总条数
  page: number     // 当前页
  size: number     // 每页大小
  pages: number    // 总页数
}
```

### 5.3 文件上传使用 FormData

文件上传使用 `multipart/form-data`，不能设置 `Content-Type: application/json`：
```ts
const formData = new FormData()
formData.append('file', file)
formData.append('type', type)
return request.post('/api/admin/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
})
```