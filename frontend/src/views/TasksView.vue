<template>
  <main class="mx-auto max-w-5xl space-y-6 p-5 pb-24">
    <div>
      <p class="section-title">Daily Goal</p>
      <h1 class="mt-2 text-3xl font-semibold">每日任务</h1>
      <p class="mt-2 text-slate-500 dark:text-slate-400">任务会根据完成率、身体状态和工作压力自动调整。</p>
      <p v-if="store.error" class="mt-2 text-sm text-red-500">{{ store.error }}</p>
    </div>
    <TaskList />
    <section class="glass-panel rounded-lg p-5">
      <h2 class="text-xl font-semibold">未完成时的 Agent 策略</h2>
      <p class="mt-3 leading-7 text-slate-600 dark:text-slate-300">如果连续三天低完成率，系统会降低任务数量、缩短训练时间，并把目标改成恢复节奏，而不是重复提醒。</p>
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import TaskList from '@/components/TaskList.vue';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();

onMounted(() => {
  store.loadTasks();
});
</script>
