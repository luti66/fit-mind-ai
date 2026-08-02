<template>
  <div class="bg-ai-gradient mx-auto min-h-screen max-w-7xl space-y-6 p-5 pb-24 lg:pb-8">
    <p v-if="store.error" class="rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700 dark:border-red-900 dark:bg-red-950/30 dark:text-red-300">
      数据加载失败：{{ store.error }}
    </p>

    <!-- Hero: 你的 AI 健身教练 -->
    <section class="animate-in relative overflow-hidden rounded-3xl p-6 text-white shadow-xl shadow-blue-500/10"
             style="background: linear-gradient(120deg, #2563eb 0%, #7c3aed 55%, #0d9488 100%);">
      <div class="absolute -right-16 -top-16 h-56 w-56 rounded-full bg-white/10 blur-2xl"></div>
      <div class="absolute -bottom-16 left-1/3 h-40 w-40 rounded-full bg-white/5 blur-2xl"></div>

      <div class="relative flex flex-col gap-6 lg:flex-row lg:items-center lg:justify-between">
        <div class="min-w-0">
          <p class="text-xs font-semibold uppercase tracking-[0.14em] text-white/70">Your AI Fitness Coach</p>
          <h1 class="mt-2 text-2xl font-bold leading-tight sm:text-3xl">{{ greeting }}，我是你的 AI 健身教练</h1>
          <p class="mt-2 max-w-xl text-sm leading-6 text-white/85">
            {{ store.user.goal }}。今天的目标不是完美，是恢复节奏。
          </p>

          <!-- Animated stat chips -->
          <div class="mt-5 flex flex-wrap gap-3">
            <div class="rounded-2xl bg-white/15 px-4 py-3 backdrop-blur">
              <p class="text-[11px] text-white/70">当前体重</p>
              <CountUp :value="store.user.weightKg" :decimals="1" suffix=" kg" class="text-lg font-semibold" />
            </div>
            <div class="rounded-2xl bg-white/15 px-4 py-3 backdrop-blur">
              <p class="text-[11px] text-white/70">BMI</p>
              <CountUp :value="store.bmi" :decimals="1" class="text-lg font-semibold" />
            </div>
            <div class="rounded-2xl bg-white/15 px-4 py-3 backdrop-blur">
              <p class="text-[11px] text-white/70">今日完成率</p>
              <CountUp :value="store.completionRate" suffix="%" class="text-lg font-semibold" />
            </div>
            <div class="rounded-2xl bg-white/15 px-4 py-3 backdrop-blur">
              <p class="text-[11px] text-white/70">连续坚持</p>
              <CountUp :value="store.user.streakDays" suffix=" 天" class="text-lg font-semibold" />
            </div>
          </div>
        </div>

        <!-- Health score ring -->
        <div class="shrink-0 rounded-3xl bg-white/10 p-4 backdrop-blur">
          <div class="relative h-36 w-36">
            <svg viewBox="0 0 100 100" class="h-full w-full -rotate-90">
              <circle cx="50" cy="50" r="42" fill="none" stroke-width="9" class="stroke-white/20" />
              <circle
                cx="50" cy="50" r="42" fill="none" stroke-width="9" stroke-linecap="round"
                stroke="#ffffff" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset"
                class="transition-all duration-700 ease-out"
              />
            </svg>
            <div class="absolute inset-0 flex flex-col items-center justify-center">
              <CountUp :value="healthScore" class="text-3xl font-bold" />
              <span class="text-xs text-white/70">今日健康分</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Key metrics -->
    <section class="grid animate-in gap-4 sm:grid-cols-2 xl:grid-cols-4" style="animation-delay: 0.08s">
     <MetricCard
        label="当前体重"
        :value="store.user.weightKg"
        unit="kg"
        accent="#2563eb"
        :icon="Scale"
        :spark="weightSpark"
        :hint="`近7日变化 ${weekDelta} kg`"
        :animate="true"
        :decimals="1"
/>

<MetricCard
  label="BMI"
  :value="store.bmi"
  accent="#7c3aed"
  :icon="Activity"
  :hint="bmiHint"
  :animate="true"
  :decimals="1"
/>

