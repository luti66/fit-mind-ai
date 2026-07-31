export type TaskStatus = 'todo' | 'done' | 'adapted';

export interface DailyTask {
  id: string;
  title: string;
  description: string;
  type: 'movement' | 'food' | 'sleep' | 'mood' | 'water';
  difficulty: number;
  minutes?: number;
  status: TaskStatus;
}

export interface MetricPoint {
  date: string;
  value: number;
}

export interface AgentInsight {
  title: string;
  body: string;
  tone: 'calm' | 'success' | 'warning';
}

// ---------- Backend DTOs (match Spring Boot records) ----------

export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message: string;
}

export interface HealthSummary {
  heightCm: number;
  weightKg: number;
  bmi: number;
  completionRate: number;
  weightTrend: MetricPoint[];
  calorieTrend: MetricPoint[];
}

export interface DailyPlan {
  date: string;
  strategy: string;
  tasks: DailyTask[];
}

export interface AgentAction {
  type: string;
  title: string;
  content: string;
  priority: string;
}

export interface AgentReview {
  summary: string;
  reasoning: string;
  reflection: string;
  actions: AgentAction[];
}

export interface ChatResponse {
  answer: string;
  actions: AgentAction[];
}

export interface MemoryBrief {
  type: string;
  content: string;
  importance: number;
  createdAt: string;
}

export interface WeeklyReportSummary {
  period: string;
  assessment: string;
  headline: string;
  avgCompletion: number;
}

export interface AgentContext {
  name: string;
  height: number;
  occupation: string | null;
  primaryGoal: string | null;
  weight: number | null;
  bmi: number | null;
  trend: MetricPoint[];
  todayTasks: DailyTask[];
  completedTasks: number;
  totalTasks: number;
  completionRate: number;
  weeklyReports: WeeklyReportSummary[];
  memories: MemoryBrief[];
}

export interface WeeklyReport {
  periodLabel: string;
  weekNumber: number;
  summary: {
    headline: string;
    overallAssessment: string;
    consistencyScore: number;
    totalCompletedTasks: number;
    totalTasks: number;
    avgCompletionRate: number;
    keyObservation: string;
  };
  metricAnalyses: Array<{
    metricName: string;
    dailyValues: number[];
    mean: number;
    variance: number;
    slope: number | null;
    trend: string;
    bestValue: number | null;
    worstValue: number | null;
    insight: string;
  }>;
  patternFindings: Array<{
    patternType: string;
    description: string;
    confidence: number;
    evidence: string;
    suggestedAction: string;
  }>;
  evaluation: {
    onTrack: boolean;
    assessment: string;
    comparisonToLastWeek: string;
    primaryRisk: string;
    primaryStrength: string;
  };
  recommendation: {
    focusArea: string;
    suggestedChange: string;
    needsPlanAdjustment: boolean;
    riskToMonitor: string;
    encouragement: string;
  };
  rawInsightMarkdown: string;
}
