import { defineStore } from 'pinia';
import { agentApi, metricsApi, planApi, reportApi } from '@/services/api';
import type {
  AgentAction,
  AgentContext,
  AgentInsight,
  AgentReview,
  DailyTask,
  MetricPoint,
  WeeklyReport
} from '@/types/domain';

export const useFitMindStore = defineStore('fitmind', {
  state: () => ({
    loading: false,
    error: '',
    user: {
      name: 'Java Developer',
      heightCm: 174,
      weightKg: 135,
      goal: '减脂与运动习惯养成',
      streakDays: 4
    },
    tasks: [] as DailyTask[],
    weightTrend: [] as MetricPoint[],
    calorieTrend: [] as MetricPoint[],
    completionRate: 0,
    insights: [] as AgentInsight[],
    aiReview: null as AgentReview | null,
    weeklyReport: null as WeeklyReport | null,
    agentContext: null as AgentContext | null
  }),
  getters: {
    bmi: (state) => Number((state.user.weightKg / Math.pow(state.user.heightCm / 100, 2)).toFixed(1)),
    completedTasks: (state) => state.tasks.filter((task) => task.status === 'done').length
  },
  actions: {
    async init() {
      this.loading = true;
      this.error = '';
      try {
        await Promise.all([
          this.loadMetrics(),
          this.loadTasks(),
          this.loadReport(),
          this.loadAgentContext()
        ]);
      } catch (e) {
        this.error = e instanceof Error ? e.message : String(e);
      } finally {
        this.loading = false;
      }
    },
    async loadMetrics() {
      const s = await metricsApi.getSummary();
      this.user.heightCm = s.heightCm;
      this.user.weightKg = Number(s.weightKg);
      this.completionRate = s.completionRate;
      this.weightTrend = s.weightTrend.map((p) => ({ date: p.date, value: Number(p.value) }));
      this.calorieTrend = s.calorieTrend.map((p) => ({ date: p.date, value: Number(p.value) }));
    },
    async loadTasks() {
      const plan = await planApi.getTodayPlan();
      this.tasks = plan.tasks;
    },
    async loadReport() {
      const r = await reportApi.getWeeklyReport();
      this.weeklyReport = r;
      this.insights = buildInsights(r);
    },
    async loadAgentContext() {
      this.agentContext = await agentApi.getContext();
    },
    async loadDailyReview() {
      const review = await agentApi.getDailyReview();
      this.aiReview = review;
    },
    async sendChat(message: string) {
      return agentApi.chat(message);
    },
    async toggleTask(taskId: string) {
      const task = this.tasks.find((item) => item.id === taskId);
      if (!task) return;
      const completed = task.status !== 'done';
      try {
        const updated = await planApi.updateTask(taskId, completed);
        task.status = updated.status;
      } catch (e) {
        this.error = e instanceof Error ? e.message : String(e);
      }
    }
  }
});

function buildInsights(report: WeeklyReport): AgentInsight[] {
  const insights: AgentInsight[] = [
    {
      title: '本周评估',
      body: report.summary.headline + '｜' + report.summary.keyObservation,
      tone: report.evaluation.onTrack ? 'success' : 'warning'
    },
    {
      title: '下周建议',
      body: report.recommendation.focusArea + '：' + report.recommendation.suggestedChange,
      tone: 'calm'
    }
  ];
  if (report.patternFindings.length > 0) {
    const p = report.patternFindings[0];
    insights.push({ title: '行为模式', body: p.description, tone: 'warning' });
  }
  return insights;
}

export type { AgentAction };
