/**
 * 日期时间工具函数
 */

/**
 * 格式化日期时间
 * @param dateStr 日期字符串或 Date 对象
 * @param format 格式模板（'YYYY-MM-DD HH:mm:ss' 或 'YYYY-MM-DD'）
 */
export function formatDateTime(dateStr: string | Date, format: string = 'YYYY-MM-DD HH:mm:ss'): string {
  const d = typeof dateStr === 'string' ? new Date(dateStr) : dateStr

  if (isNaN(d.getTime())) return ''

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', String(year))
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 获取相对时间描述（如 "3天前"、"刚刚"）
 */
export function getRelativeTime(dateStr: string | Date): string {
  const d = typeof dateStr === 'string' ? new Date(dateStr) : dateStr
  const now = Date.now()
  const diff = now - d.getTime()
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (seconds < 60) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  return formatDateTime(dateStr, 'YYYY-MM-DD')
}
