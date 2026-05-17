/**
 * LRC 歌词解析工具
 * 将 LRC 格式文本解析为 [{time, text}] 数组
 */

export interface LrcLine {
  /** 时间点（秒） */
  time: number
  /** 歌词文本 */
  text: string
}

/**
 * 解析 LRC 歌词文本
 * @param lrcText LRC 格式文本
 * @returns 按时间排序的歌词行数组
 */
export function parseLrc(lrcText: string): LrcLine[] {
  const lines: LrcLine[] = []
  const timeTagRegex = /\[(\d{2}):(\d{2})(?:[.:](\d{2,3}))?\]/g

  const rawLines = lrcText.split('\n')

  for (const rawLine of rawLines) {
    const trimmed = rawLine.trim()
    if (!trimmed) continue

    // 提取所有时间标签
    const timeTags: { minutes: number; seconds: number; milliseconds: number }[] = []
    let match: RegExpExecArray | null

    // 重置 regex lastIndex
    timeTagRegex.lastIndex = 0

    while ((match = timeTagRegex.exec(trimmed)) !== null) {
      const minutes = parseInt(match[1], 10)
      const seconds = parseInt(match[2], 10)
      let milliseconds = 0
      if (match[3]) {
        // 如果是 2 位数（百分之一秒），乘以 10 转为毫秒；3 位数则直接使用
        milliseconds = match[3].length === 2 ? parseInt(match[3], 10) * 10 : parseInt(match[3], 10)
      }
      timeTags.push({ minutes, seconds, milliseconds })
    }

    // 提取文本（去除所有时间标签后的内容）
    const text = trimmed.replace(timeTagRegex, '').trim()
    if (!text) continue

    // 每个时间标签对应一行
    for (const tag of timeTags) {
      const totalSeconds = tag.minutes * 60 + tag.seconds + tag.milliseconds / 1000
      lines.push({ time: totalSeconds, text })
    }
  }

  // 按时间排序
  lines.sort((a, b) => a.time - b.time)

  return lines
}

/**
 * 根据当前时间（秒）找到对应的歌词行索引
 * @param lines 歌词行数组
 * @param currentTime 当前播放时间（秒）
 * @returns 当前歌词行索引，未找到返回 -1
 */
export function findCurrentLrcIndex(lines: LrcLine[], currentTime: number): number {
  let index = -1
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].time <= currentTime) {
      index = i
    } else {
      break
    }
  }
  return index
}
