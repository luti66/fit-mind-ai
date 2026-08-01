<template>
  <div class="bg-ai-gradient mx-auto min-h-screen max-w-7xl space-y-6 p-5 pb-24 lg:pb-8">
    <!-- AI hero -->
    <section class="animate-in">
      <AiCoachCard
        :title="greeting"
        :subtitle="coachSubtitle"
        :actions="coachActions"
        from="#2563eb"
        via="#7c3aed"
        to="#0d9488"
      />
    </section>

    <div class="grid gap-6 xl:grid-cols-[0.92fr_1.08fr]">
      <!-- Left: AI profile + insights -->
      <div class="space-y-6">
        <div class="glass-panel animate-in rounded-2xl p-5" style="animation-delay: 0.08s">
          <p class="section-title">Agent Profile</p>
          <h1 class="mt-1 text-2xl font-semibold">我的 AI 档案</h1>

          <template v-if="ctx">
            <div class="mt-4 grid grid-cols-2 gap-3">
              <MetricCard label="当前体重" :value="ctx.weight != null ? ctx.weight : '—'" unit="kg" accent="#2563eb" :hint="`BMI ${ctx.bmi ?? '—'}`" />
              <MetricCard label="身高" :value="ctx.height > 0 ? ctx.height : '—'" unit="cm" accent="#0891b2" hint="来自 user_profiles" />
              <MetricCard label="今日完成率" :value="`${ctx.completionRate}%`" accent="#16a34a" hint="来自 daily_tasks" />
              <MetricCard label="任务进度" :value="`${ctx.completedTasks}/${ctx.totalTasks}`" accent="#7c3aed" hint="已完成/总数" />
            </div>

            <div class="mt-4 rounded-2xl border border-slate-200 p-4 dark:border-slate-800">
              <h3 class="text-sm font-semibold">最近记忆</h3>
              <div v-if="ctx.memories.length === 0" class="mt-1 text-sm text-slate-500">暂无记忆</div>
              <div v-for="(m, i) in ctx.memories" :key="i" class="mt-1.5 flex items-start gap-2 text-sm text-slate-600 dark:text-slate-300">
                <span class="mt-0.5 shrink-0 rounded bg-slate-100 px-1.5 py-0.5 text-xs text-slate-500 dark:bg-slate-800 dark:text-slate-400">{{ m.type }}</span>
                <span class="min-w-0">{{ m.content }}</span>
              </div>
            </div>

            <div v-if="ctx.weeklyReports.length" class="mt-4 rounded-2xl border border-violet-200 bg-violet-50 p-4 text-violet-950 dark:border-violet-900 dark:bg-violet-950/30 dark:text-violet-100">
              <h3 class="text-sm font-semibold">最近周报</h3>
              <div v-for="(w, i) in ctx.weeklyReports" :key="i" class="mt-1 text-sm">
                <span class="mr-1 rounded bg-white/70 px-1.5 py-0.5 text-xs dark:bg-slate-900/40">{{ w.assessment }}</span>
                {{ w.headline }}
              </div>
            </div>
          </template>
          <p v-else-if="error" class="mt-2 text-sm text-red-500">{{ error }}</p>
          <p v-else class="mt-2 text-sm text-slate-500">加载中...</p>
        </div>

        <div class="glass-panel animate-in rounded-2xl p-5" style="animation-delay: 0.16s">
          <h2 class="text-xl font-semibold">AI 洞察</h2>
          <div class="mt-4"><AgentInsightPanel /></div>
        </div>
      </div>

      <!-- Right: ChatGPT-style chat -->
      <section class="glass-panel animate-in flex min-h-[620px] flex-col rounded-3xl p-5" style="animation-delay: 0.12s">
        <div class="flex items-center gap-3 border-b border-slate-200 pb-4 dark:border-slate-800">
          <div class="ai-glow flex h-10 w-10 items-center justify-center rounded-2xl bg-gradient-to-br from-blue-500 to-violet-500">
            <Sparkles class="h-5 w-5 text-white" />
          </div>
          <div>
            <h2 class="text-lg font-semibold">AI 教练</h2>
            <p class="flex items-center gap-1.5 text-xs text-slate-500">
              <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> 基于你的健康档案实时回答
            </p>
          </div>
        </div>

        <div class="nice-scroll mt-4 flex-1 space-y-5 overflow-y-auto pr-1">
          <div v-for="(msg, i) in messages" :key="i" class="flex items-start gap-3" :class="msg.role === 'user' ? 'flex-row-reverse' : ''">
            <div
              v-if="msg.role === 'ai'"
              class="ai-glow mt-1 flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-500 to-violet-500"
            >
              <Sparkles class="h-4 w-4 text-white" />
            </div>
            <div class="flex max-w-[82%] flex-col" :class="msg.role === 'user' ? 'items-end' : 'items-start'">
              <div
                class="rounded-2xl p-4 text-sm leading-6"
                :class="msg.role === 'user'
                  ? 'rounded-tr-sm bg-gradient-to-br from-blue-600 to-violet-600 text-white'
                  : 'rounded-tl-sm bg-slate-100 text-slate-800 dark:bg-slate-800 dark:text-slate-100'"
              >
                <span v-if="msg.role === 'ai'" class="mb-1 block text-xs font-medium text-blue-600 dark:text-blue-300">基于你的健康档案</span>
                {{ msg.content }}
              </div>
              <span class="mt-1 px-1 text-[11px] text-slate-400">{{ msg.time }}</span>
            </div>
          </div>

          <div v-if="loading" class="flex items-center gap-3">
            <div class="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-500 to-violet-500">
              <Sparkles class="h-4 w-4 text-white" />
            </div>
            <div class="flex items-center gap-1 rounded-2xl bg-slate-100 p-4 dark:bg-slate-800">
              <span class="typing-dot h-1.5 w-1.5 rounded-full bg-slate-400"></span>
              <span class="typing-dot h-1.5 w-1.5 rounded-full bg-slate-400"></span>
              <span class="typing-dot h-1.5 w-1.5 rounded-full bg-slate-400"></span>
            </div>
          </div>
        </div>

        <!-- Quick questions -->
        <div class="mt-3 flex flex-wrap gap-2">
          <button
            v-for="q in quickQuestions"
            :key="q"
            class="rounded-full border border-slate-200 bg-white/70 px-3 py-1.5 text-xs text-slate-600 transition hover:border-blue-400 hover:text-blue-600 dark:border-slate-800 dark:bg-slate-900/70 dark:text-slate-300 dark:hover:border-blue-500 dark:hover:text-blue-300"
            :disabled="loading"
            @click="send(q)"
          >{{ q }}</button>
        </div>

        <!-- Input -->
        <div class="mt-3 flex items-center gap-2 rounded-full border border-slate-200 bg-white p-1.5 pl-4 shadow-sm dark:border-slate-800 dark:bg-slate-950">
          <input
            v-model="input"
            class="min-w-0 flex-1 bg-transparent text-sm outline-none placeholder:text-slate-400"
            placeholder="向 FitMind AI 教练提问..."
            :disabled="loading"
            @keyup.enter="send(input)"
          />
          <button
            class="flex h-9 items-center gap-1.5 rounded-full bg-gradient-to-r from-blue-600 to-violet-600 px-5 text-sm font-semibold text-white transition hover:opacity-90 disabled:opacity-50"
            :disabled="loading || !input.trim()"
            @click="send(input)"
          >
            <Send class="h-4 w-4" /> 发送
          </button>
        </div>
        <p v-if="error" class="mt-2 text-sm text-red-500">{{ error }}</p>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { Send, Sparkles } from 'lucide-vue-next';
