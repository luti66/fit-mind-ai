<template>
  <main class="mx-auto max-w-6xl space-y-6 p-5 pb-24">
    <div>
      <p class="section-title">Food Log</p>
      <h1 class="mt-2 text-3xl font-semibold">饮食记录</h1>
    </div>
    <section class="grid gap-4 md:grid-cols-3">
      <StatCard label="今日摄入" value="2100 kcal" hint="估算已足够用于趋势判断" />
      <StatCard label="蛋白质" value="92 g" hint="明天可略微提高" />
      <StatCard label="饮食质量" value="B" hint="少一次含糖饮料已计入奖励" />
    </section>
    <section class="glass-panel rounded-lg p-5">
      <h2 class="text-xl font-semibold">快速记录</h2>
      <div class="mt-4 grid gap-3 md:grid-cols-4">
        <button class="rounded-lg border border-slate-200 p-4 text-left hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-900">外卖估算</button>
        <button class="rounded-lg border border-slate-200 p-4 text-left hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-900">最近常吃</button>
        <button class="rounded-lg border border-slate-200 p-4 text-left hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-900">手动输入</button>
        <button class="rounded-lg border border-slate-200 p-4 text-left hover:bg-slate-50 dark:border-slate-800 dark:hover:bg-slate-900">问 AI 估算</button>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import StatCard from '@/components/StatCard.vue';
</script>
