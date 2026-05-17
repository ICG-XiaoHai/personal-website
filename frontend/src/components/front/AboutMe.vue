<template>
  <section class="max-w-4xl mx-auto">
    <div class="bg-white dark:bg-slate-800 rounded-card shadow-card p-8">
      <h2 class="relative mb-8 text-2xl font-bold text-slate-900 dark:text-slate-100">
        关于我
        <span class="absolute -bottom-1 left-0 w-12 h-1 bg-primary rounded-full"></span>
      </h2>

      <div
        class="prose prose-slate dark:prose-invert max-w-none mb-8"
        v-html="html"
      ></div>

      <div v-if="extraConfig?.show_skills && skillTags.length" class="mb-6">
        <h3 class="text-sm font-semibold text-slate-500 dark:text-slate-400 uppercase tracking-wider mb-3">
          技能
        </h3>
        <div class="flex flex-wrap gap-2">
          <span
            v-for="skill in skillTags"
            :key="skill"
            class="px-3 py-1 bg-primary/10 text-primary dark:bg-primary/20 dark:text-sky-300 rounded-full text-sm font-medium"
          >
            {{ skill }}
          </span>
        </div>
      </div>

      <div v-if="extraConfig?.show_resume_download">
        <a
          href="/uploads/resume.pdf"
          download
          class="inline-flex items-center gap-2 px-5 py-2.5 bg-primary text-white rounded-btn font-medium text-sm hover:bg-sky-500 dark:hover:bg-sky-400 transition-colors duration-150"
        >
          <svg xmlns="http://www.w3.org/2000/svg" class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          下载简历
        </a>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, toRef } from 'vue'
import { useMarkdown } from '@/composables/useMarkdown'

interface ExtraConfig {
  show_skills?: boolean
  show_resume_download?: boolean
}

interface Props {
  aboutContent?: string
  extraConfig?: ExtraConfig
}

const props = withDefaults(defineProps<Props>(), {
  aboutContent: '',
  extraConfig: () => ({}),
})

const contentRef = toRef(props, 'aboutContent')
const { html } = useMarkdown(contentRef)

const defaultSkills = [
  'Vue 3', 'TypeScript', 'Vite',
  'Java', 'Spring Boot', 'MyBatis-Plus',
  'MySQL', 'Docker', 'Nginx',
  'Git', 'Linux',
]

function parseSkillsFromContent(content: string): string[] {
  if (!content) return []
  const skills: string[] = []
  const lines = content.split('\n')
  for (const line of lines) {
    const match = line.match(/^\*\*(.+?)\*\*[：:]\s*(.+)/)
    if (match) {
      const skillList = match[2]
        .split(/[,，、]/)
        .map((s) => s.trim())
        .filter(Boolean)
      skills.push(...skillList)
    }
  }
  return [...new Set(skills)]
}

const skillTags = computed(() => {
  const parsed = parseSkillsFromContent(props.aboutContent || '')
  return parsed.length > 0 ? parsed : defaultSkills
})
</script>