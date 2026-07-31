<template>
  <main class="mx-auto max-w-6xl space-y-6 p-5 pb-24">
    <div>
      <p class="section-title">Growth</p>
      <h1 class="mt-2 text-3xl font-semibold">成长记录与奖励</h1>
    </div>
    <section class="grid gap-4 md:grid-cols-3">
      <StatCard label="连续记录" value="4 天" hint="记录本身就是胜利" />
      <StatCard label="本周奖励" value="2 枚" hint="非体重成就" />
      <StatCard label="下一里程碑" value="7 天" hint="解锁周复盘卡片" />
    </section>
    <section class="glass-panel rounded-lg p-5">
      <h2 class="text-xl font-semibold">里程碑</h2>
      <div class="mt-4 space-y-4">
        <div class="rounded-lg border border-green-200 bg-green-50 p-4 text-green-950 dark:border-green-900 dark:bg-green-950/30 dark:text-green-100">完成第一次低冲击训练</div>
        <div class="rounded-lg border border-blue-200 bg-blue-50 p-4 text-blue-950 dark:border-blue-900 dark:bg-blue-950/30 dark:text-blue-100">连续 3 天记录饮食</div>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import StatCard from '@/components/StatCard.vue';
</script>
