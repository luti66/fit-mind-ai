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
              <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> 在线 · 实时回答
            </p>
          </div>
        </div>

        <div ref="messageListRef" class="nice-scroll mt-4 flex-1 space-y-4 overflow-y-auto pr-1">
          <ChatMessage
            v-for="(msg, i) in messages"
            :key="i"
            :role="msg.role"
            :content="msg.content"
            :time="msg.time"
            :typing="msg.streaming && !msg.content"
          />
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
        <div class="mt-3 flex items-end gap-2 rounded-2xl border border-slate-200 bg-white p-2 pl-4 shadow-sm dark:border-slate-800 dark:bg-slate-950">
          <textarea
            ref="inputRef"
            v-model="input"
            rows="1"
            class="max-h-[140px] min-w-0 flex-1 resize-none bg-transparent py-1.5 text-sm leading-6 outline-none placeholder:text-slate-400"
            placeholder="向 FitMind AI 教练提问..."
            :disabled="loading"
            @input="autoResize"
            @keydown="onKeydown"
          ></textarea>
          <button
            class="flex h-9 shrink-0 items-center gap-1.5 rounded-full bg-gradient-to-r from-blue-600 to-violet-600 px-5 text-sm font-semibold text-white transition hover:opacity-90 disabled:opacity-50"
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
import { computed, nextTick, onMounted, ref } from 'vue';
import { Send, Sparkles } from 'lucide-vue-next';
import AgentInsightPanel from '@/components/AgentInsightPanel.vue';
import AiCoachCard from '@/components/AiCoachCard.vue';
import ChatMessage from '@/components/ChatMessage.vue';
import MetricCard from '@/components/MetricCard.vue';
import { agentApi } from '@/services/api';
import { useFitMindStore } from '@/stores/useFitMindStore';

interface ChatMessage {
  role: 'user' | 'assistant';
  content: string;
  time: string;
  streaming?: boolean;
}

const store = useFitMindStore();
const ctx = computed(() => store.agentContext);
const messages = ref<ChatMessage[]>([
  {
    role: 'assistant',
    content: '你好，我是 FitMind AI 教练。想聊训练、饮食、数据，还是今天的状态？',
    time: now()
  }
]);
const input = ref('');
const inputRef = ref<HTMLTextAreaElement | null>(null);
const messageListRef = ref<HTMLElement | null>(null);
const loading = ref(false);
const error = ref('');

const quickQuestions = ['今天怎么减脂？', '分析我的状态', '制定训练计划'];

function now(): string {
  return new Date().toLocaleTimeString('zh-CN', { hour12: false, hour: '2-digit', minute: '2-digit' });
}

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
  scrollToBottom();
});

function scrollToBottom(): void {
  nextTick(() => {
    const el = messageListRef.value;
    if (el) {
      el.scrollTop = el.scrollHeight;
    }
  });
}

function autoResize(e: Event): void {
  const el = e.target as HTMLTextAreaElement;
  el.style.height = 'auto';
  el.style.height = `${Math.min(el.scrollHeight, 140)}px`;
}

function resetInputHeight(): void {
  const el = inputRef.value;
  if (el) {
    el.style.height = 'auto';
  }
}

function onKeydown(e: KeyboardEvent): void {
  if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
    e.preventDefault();
    send(input.value);
  }
}

async function send(text: string): Promise<void> {
  const value = text.trim();
  if (!value || loading.value) return;

  messages.value.push({ role: 'user', content: value, time: now() });
  input.value = '';
  resetInputHeight();
  loading.value = true;
  error.value = '';

  const assistantMessage: ChatMessage = { role: 'assistant', content: '', time: now(), streaming: true };
  messages.value.push(assistantMessage);
  scrollToBottom();

  try {
    await agentApi.chatStream(value, (delta) => {
      assistantMessage.content += delta;
      scrollToBottom();
    });
  } catch (e) {
    error.value = e instanceof Error ? e.message : String(e);
    if (!assistantMessage.content) {
      assistantMessage.content = '抱歉，AI 教练暂时没有回应，请稍后再试。';
    }
  } finally {
    assistantMessage.streaming = false;
    loading.value = false;
    scrollToBottom();
  }
}
</script>
