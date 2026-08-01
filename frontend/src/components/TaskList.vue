<template>
  <div class="space-y-3">
    <button v-for="task in store.tasks" :key="task.id" type="button" class="flex w-full items-start gap-3 rounded-lg border border-slate-200 bg-white p-4 text-left transition hover:border-blue-200 hover:bg-blue-50/40 dark:border-slate-800 dark:bg-slate-900 dark:hover:border-blue-800 dark:hover:bg-blue-950/30" @click="store.toggleTask(task.id)">
      <span class="mt-0.5 flex h-6 w-6 items-center justify-center rounded-full border" :class="task.status === 'done' ? 'border-green-500 bg-green-500 text-white' : 'border-slate-300 dark:border-slate-700'">
        <Check v-if="task.status === 'done'" class="h-4 w-4" />
      </span>
      <span class="min-w-0 flex-1">
        <span class="block font-medium">{{ task.title }}</span>
        <span class="mt-1 block text-sm text-slate-500 dark:text-slate-400">{{ task.description }}</span>
      </span>
      <span class="rounded-full bg-slate-100 px-2 py-1 text-xs text-slate-500 dark:bg-slate-800 dark:text-slate-300">难度 {{ task.difficulty }}</span>
    </button>
  </div>
</template>

<script setup lang="ts">
import { Check } from 'lucide-vue-next';
import { useFitMindStore } from '@/stores/useFitMindStore';

const store = useFitMindStore();
</script>