import AgentInsightPanel from '@/components/AgentInsightPanel.vue';
import AiCoachCard from '@/components/AiCoachCard.vue';
import MetricCard from '@/components/MetricCard.vue';
import { agentApi } from '@/services/api';
import { useFitMindStore } from '@/stores/useFitMindStore';

interface ChatMessage {
  role: 'user' | 'ai';
  content: string;
  time: string;
}

const store = useFitMindStore();
const ctx = computed(() => store.agentContext);

const now = () => new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });

const messages = ref<ChatMessage[]>([
  { role: 'user', content: '今天不太想运动。', time: now() },
  {
    role: 'ai',
    content: '我们不硬撑。今天把训练改成饭后 8 分钟慢走，完成后就算达标。我会记录这是「压力日低强度替代方案」。',
    time: now()
  }
]);
const input = ref('');
const loading = ref(false);
const error = ref('');

const quickQuestions = ['今天怎么减脂？', '分析我的状态', '制定训练计划'];

const hour = new Date().getHours();
const greeting = hour < 12 ? '早上好，我是你的 AI 教练' : hour < 18 ? '下午好，我是你的 AI 教练' : '晚上好，我是你的 AI 教练';
const coachSubtitle = computed(() =>
  ctx.value
    ? `当前体重 ${ctx.value.weight ?? '—'}kg · BMI ${ctx.value.bmi ?? '—'} · 今日任务 ${ctx.value.completedTasks}/${ctx.value.totalTasks}`
    : '正在读取你的健康档案...'
);
const coachActions = [
  { label: '查看周报', to: '/analytics' },
  { label: '今日任务', to: '/tasks' }
];

onMounted(() => {
  store.loadAgentContext().catch((e: unknown) => {
    error.value = e instanceof Error ? e.message : String(e);
  });
});

async function send(text: string) {
  const value = text.trim();
  if (!value || loading.value) return;
  messages.value.push({ role: 'user', content: value, time: now() });
  input.value = '';
  loading.value = true;
  error.value = '';
  try {
    const res = await agentApi.chat(value);
    messages.value.push({ role: 'ai', content: res.answer, time: now() });
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e);
  } finally {
    loading.value = false;
  }
}
</script>
