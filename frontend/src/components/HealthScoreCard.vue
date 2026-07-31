<template>
  <div class="glass-panel hover-lift relative overflow-hidden rounded-2xl p-6">
    <div class="absolute -right-10 -top-10 h-44 w-44 rounded-full opacity-60 blur-3xl" :style="{ background: accent + '22' }"></div>
    <div class="flex items-center gap-6">
      <div class="relative h-28 w-28 shrink-0">
        <svg viewBox="0 0 100 100" class="h-full w-full -rotate-90">
          <circle cx="50" cy="50" r="42" fill="none" stroke-width="9" class="stroke-slate-200 dark:stroke-slate-800" />
          <circle
            cx="50" cy="50" r="42" fill="none" stroke-width="9" stroke-linecap="round"
            :stroke="accent" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset"
            class="transition-all duration-700 ease-out"
          />
        </svg>
        <div class="absolute inset-0 flex flex-col items-center justify-center">
          <span class="text-3xl font-bold tabular-nums">{{ score }}</span>
          <span class="text-xs text-slate-500">健康分</span>
        </div>
      </div>
      <div class="min-w-0">
        <p class="section-title">Health Score</p>
        <h2 class="mt-1 text-xl font-semibold">{{ title }}</h2>
        <p class="mt-1 text-sm text-slate-500">{{ subtitle }}</p>
        <div
          v-if="delta != null"
          class="mt-3 inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-medium"
          :class="delta >= 0 ? 'bg-green-50 text-green-600 dark:bg-green-950/40 dark:text-green-300' : 'bg-red-50 text-red-600 dark:bg-red-950/40 dark:text-red-300'"
        >
          <span>{{ delta >= 0 ? '▲' : '▼' }}</span>
          {{ Math.abs(delta) }} 本周
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = withDefaults(
  defineProps<{
    score: number;
    title?: string;
    subtitle?: string;
    delta?: number | null;
    accent?: string;
  }>(),
  { title: '整体健康状态', subtitle: '基于完成率与体重趋势', delta: null, accent: '#2563eb' }
);

const circumference = 2 * Math.PI * 42;
const dashOffset = computed(() =>
  circumference * (1 - Math.min(100, Math.max(0, props.score)) / 100)
);
</script>
