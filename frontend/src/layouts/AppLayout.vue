<template>
  <div :class="{ dark: isDark }" class="min-h-screen bg-[#f6f7fb] text-slate-900 dark:bg-[#0b0d12] dark:text-slate-50">
    <!-- Desktop sidebar -->
    <aside class="fixed inset-y-0 left-0 z-40 hidden w-64 flex-col border-r border-white/60 bg-white/70 p-5 backdrop-blur-2xl lg:flex dark:border-slate-800/70 dark:bg-slate-950/60">
      <!-- Logo -->
      <div class="flex items-center gap-2.5 px-1 pb-6">
        <div class="ai-glow flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-500 via-violet-500 to-emerald-400 shadow-lg shadow-violet-500/20">
          <Sparkles class="h-5 w-5 text-white" />
        </div>
        <div>
          <div class="text-sm font-bold tracking-tight">FitMind AI</div>
          <div class="text-[11px] text-slate-500 dark:text-slate-400">AI Fitness Coach</div>
        </div>
      </div>

      <!-- Nav -->
      <nav class="flex-1 space-y-1">
        <RouterLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
        >
          <component :is="item.icon" class="h-[18px] w-[18px]" />
          {{ item.label }}
        </RouterLink>
      </nav>

      <!-- AI status -->
      <div class="rounded-2xl border border-white/60 bg-white/60 p-3 backdrop-blur dark:border-slate-800 dark:bg-slate-900/50">
        <div class="flex items-center gap-2 text-xs font-medium">
          <span class="relative flex h-2 w-2">
            <span class="absolute inline-flex h-full w-full animate-ping rounded-full bg-emerald-400 opacity-75"></span>
            <span class="relative inline-flex h-2 w-2 rounded-full bg-emerald-500"></span>
          </span>
          AI 在线 · 上下文已同步
        </div>
      </div>
    </aside>

    <!-- Main -->
    <div class="lg:pl-64">
      <!-- Header -->
      <header class="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-white/60 bg-white/60 px-5 backdrop-blur-xl dark:border-slate-800/70 dark:bg-slate-950/50">
        <div class="flex items-center gap-3">
          <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-500 via-violet-500 to-emerald-400 lg:hidden">
            <Sparkles class="h-5 w-5 text-white" />
          </div>
          <div>
            <p class="text-sm font-semibold">{{ pageTitle }}</p>
            <p class="hidden text-xs text-slate-500 sm:block">{{ todayLabel }}</p>
          </div>
        </div>

        <div class="flex items-center gap-3">
          <span class="hidden items-center gap-1.5 rounded-full bg-emerald-50 px-3 py-1 text-xs font-medium text-emerald-600 md:inline-flex dark:bg-emerald-950/40 dark:text-emerald-300">
            <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> AI 在线
          </span>
          <span class="hidden rounded-full bg-violet-50 px-3 py-1 text-xs font-medium text-violet-600 sm:inline-flex dark:bg-violet-950/40 dark:text-violet-300">
            {{ healthLevel }}
          </span>
          <button
            class="flex h-9 w-9 items-center justify-center rounded-xl border border-slate-200/70 bg-white/70 text-slate-600 transition hover:bg-slate-100 dark:border-slate-800 dark:bg-slate-900/70 dark:text-slate-300 dark:hover:bg-slate-800"
            type="button"
            aria-label="切换主题"
            @click="isDark = !isDark"
          >
            <Sun v-if="isDark" class="h-4 w-4" />
            <Moon v-else class="h-4 w-4" />
          </button>
          <div class="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-500 via-violet-500 to-emerald-400 text-sm font-bold text-white shadow-lg shadow-violet-500/20">
            F
          </div>
        </div>
      </header>

      <main class="min-h-[calc(100vh-4rem)]">
        <RouterView v-slot="{ Component }">
          <Transition name="page" mode="out-in">
            <component :is="Component" :key="$route.path" />
          </Transition>
        </RouterView>
      </main>

      <!-- Mobile bottom nav -->
      <nav class="fixed inset-x-0 bottom-0 z-30 grid grid-cols-4 border-t border-white/60 bg-white/90 pb-[env(safe-area-inset-bottom)] backdrop-blur-xl lg:hidden dark:border-slate-800 dark:bg-slate-950/90">
        <RouterLink
          v-for="item in mobileItems"
          :key="item.path"
          :to="item.path"
          class="flex flex-col items-center gap-1 py-2.5 text-xs font-medium text-slate-500"
          active-class="text-blue-600 dark:text-blue-300"
        >
          <component :is="item.icon" class="h-5 w-5" />
          {{ item.short }}
        </RouterLink>
      </nav>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { RouterLink, RouterView, useRoute } from 'vue-router';
import {
  Brain,
  CheckCircle,
  LayoutDashboard,
  LineChart,
  Moon,
  Settings,
  Sparkles,
  Sun,
  User
} from 'lucide-vue-next';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();
const route = useRoute();
const isDark = ref(false);

const navItems = [
  { path: '/', label: 'Dashboard', short: '首页', icon: LayoutDashboard },
  { path: '/ai', label: 'AI Coach', short: 'AI', icon: Brain },
  { path: '/analytics', label: 'Analytics', short: '数据', icon: LineChart },
  { path: '/tasks', label: 'Tasks', short: '任务', icon: CheckCircle },
  { path: '/growth', label: 'Profile', short: '档案', icon: User },
  { path: '/settings', label: 'Settings', short: '设置', icon: Settings }
];

const mobileItems = computed(() => navItems.slice(0, 4));

function isActive(path: string): boolean {
  return path === '/' ? route.path === '/' : route.path.startsWith(path);
}

const pageTitles: Record<string, string> = {
  '/': 'Dashboard',
  '/ai': 'AI Coach',
  '/analytics': 'Analytics',
  '/tasks': 'Tasks',
  '/growth': 'Profile',
  '/settings': 'Settings'
};
const pageTitle = computed(() => pageTitles[route.path] || 'FitMind');

const todayLabel = computed(() =>
  new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
);

const healthLevel = computed(() => {
  const b = store.bmi;
  if (!b || b <= 0) return '健康评估中';
  if (b < 24) return '健康状态 · 正常';
  if (b < 30) return '健康状态 · 需关注';
  return '健康状态 · 恢复期';
});
</script>
