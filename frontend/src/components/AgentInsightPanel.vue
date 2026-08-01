<template>
  <div class="space-y-3">
    <article v-for="insight in store.insights" :key="insight.title" class="rounded-lg border p-4" :class="toneClass(insight.tone)">
      <div class="flex items-center gap-2 font-semibold">
        <Sparkles class="h-4 w-4" />
        {{ insight.title }}
      </div>
      <p class="mt-2 text-sm leading-6">{{ insight.body }}</p>
    </article>
  </div>
</template>

<script setup lang="ts">
import { Sparkles } from 'lucide-vue-next';
import { useFitMindStore } from '@/stores/useFitMindStore';
import type { AgentInsight } from '@/types/domain';

const store = useFitMindStore();

function toneClass(tone: AgentInsight['tone']) {
  return {
    calm: 'border-blue-200 bg-blue-50 text-blue-950 dark:border-blue-900 dark:bg-blue-950/30 dark:text-blue-100',
    success: 'border-green-200 bg-green-50 text-green-950 dark:border-green-900 dark:bg-green-950/30 dark:text-green-100',
    warning: 'border-amber-200 bg-amber-50 text-amber-950 dark:border-amber-900 dark:bg-amber-950/30 dark:text-amber-100'
  }[tone];
}
</script>
