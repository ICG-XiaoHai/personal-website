import { ref, watch, type Ref } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

/** 配置 marked */
marked.setOptions({
  breaks: true,
  gfm: true,
})

/**
 * 将 Markdown 转为安全的 HTML
 * @param content Markdown 原始文本
 * @returns 安全清洗后的 HTML 字符串
 */
export function renderMarkdown(content: string): string {
  if (!content) return ''
  const rawHtml = marked.parse(content) as string
  return DOMPurify.sanitize(rawHtml, {
    ALLOWED_TAGS: [
      'h1', 'h2', 'h3', 'h4', 'h5', 'h6',
      'p', 'br', 'hr',
      'ul', 'ol', 'li',
      'strong', 'em', 'del', 'code', 'pre', 'blockquote',
      'a', 'img', 'table', 'thead', 'tbody', 'tr', 'th', 'td',
      'span', 'div',
    ],
    ALLOWED_ATTR: ['href', 'src', 'alt', 'title', 'class', 'id', 'target', 'rel'],
  })
}

/**
 * Markdown 渲染组合式函数
 * @param contentRef Markdown 内容的响应式引用
 * @returns 安全的 HTML 响应式引用
 */
export function useMarkdown(contentRef: Ref<string>) {
  const html = ref('')

  watch(
    contentRef,
    (newContent) => {
      html.value = renderMarkdown(newContent)
    },
    { immediate: true }
  )

  return { html }
}
