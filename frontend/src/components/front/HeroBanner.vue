<template>
  <section class="relative min-h-[60vh] md:min-h-[70vh] flex items-center justify-center overflow-hidden bg-slate-100 dark:bg-slate-950">
    <div
      class="absolute inset-0 aurora-bg"
      aria-hidden="true"
    ></div>

    <div
      class="absolute inset-0 bg-slate-900/30 dark:bg-slate-900/50"
      aria-hidden="true"
    ></div>

    <div class="relative z-10 flex flex-col items-center gap-6 px-4 py-16 text-center">
      <div class="relative">
        <img
          v-if="avatarUrl"
          :src="avatarUrl"
          :alt="siteTitle || '头像'"
          class="w-24 h-24 md:w-28 md:h-28 rounded-full object-cover ring-4 ring-primary/20 shadow-lg"
        />
        <div
          v-else
          class="w-24 h-24 md:w-28 md:h-28 rounded-full bg-slate-200 dark:bg-slate-700 ring-4 ring-primary/20 shadow-lg flex items-center justify-center"
          aria-label="默认头像"
        >
          <svg class="w-12 h-12 md:w-14 md:h-14 text-slate-400 dark:text-slate-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z" />
          </svg>
        </div>
      </div>

      <h1
        v-if="siteTitle"
        class="text-4xl md:text-5xl lg:text-6xl font-bold bg-gradient-to-r from-primary to-sky-300 bg-clip-text text-transparent"
      >
        {{ siteTitle }}
      </h1>

      <p
        v-if="siteDescription"
        class="text-base md:text-lg text-slate-300 dark:text-slate-400 max-w-lg leading-relaxed"
      >
        {{ siteDescription }}
      </p>

      <div
        v-if="showScrollHint"
        class="mt-8 animate-bounce"
      >
        <svg class="w-6 h-6 text-primary/60" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 14l-7 7m0 0l-7-7m7 7V3" />
        </svg>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
interface Props {
  avatarUrl?: string | null
  siteTitle?: string
  siteDescription?: string
}

withDefaults(defineProps<Props>(), {
  avatarUrl: null,
  siteTitle: '个人网站',
  siteDescription: '分享技术与思考',
})

defineEmits<{
  scrollToContent: []
}>()

const showScrollHint = true
</script>

<style scoped>
.aurora-bg {
  background:
    radial-gradient(ellipse 80% 60% at 20% 30%, rgba(56, 189, 248, 0.25) 0%, transparent 50%),
    radial-gradient(ellipse 60% 50% at 70% 20%, rgba(125, 211, 252, 0.2) 0%, transparent 50%),
    radial-gradient(ellipse 50% 60% at 50% 80%, rgba(14, 165, 233, 0.15) 0%, transparent 50%),
    radial-gradient(ellipse 70% 50% at 80% 70%, rgba(56, 189, 248, 0.12) 0%, transparent 50%);
  background-size: 100% 100%, 100% 100%, 100% 100%, 100% 100%;
  animation: auroraShift 20s ease-in-out infinite alternate;
}

:global(.dark) .aurora-bg {
  background:
    radial-gradient(ellipse 80% 60% at 20% 30%, rgba(125, 211, 252, 0.2) 0%, transparent 50%),
    radial-gradient(ellipse 60% 50% at 70% 20%, rgba(56, 189, 248, 0.18) 0%, transparent 50%),
    radial-gradient(ellipse 50% 60% at 50% 80%, rgba(14, 165, 233, 0.12) 0%, transparent 50%),
    radial-gradient(ellipse 70% 50% at 80% 70%, rgba(125, 211, 252, 0.15) 0%, transparent 50%);
  background-size: 100% 100%, 100% 100%, 100% 100%, 100% 100%;
}

@media (prefers-reduced-motion: reduce) {
  .aurora-bg {
    animation: none;
  }
}
</style>