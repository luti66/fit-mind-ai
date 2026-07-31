<template>
  <main class="mx-auto max-w-4xl space-y-6 p-5 pb-24">
    <div>
      <p class="section-title">Settings</p>
      <h1 class="mt-2 text-3xl font-semibold">设置</h1>
    </div>
    <section class="glass-panel rounded-lg p-5">
      <h2 class="text-xl font-semibold">个人资料</h2>
      <div class="mt-4 grid gap-4 md:grid-cols-2">
        <label class="space-y-2 text-sm">身高<input class="w-full rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-slate-800 dark:bg-slate-950" value="174 cm" /></label>
        <label class="space-y-2 text-sm">体重<input class="w-full rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-slate-800 dark:bg-slate-950" value="135 kg" /></label>
        <label class="space-y-2 text-sm">提醒时间<input class="w-full rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-slate-800 dark:bg-slate-950" value="22:00" /></label>
        <label class="space-y-2 text-sm">首选模型<input class="w-full rounded-lg border border-slate-200 bg-white px-3 py-2 dark:border-slate-800 dark:bg-slate-950" value="OpenAI / DeepSeek / Qwen" /></label>
      </div>
    </section>
  </main>
</template>
