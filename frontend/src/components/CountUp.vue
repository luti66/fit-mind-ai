<template>
  <span class="tabular-nums">{{ prefix }}{{ text }}{{ suffix }}</span>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue';

const props = withDefaults(
  defineProps<{
    value: number;
    decimals?: number;
    prefix?: string;
    suffix?: string;
    duration?: number;
  }>(),
  { decimals: 0, prefix: '', suffix: '', duration: 900 }
);

const display = ref(0);
let raf = 0;

function animate() {
  cancelAnimationFrame(raf);
  const start = performance.now();
  const from = display.value;
  const to = props.value;
  const step = (t: number) => {
    const p = Math.min(1, (t - start) / props.duration);
    const eased = 1 - Math.pow(1 - p, 3);
    display.value = from + (to - from) * eased;
    if (p < 1) raf = requestAnimationFrame(step);
  };
  raf = requestAnimationFrame(step);
}

onMounted(animate);
watch(() => props.value, animate);

const text = computed(() => display.value.toFixed(props.decimals));
</script>