<MetricCard
  label="今日完成率"
  :value="`${store.completionRate}%`"
  accent="#16a34a"
  :icon="Target"
  :hint="`已完成 ${store.completedTasks} 项任务`"
/>

<MetricCard
  label="身高"
  :value="store.user.heightCm"
  unit="cm"
  accent="#0891b2"
  :icon="Ruler"
  hint="来自健康档案"
  :animate="true"
/>
    </section>

    <!-- AI advice + tasks + insights -->
    <section class="grid animate-in gap-6 xl:grid-cols-[1.15fr_0.85fr]" style="animation-delay: 0.16s">
      <div class="space-y-6">
        <div class="glass-panel hover-lift rounded-2xl p-5">
          <div class="mb-4 flex items-center justify-between">
            <h1 class="text-xl font-semibold">今日任务</h1>
            <RouterLink to="/tasks" class="text-sm font-medium text-blue-600 hover:underline dark:text-blue-400">全部 →</RouterLink>
          </div>
          <TaskList />
        </div>
        <div class="grid gap-6 md:grid-cols-2">
          <div class="glass-panel hover-lift rounded-2xl p-5">
            <h2 class="text-xl font-semibold">体重趋势</h2>
            <div class="mt-4"><TrendChart :data="store.weightTrend" name="体重" color="#2563eb" /></div>
          </div>
          <div class="glass-panel hover-lift rounded-2xl p-5">
            <h2 class="text-xl font-semibold">卡路里趋势</h2>
            <div class="mt-4"><TrendChart :data="store.calorieTrend" name="摄入" color="#16a34a" /></div>
          </div>
        </div>
      </div>

      <div class="space-y-6">
        <AiCoachCard
          :title="'AI 建议'"
          :subtitle="aiAdvice"
          :actions="coachActions"
          from="#2563eb"
          via="#7c3aed"
          to="#0d9488"
        />
        <div class="glass-panel hover-lift rounded-2xl p-5">
          <h2 class="text-xl font-semibold">AI 本周判断</h2>
          <div class="mt-4"><AgentInsightPanel /></div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { Activity, Ruler, Scale, Target } from 'lucide-vue-next';
import AgentInsightPanel from '@/components/AgentInsightPanel.vue';
import AiCoachCard from '@/components/AiCoachCard.vue';
import CountUp from '@/components/CountUp.vue';
import MetricCard from '@/components/MetricCard.vue';
import TaskList from '@/components/TaskList.vue';
import TrendChart from '@/components/TrendChart.vue';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();

const healthScore = computed(() => {
  const c = store.completionRate;
  const b = store.bmi;
  let score = 45 + Math.min(40, c * 0.4);
  if (b > 0 && b < 30) score += 10;
  else if (b >= 35) score -= 5;
  return Math.round(Math.min(100, Math.max(0, score)));
});

const circumference = 2 * Math.PI * 42;
const dashOffset = computed(() =>
  circumference * (1 - Math.min(100, Math.max(0, healthScore.value)) / 100)
);

const weekDelta = computed(() => {
  const t = store.weightTrend;
  if (t.length < 2) return 0;
  return Math.round((t[t.length - 1].value - t[0].value) * 10) / 10;
});

const bmiHint = computed(() =>
  store.bmi >= 35 ? '大体重阶段 · 低冲击优先' : store.bmi >= 24 ? '超重区间 · 温和推进' : '正常范围'
);

const weightSpark = computed(() => store.weightTrend.map((p) => p.value));

const aiAdvice = computed(() => {
  const b = store.bmi;
  if (b >= 35) return '当前处于大体重阶段，优先低冲击运动与稳定热量缺口。完成 8 分钟慢走即达标。';
  return '根据你的数据，保持当前节奏，先完成最小行动，再逐步提升强度。';
});

const hour = new Date().getHours();
const greeting = hour < 12 ? '早上好' : hour < 18 ? '下午好' : '晚上好';

const coachActions = [
  { label: '问 AI', to: '/ai' },
  { label: '今日任务', to: '/tasks' },
  { label: '查看周报', to: '/analytics' }
];

onMounted(() => {
  store.init();
});
</script>
