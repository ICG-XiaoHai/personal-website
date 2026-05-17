// ==================== 通用 ====================
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageData<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

// ==================== 前台模块配置 ====================
export interface FrontendModuleConfig {
  id: number
  moduleKey: string
  enabled: boolean
  sortOrder: number
  title: string | null
  extraConfig: Record<string, any>
  updatedAt: string
}

// ==================== 文章 ====================
export interface ArticleSummary {
  id: number
  title: string
  summary: string | null
  coverImage: string | null
  categoryId: number | null
  categoryName: string | null
  tags: string[]
  viewCount: number
  isTop: boolean
  publishedAt: string | null
  createdAt: string
}

export interface ArticleDetail extends ArticleSummary {
  content: string
  updatedAt: string
  prevArticle: { id: number; title: string } | null
  nextArticle: { id: number; title: string } | null
}

export interface ArticleAdminItem extends ArticleSummary {
  status: number
  updatedAt: string
}

export interface ArticleForm {
  title: string
  summary?: string
  content: string
  coverImage?: string
  status?: number
  categoryId?: number | null
  tags?: string
  isTop?: boolean
}

// ==================== 分类 ====================
export interface Category {
  id: number
  name: string
  slug: string
  sortOrder: number
  articleCount?: number
  createdAt?: string
}

export interface CategoryForm {
  name: string
  slug: string
  sortOrder?: number
}

// ==================== 作品 ====================
export interface Project {
  id: number
  name: string
  coverImage: string | null
  description: string | null
  techStack: string[] | null
  projectUrl: string | null
  sourceUrl: string | null
  sortWeight: number
  enabled: boolean
  createdAt: string
  updatedAt: string
}

export interface ProjectForm {
  name: string
  coverImage?: string
  description?: string
  techStack?: string
  projectUrl?: string
  sourceUrl?: string
  sortWeight?: number
  enabled?: boolean
}

// ==================== 音乐 ====================
export interface MusicSong {
  id: number
  title: string
  artist: string | null
  coverUrl: string | null
  audioUrl: string
  lrcContent: string | null
  duration: number | null
  sortOrder: number
  enabled?: boolean
  createdAt?: string
  updatedAt?: string
}

export interface MusicSongForm {
  title: string
  artist?: string
  coverUrl?: string
  audioUrl: string
  lrcContent?: string
  duration?: number
  sortOrder?: number
  enabled?: boolean
}

// ==================== 站点配置 ====================
export interface SiteConfig {
  site_title: string
  site_description: string
  site_keywords: string
  avatar_url: string
  github_url: string
  about_content: string
  footer_copyright: string
  beian_info: string
}

// ==================== 留言 ====================
export interface ContactForm {
  name: string
  email: string
  content: string
}

export interface ContactMessage {
  id: number
  name: string
  email: string
  content: string
  status: number
  replyContent: string | null
  repliedAt: string | null
  createdAt: string
}

export interface MessageReviewForm {
  status: number
  replyContent?: string
}

// ==================== 认证 ====================
export interface LoginForm {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  username: string
  avatar: string | null
  expiresIn: number
}

export interface AdminUser {
  username: string
  avatar: string | null
  lastLoginIp: string | null
  lastLoginTime: string | null
}

// ==================== 账号设置 ====================
export interface AccountInfo {
  id: number
  username: string
  avatar: string | null
  lastLoginIp: string | null
  lastLoginTime: string | null
  createdAt: string | null
}

// ==================== 模块排序 ====================
export interface ModuleSortOrder {
  moduleKey: string
  sortOrder: number
}

export interface ModuleSortForm {
  orders: ModuleSortOrder[]
}

// ==================== 文件上传 ====================
export interface FileUploadResult {
  url: string
  fileName: string
  fileSize: number
  fileType: string
}

// ==================== 仪表盘 (V2.0) ====================
export interface DashboardData {
  articleCount: number
  projectCount: number
  pendingMessageCount: number
  lastLoginTime: string | null
}

// ==================== 操作日志 (V2.0) ====================
export interface OperationLog {
  id: number
  adminUserId: number
  operation: string
  detail: string | null
  ipAddress: string | null
  createdAt: string
}

// ==================== 友链 (V2.0) ====================
export interface Friend {
  id: number
  name: string
  url: string
  avatar: string | null
  description: string | null
  sortOrder: number
  enabled: number
  createdAt: string
  updatedAt: string
}

export interface FriendForm {
  name: string
  url: string
  avatar?: string
  description?: string
  sortOrder?: number
  enabled?: number
}
