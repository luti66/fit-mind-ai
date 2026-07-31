<template>
  <div
    class="hover-lift relative overflow-hidden rounded-2xl p-6 text-white"
    :style="{ background: `linear-gradient(135deg, ${from} 0%, ${via} 55%, ${to} 100%)` }"
  >
    <div class="absolute -right-10 -top-10 h-40 w-40 rounded-full bg-white/10 blur-2xl"></div>
    <div class="absolute -bottom-12 -left-8 h-36 w-36 rounded-full bg-white/5 blur-2xl"></div>

    <div class="relative flex items-center gap-4">
      <div class="ai-glow flex h-14 w-14 items-center justify-center rounded-2xl bg-white/15 backdrop-blur">
        <Sparkles class="h-7 w-7 text-white" />
      </div>
      <div class="min-w-0">
        <p class="text-xs font-semibold uppercase tracking-wide text-white/70">AI Coach</p>
        <h2 class="mt-0.5 truncate text-xl font-semibold">{{ title }}</h2>
      </div>
    </div>

    <p class="relative mt-3 text-sm leading-6 text-white/85">{{ subtitle }}</p>

    <div class="relative mt-4 flex flex-wrap gap-2">
      <RouterLink
        v-for="a in actions"
        :key="a.to"
        :to="a.to"
        class="rounded-full bg-white/15 px-3.5 py-1.5 text-xs font-medium text-white backdrop-blur transition hover:bg-white/25"
      >{{ a.label }}</RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { Sparkles } from 'lucide-vue-next';

withDefaults(
  defineProps<{
    title?: string;
    subtitle?: string;
    actions?: Array<{ label: string; to: string }>;
    from?: string;
    via?: string;
    to?: string;
  }>(),
  {
    title: '你好，我是你的 AI 教练',
    subtitle: '今天的目标不是完美，是恢复节奏。完成最小行动就算达标。',
    actions: () => [
      { label: '问 AI', to: '/ai' },
      { label: '今日任务', to: '/tasks' },
      { label: '查看周报', to: '/analytics' }
    ],
    from: '#2563eb',
    via: '#7c3aed',
    to: '#0d9488'
  }
);
</script>
