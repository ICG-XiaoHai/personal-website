/**
 * localStorage 封装工具
 */

const TOKEN_KEY = 'token'
const USERNAME_KEY = 'username'

/** 获取 Token */
export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

/** 设置 Token */
export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

/** 移除 Token */
export function removeToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

/** 获取用户名 */
export function getUsername(): string | null {
  return localStorage.getItem(USERNAME_KEY)
}

/** 设置用户名 */
export function setUsername(username: string): void {
  localStorage.setItem(USERNAME_KEY, username)
}

/** 清除所有认证信息 */
export function clearAuth(): void {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USERNAME_KEY)
}

/** 是否已登录 */
export function isLoggedIn(): boolean {
  return !!getToken()
}
