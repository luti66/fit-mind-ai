<template>
  <div :class="{ dark: isDark }">
    <div class="min-h-screen bg-surface text-ink transition-colors dark:bg-[#0b0d12] dark:text-slate-50">
      <aside class="fixed inset-y-0 left-0 hidden w-72 border-r border-slate-200 bg-white/90 p-5 backdrop-blur dark:border-slate-800 dark:bg-slate-950/80 lg:block">
        <div class="mb-8">
          <div class="text-xl font-bold">FitMind AI</div>
          <div class="text-sm text-slate-500">Your AI Fitness Coach</div>
        </div>

        <nav class="space-y-1">
          <RouterLink v-for="item in navItems" :key="item.path" :to="item.path" class="flex items-center gap-3 rounded-lg px-3 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-900" active-class="bg-blue-50 text-blue-700 dark:bg-blue-950/60 dark:text-blue-200">
            <component :is="item.icon" class="h-4 w-4" />
            {{ item.label }}
          </RouterLink>
        </nav>
      </aside>

      <main class="lg:pl-72">
        <header class="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-slate-200 bg-white/80 px-5 backdrop-blur dark:border-slate-800 dark:bg-slate-950/70">
          <div>
            <div class="text-sm text-slate-500 dark:text-slate-400">今天的目标不是完美，是恢复节奏</div>
            <div class="font-semibold">{{ store.user.goal }}</div>
          </div>
          <button class="rounded-lg border border-slate-200 p-2 hover:bg-slate-100 dark:border-slate-800 dark:hover:bg-slate-900" type="button" aria-label="切换主题" @click="isDark = !isDark">
            <Sun v-if="isDark" class="h-5 w-5" />
            <Moon v-else class="h-5 w-5" />
          </button>
        </header>

        <RouterView />

        <nav class="fixed inset-x-0 bottom-0 z-30 grid grid-cols-4 border-t border-slate-200 bg-white/95 p-2 dark:border-slate-800 dark:bg-slate-950/95 lg:hidden">
          <RouterLink v-for="item in mobileItems" :key="item.path" :to="item.path" class="flex flex-col items-center gap-1 rounded-lg px-2 py-1 text-xs text-slate-500" active-class="text-blue-600">
            <component :is="item.icon" class="h-5 w-5" />
            {{ item.short }}
          </RouterLink>
        </nav>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { RouterLink, RouterView } from 'vue-router';
import { Brain, Dumbbell, LayoutDashboard, LineChart, Moon, Settings, Sun, Trophy, Utensils, CheckCircle } from 'lucide-vue-next';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();
const isDark = ref(false);

const navItems = [
  { path: '/', label: 'Dashboard', short: '首页', icon: LayoutDashboard },
  { path: '/tasks', label: '每日任务', short: '任务', icon: CheckCircle },
  { path: '/training', label: '训练计划', short: '训练', icon: Dumbbell },
  { path: '/food', label: '饮食记录', short: '饮食', icon: Utensils },
  { path: '/analytics', label: '数据统计', short: '统计', icon: LineChart },
  { path: '/ai', label: 'AI 中心', short: 'AI', icon: Brain },
  { path: '/growth', label: '成长记录', short: '成长', icon: Trophy },
  { path: '/settings', label: '设置', short: '设置', icon: Settings }
];

const mobileItems = computed(() => navItems.slice(0, 4));
</script>
