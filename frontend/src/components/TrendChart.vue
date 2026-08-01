<template>
  <div ref="chartEl" class="h-72 w-full"></div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue';
import * as echarts from 'echarts';
import type { MetricPoint } from '@/types/domain';

const props = defineProps<{
  data: MetricPoint[];
  name: string;
  color: string;
}>();

const chartEl = ref<HTMLDivElement | null>(null);

function renderChart() {
  if (!chartEl.value) return;
  const chart = echarts.init(chartEl.value);
  chart.setOption({
    grid: { left: 36, right: 16, top: 24, bottom: 32 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: props.data.map((item) => item.date), boundaryGap: false },
    yAxis: { type: 'value', scale: true },
    series: [
      {
        name: props.name,
        type: 'line',
        smooth: true,
        data: props.data.map((item) => item.value),
        lineStyle: { color: props.color, width: 3 },
        itemStyle: { color: props.color },
        areaStyle: { color: `${props.color}22` }
      }
    ]
  });
  window.addEventListener('resize', () => chart.resize());
}

onMounted(renderChart);
watch(() => props.data, renderChart, { deep: true });
</script>
