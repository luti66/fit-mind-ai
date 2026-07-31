<template>
  <div v-if="report" class="glass-panel hover-lift rounded-2xl p-5">
    <div class="flex items-start justify-between gap-3">
      <div class="min-w-0">
        <p class="section-title">Weekly Report</p>
        <h3 class="mt-1 truncate text-lg font-semibold">{{ report.summary.headline }}</h3>
        <p class="mt-0.5 text-xs text-slate-500">{{ report.periodLabel }} · 第 {{ report.weekNumber }} 周</p>
      </div>
      <span class="shrink-0 rounded-full px-2.5 py-1 text-xs font-medium" :class="badgeClass">{{ assessmentLabel }}</span>
    </div>

    <div class="mt-4 space-y-2.5">
      <div v-for="m in report.metricAnalyses.slice(0, 3)" :key="m.metricName" class="flex items-center justify-between gap-3 text-sm">
        <span class="text-slate-500">{{ metricLabel(m.metricName) }}</span>
        <span class="flex items-center gap-2">
          <span class="truncate text-slate-600 dark:text-slate-300">{{ m.insight }}</span>
          <span class="shrink-0 rounded-full bg-slate-100 px-2 py-0.5 text-xs text-slate-500 dark:bg-slate-800 dark:text-slate-400">{{ trendLabel(m.trend) }}</span>
        </span>
      </div>
      <div class="flex items-center justify-between text-sm">
        <span class="text-slate-500">一致性</span>
        <span class="font-medium tabular-nums">{{ (report.summary.consistencyScore * 100).toFixed(0) }}%</span>
      </div>
      <div class="h-1.5 w-full overflow-hidden rounded-full bg-slate-100 dark:bg-slate-800">
        <div
          class="h-full rounded-full bg-gradient-to-r from-blue-500 to-emerald-500 transition-all duration-700"
          :style="{ width: Math.min(100, report.summary.consistencyScore * 100) + '%' }"
        ></div>
      </div>
    </div>

    <div class="mt-4 flex items-center justify-between text-xs text-slate-500">
      <span>完成任务 {{ report.summary.totalCompletedTasks }}/{{ report.summary.totalTasks }}</span>
      <RouterLink to="/analytics" class="font-medium text-blue-600 hover:underline dark:text-blue-400">查看完整周报 →</RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { WeeklyReport } from '@/types/domain';

const props = defineProps<{ report: WeeklyReport | null }>();

const assessmentLabel = computed(() => {
  if (!props.report) return '—';
  const a = props.report.evaluation.assessment;
  return a === 'on_track' || a === 'ahead' ? '正常推进' : a === 'needs_attention' ? '需关注' : a;
});

const badgeClass = computed(() => {
  if (!props.report) return '';
  return props.report.evaluation.onTrack
    ? 'bg-green-50 text-green-600 dark:bg-green-950/40 dark:text-green-300'
    : 'bg-amber-50 text-amber-600 dark:bg-amber-950/40 dark:text-amber-300';
});

function metricLabel(name: string): string {
  switch (name) {
    case 'weight': return '体重';
    case 'completion_rate': return '完成率';
    case 'calories': return '热量摄入';
    case 'exercise': return '运动时长';
    default: return name;
  }
}

function trendLabel(trend: string): string {
  switch (trend) {
    case 'improving': return '上升';
    case 'declining': return '下降';
    case 'stable': return '平稳';
    case 'volatile': return '波动';
    default: return '数据不足';
  }
}
</script>
