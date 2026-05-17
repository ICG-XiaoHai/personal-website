// 所有 API 模块统一导出
export { login, getCurrentUser } from './auth'
export {
  getArticles,
  getArticleDetail,
  getAdminArticles,
  getAdminArticleDetail,
  createArticle,
  updateArticle,
  deleteArticle,
} from './article'
export { getCategories, createCategory, updateCategory, deleteCategory } from './category'
export {
  getFrontendModules,
  getAdminModules,
  updateModule,
  updateModuleSort,
} from './module'
export {
  getProjects,
  getAdminProjects,
  getProjectById,
  createProject,
  updateProject,
  deleteProject,
} from './project'
export {
  getPlaylist,
  getAdminSongs,
  getAdminSongDetail,
  createSong,
  updateSong,
  deleteSong,
} from './music'
export {
  submitContact,
  getAdminMessages,
  reviewMessage,
  deleteMessage,
} from './contact'
export { getSiteConfig, getAdminSiteConfig, updateSiteConfig } from './siteConfig'
export { uploadFile } from './upload'
export { getStats } from './dashboard'
export { getLogs } from './log'
export {
  getFriends,
  getAdminFriends,
  getFriendById,
  createFriend,
  updateFriend,
  deleteFriend,
} from './friend'
export { default as request } from './request'
export { getAccountInfo, updateUsername, changePassword } from './account'
