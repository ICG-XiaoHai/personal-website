<template>
  <n-modal
    :show="show"
    :title="title"
    preset="dialog"
    positive-text="确认"
    negative-text="取消"
    :loading="loading"
    :positive-button-props="{ type: 'primary' }"
    @positive-click="$emit('confirm')"
    @negative-click="$emit('cancel')"
    @close="$emit('cancel')"
  >
    <p class="text-slate-600 dark:text-slate-400">{{ content }}</p>
  </n-modal>
</template>

<script setup lang="ts">
import { NModal } from 'naive-ui'

defineProps<{
  show: boolean
  title: string
  content: string
  loading?: boolean
}>()

defineEmits<{
  confirm: []
  cancel: []
}>()
</script>
