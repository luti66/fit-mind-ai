import type {
  AgentContext,
  AgentReview,
  ApiResponse,
  ChatResponse,
  DailyPlan,
  DailyTask,
  HealthSummary,
  WeeklyReport
} from '@/types/domain';

/**
 * API client for the FitMind backend.
 *
 * baseURL provides the `/api` prefix (and the backend origin in production).
 * Business paths below must NOT include `/api` again.
 *
 * Resolution order:
 *   1. `VITE_API_BASE_URL` (set in .env.production / Vercel env)
 *        e.g. https://your-backend.onrender.com/api
 *   2. fallback '/api' (Vite dev proxy -> http://localhost:8080/api)
 *
 * Final URL example (dev):  /api  +  /metrics/summary  =  /api/metrics/summary
 * Final URL example (prod): https://host.onrender.com/api + /metrics/summary
 *                             = https://host.onrender.com/api/metrics/summary
 */

const baseURL: string = import.meta.env.VITE_API_BASE_URL || '/api';

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  let response: Response;
  try {
    response = await fetch(`${baseURL}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...init
    });
  } catch {
    throw new Error(`无法连接后端服务（${baseURL}）`);
  }

  let body: ApiResponse<T> | null = null;
  try {
    body = (await response.json()) as ApiResponse<T>;
  } catch {
    body = null;
  }

  if (!response.ok || !body || body.success === false) {
    const message = body?.message || `HTTP ${response.status} ${response.statusText}`;
    throw new Error(message);
  }
  return body.data;
}

export const metricsApi = {
  getSummary: () => request<HealthSummary>('/metrics/summary')
};

export const planApi = {
  getTodayPlan: () => request<DailyPlan>('/plans/today'),
  updateTask: (taskId: string, completed: boolean) =>
    request<DailyTask>('/plans/today/tasks/' + encodeURIComponent(taskId), {
      method: 'PATCH',
      body: JSON.stringify({ completed })
    })
};

export const reportApi = {
  getWeeklyReport: () => request<WeeklyReport>('/reports/weekly/latest')
};

export const agentApi = {
  getContext: () => request<AgentContext>('/agent/context'),
  getDailyReview: () => request<AgentReview>('/agent/daily-review'),
  chat: (message: string) =>
    request<ChatResponse>('/agent/chat', {
      method: 'POST',
      body: JSON.stringify({ message })
    })
};
