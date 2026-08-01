import { createRouter, createWebHistory } from 'vue-router';
import DashboardView from '@/views/DashboardView.vue';
import TasksView from '@/views/TasksView.vue';
import TrainingView from '@/views/TrainingView.vue';
import FoodView from '@/views/FoodView.vue';
import AnalyticsView from '@/views/AnalyticsView.vue';
import AiView from '@/views/AiView.vue';
import GrowthView from '@/views/GrowthView.vue';
import SettingsView from '@/views/SettingsView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: DashboardView },
    { path: '/tasks', name: 'tasks', component: TasksView },
    { path: '/training', name: 'training', component: TrainingView },
    { path: '/food', name: 'food', component: FoodView },
    { path: '/analytics', name: 'analytics', component: AnalyticsView },
    { path: '/ai', name: 'ai', component: AiView },
    { path: '/growth', name: 'growth', component: GrowthView },
    { path: '/settings', name: 'settings', component: SettingsView }
  ]
});

export default router;
