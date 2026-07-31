<template>
  <div class="bg-ai-gradient mx-auto min-h-screen max-w-7xl space-y-6 p-5 pb-24">
    <div class="animate-in flex items-center justify-between">
      <div>
        <p class="section-title">Analytics</p>
        <h1 class="mt-1 text-3xl font-semibold">数据统计 · 周报告</h1>
      </div>
      <button
        class="rounded-xl border border-slate-200 px-4 py-2 text-sm transition hover:bg-slate-100 dark:border-slate-800 dark:hover:bg-slate-900"
        :disabled="store.loading"
        @click="store.loadReport()"
      >刷新</button>
    </div>

    <p v-if="store.loading" class="text-sm text-slate-500">加载周报告中...</p>
    <p v-else-if="store.error" class="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/30 dark:text-red-300">
      加载失败：{{ store.error }}
    </p>

    <template v-else-if="report">
      <!-- Hero -->
      <section class="grid animate-in gap-6 lg:grid-cols-[1fr_1fr]">
        <HealthScoreCard :score="consistencyScore" :title="report.summary.headline" :subtitle="scoreSubtitle" accent="#7c3aed" />
        <ReportCard :report="report" />
      </section>

      <!-- Key metrics -->
      <section class="grid animate-in gap-4 sm:grid-cols-2 xl:grid-cols-4" style="animation-delay: 0.08s">
        <MetricCard label="周评估" :value="assessmentLabel" accent="#2563eb" :hint="report.summary.headline" />
        <MetricCard label="一致性" :value="(report.summary.consistencyScore * 100).toFixed(0) + '%'" accent="#7c3aed" hint="1.0 = 完全一致" />
        <MetricCard label="平均完成率" :value="`${report.summary.avgCompletionRate.toFixed(1)}%`" accent="#16a34a" hint="按日完成率均值" />
        <MetricCard label="完成任务" :value="`${report.summary.totalCompletedTasks}/${report.summary.totalTasks}`" accent="#0891b2" :hint="report.summary.keyObservation" />
      </section>

      <!-- Details -->
      <section class="grid animate-in gap-6 xl:grid-cols-2" style="animation-delay: 0.16s">
        <div class="glass-panel hover-lift rounded-2xl p-5">
          <h2 class="text-xl font-semibold">指标分析</h2>
          <div class="mt-4 space-y-4">
            <div
              v-for="m in report.metricAnalyses"
              :key="m.metricName"
              class="flex items-center justify-between gap-3 rounded-xl border border-slate-200 p-4 dark:border-slate-800"
            >
              <div class="min-w-0">
                <p class="font-semibold">{{ metricLabel(m.metricName) }}</p>
                <p class="mt-1 truncate text-sm text-slate-500 dark:text-slate-400">{{ m.insight }}</p>
              </div>
              <span class="shrink-0 rounded-full bg-slate-100 px-2.5 py-1 text-xs text-slate-500 dark:bg-slate-800 dark:text-slate-400">{{ trendLabel(m.trend) }}</span>
            </div>
          </div>
        </div>

        <div class="glass-panel hover-lift rounded-2xl p-5">
          <h2 class="text-xl font-semibold">行为模式与建议</h2>
          <div class="mt-4 space-y-4">
            <div v-if="report.patternFindings.length === 0" class="text-sm text-slate-500">本周未检测到显著行为模式。</div>
            <div
              v-for="(p, i) in report.patternFindings"
              :key="i"
              class="rounded-xl border border-amber-200 bg-amber-50 p-4 text-amber-950 dark:border-amber-900 dark:bg-amber-950/30 dark:text-amber-100"
            >
              <div class="font-semibold">{{ p.description }}</div>
              <p class="mt-1 text-sm">{{ p.suggestedAction }}</p>
            </div>
            <div class="rounded-xl border border-blue-200 bg-blue-50 p-4 text-blue-950 dark:border-blue-900 dark:bg-blue-950/30 dark:text-blue-100">
              <div class="font-semibold">下周建议</div>
              <p class="mt-1 text-sm">关注：{{ report.recommendation.focusArea }}</p>
              <p class="mt-1 text-sm">调整：{{ report.recommendation.suggestedChange }}</p>
              <p class="mt-2 text-sm">{{ report.recommendation.encouragement }}</p>
            </div>
          </div>
        </div>
      </section>

      <!-- Trends -->
      <section class="grid animate-in gap-6 xl:grid-cols-2" style="animation-delay: 0.24s">
        <div class="glass-panel hover-lift rounded-2xl p-5">
          <h2 class="text-xl font-semibold">体重趋势</h2>
          <div class="mt-4"><TrendChart :data="store.weightTrend" name="体重" color="#2563eb" /></div>
        </div>
        <div class="glass-panel hover-lift rounded-2xl p-5">
          <h2 class="text-xl font-semibold">卡路里统计</h2>
          <div class="mt-4"><TrendChart :data="store.calorieTrend" name="卡路里" color="#7c3aed" /></div>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import HealthScoreCard from '@/components/HealthScoreCard.vue';
import MetricCard from '@/components/MetricCard.vue';
import ReportCard from '@/components/ReportCard.vue';
import TrendChart from '@/components/TrendChart.vue';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();
const report = computed(() => store.weeklyReport);

const consistencyScore = computed(() =>
  report.value ? Math.round(report.value.summary.consistencyScore * 100) : 0
);
const scoreSubtitle = computed(() =>
  report.value ? `${report.value.periodLabel} · 评估 ${report.value.evaluation.assessment}` : ''
);
const assessmentLabel = computed(() => {
  if (!report.value) return '—';
  const a = report.value.evaluation.assessment;
  return a === 'on_track' || a === 'ahead' ? '正常推进' : a === 'needs_attention' ? '需关注' : a;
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

onMounted(() => {
  store.loadReport();
});
</script>
