<template>
  <section class="glass-panel rounded-lg p-5">
    <div class="flex items-center justify-between">
      <span class="text-sm text-slate-500 dark:text-slate-400">{{ label }}</span>
      <span v-if="tag" class="rounded-full bg-slate-100 px-2 py-1 text-xs text-slate-500 dark:bg-slate-800 dark:text-slate-300">{{ tag }}</span>
    </div>
    <div class="mt-3 text-3xl font-semibold">{{ value }}</div>
    <p class="mt-2 text-sm text-slate-500 dark:text-slate-400">{{ hint }}</p>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  label: string;
  value: string | number;
  hint: string;
  tag?: string;
}>();
</script>
