<template>
  <div class="glass-panel hover-lift group relative overflow-hidden rounded-2xl p-5">
    <div class="absolute inset-x-0 top-0 h-1 bg-gradient-to-r from-blue-500 via-violet-500 to-emerald-400 opacity-0 transition-opacity duration-300 group-hover:opacity-100"></div>
    <div class="flex items-start justify-between">
      <span class="flex h-10 w-10 items-center justify-center rounded-xl" :style="{ background: accent + '1f', color: accent }">
        <component :is="icon" v-if="icon" class="h-5 w-5" />
      </span>
      <span
        v-if="delta != null"
        class="inline-flex items-center gap-0.5 rounded-full px-2 py-0.5 text-xs font-medium"
        :class="delta >= 0 ? 'bg-green-50 text-green-600 dark:bg-green-950/40 dark:text-green-300' : 'bg-red-50 text-red-600 dark:bg-red-950/40 dark:text-red-300'"
      >{{ delta >= 0 ? '▲' : '▼' }} {{ Math.abs(delta) }}{{ unit }}</span>
    </div>

    <p class="mt-4 text-sm text-slate-500">{{ label }}</p>
    <div class="mt-1 flex items-baseline gap-1">
      <CountUp
        v-if="animate && typeof value === 'number'"
        :value="value"
        :decimals="decimals"
        :suffix="unit"
        class="text-2xl font-semibold"
      />
      <template v-else>
        <span class="text-2xl font-semibold tabular-nums">{{ value }}</span>
        <span v-if="unit" class="text-sm text-slate-500">{{ unit }}</span>
      </template>
    </div>

    <svg v-if="spark && spark.length > 1" :viewBox="`0 0 ${w} ${h}`" preserveAspectRatio="none" class="mt-3 h-10 w-full">
      <polyline :points="points" fill="none" stroke-width="2" :stroke="accent" stroke-linecap="round" stroke-linejoin="round" />
    </svg>

    <p v-if="hint" class="mt-2 text-xs text-slate-400">{{ hint }}</p>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { Component } from 'vue';
import CountUp from '@/components/CountUp.vue';

const props = withDefaults(
  defineProps<{
    label: string;
    value: string | number;
    unit?: string;
    delta?: number | null;
    hint?: string;
    icon?: Component;
    accent?: string;
    spark?: number[];
    animate?: boolean;
    decimals?: number;
  }>(),
  { unit: '', delta: null, hint: '', accent: '#2563eb', spark: () => [], animate: false, decimals: 0 }
);

const w = 100;
const h = 32;
const points = computed(() => {
  const data = props.spark;
  if (!data || data.length < 2) return '';
  const min = Math.min(...data);
  const max = Math.max(...data);
  const range = max - min || 1;
  return data
    .map((v, i) => {
      const x = (i / (data.length - 1)) * w;
      const y = h - ((v - min) / range) * (h - 4) - 2;
      return `${x.toFixed(1)},${y.toFixed(1)}`;
    })
    .join(' ');
});
</script>
