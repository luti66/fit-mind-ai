<template>
  <main class="mx-auto max-w-6xl space-y-6 p-5 pb-24">
    <div>
      <p class="section-title">Training Plan</p>
      <h1 class="mt-2 text-3xl font-semibold">训练计划</h1>
    </div>
    <section class="grid gap-4 md:grid-cols-3">
      <StatCard label="本周训练" value="3 次" hint="低冲击优先" />
      <StatCard label="今日训练" value="13 分钟" hint="步行 + 拉伸" />
      <StatCard label="安全策略" value="保护关节" hint="暂不安排跑跳" />
    </section>
    <section class="glass-panel rounded-lg p-5">
      <h2 class="text-xl font-semibold">今日动作</h2>
      <div class="mt-4 grid gap-3 md:grid-cols-3">
        <div class="rounded-lg border border-slate-200 p-4 dark:border-slate-800">
          <div class="font-semibold">饭后慢走</div>
          <p class="mt-2 text-sm text-slate-500">8 分钟，能说话的强度。</p>
        </div>
        <div class="rounded-lg border border-slate-200 p-4 dark:border-slate-800">
          <div class="font-semibold">椅子坐站</div>
          <p class="mt-2 text-sm text-slate-500">2 组，每组 6 次。</p>
        </div>
        <div class="rounded-lg border border-slate-200 p-4 dark:border-slate-800">
          <div class="font-semibold">肩颈拉伸</div>
          <p class="mt-2 text-sm text-slate-500">5 分钟，久坐恢复。</p>
        </div>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import StatCard from '@/components/StatCard.vue';
</script>
