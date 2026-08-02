<template>
  <div class="chat-message msg-anim flex items-start gap-3" :class="isUser ? 'flex-row-reverse' : ''">
    <div
      v-if="isUser"
      class="user-avatar flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-slate-500 to-slate-700 text-white"
    >
      <User class="h-4 w-4" />
    </div>
    <div
      v-else
      class="ai-avatar flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-blue-500 to-violet-500 text-white"
    >
      <Sparkles class="h-4 w-4" />
    </div>

    <div class="flex max-w-[82%] flex-col" :class="isUser ? 'items-end' : 'items-start'">
      <div
        class="message-bubble rounded-2xl p-4 text-sm leading-6"
        :class="isUser
          ? 'rounded-tr-sm bg-gradient-to-br from-blue-600 to-violet-600 text-white'
          : 'rounded-tl-sm border border-slate-200/60 bg-white text-slate-800 shadow-sm dark:border-slate-700 dark:bg-slate-800 dark:text-slate-100'"
      >
        <div v-if="typing" class="flex items-center gap-2 text-slate-400">
          <span class="thinking-dot"></span>
          <span>AI正在思考...</span>
        </div>
        <div v-else class="markdown-body" v-html="renderMarkdown(content)"></div>
      </div>
      <span class="mt-1 px-1 text-[11px] text-slate-400">{{ time }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import MarkdownIt from 'markdown-it';
import { Sparkles, User } from 'lucide-vue-next';

interface Props {
  role: 'user' | 'assistant';
  content: string;
  time: string;
  typing?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  content: '',
  typing: false
});

const md = new MarkdownIt({ html: false, linkify: true, breaks: true });

const isUser = computed(() => props.role === 'user');

function renderMarkdown(content: string): string {
  return md.render(content || '');
}
</script>

<style scoped>
.msg-anim {
  animation: msgIn 0.28s ease both;
}

@keyframes msgIn {
  from {
    opacity: 0;
    transform: translateY(6px);
  }
  to {
    opacity: 1;
    transform: none;
  }
}

.thinking-dot {
  width: 8px;
  height: 8px;
  border-radius: 9999px;
  background: #7c3aed;
  animation: thinkPulse 1s ease-in-out infinite;
}

@keyframes thinkPulse {
  0%, 100% {
    opacity: 0.35;
    transform: scale(0.9);
  }
  50% {
    opacity: 1;
    transform: scale(1.1);
  }
}

.markdown-body {
  line-height: 1.7;
  word-break: break-word;
}

.markdown-body :deep(p) {
  margin: 0.35em 0;
}

.markdown-body :deep(p:first-child) {
  margin-top: 0;
}

.markdown-body :deep(p:last-child) {
  margin-bottom: 0;
}

.markdown-body :deep(ul),
.markdown-body :deep(ol) {
  margin: 0.4em 0;
  padding-left: 1.3em;
}

.markdown-body :deep(li) {
  margin: 0.2em 0;
}

.markdown-body :deep(h1),
.markdown-body :deep(h2),
.markdown-body :deep(h3) {
  margin: 0.5em 0 0.25em;
  font-size: 1em;
  font-weight: 700;
}

.markdown-body :deep(strong) {
  font-weight: 700;
}

.markdown-body :deep(code) {
  border-radius: 4px;
  background: rgba(100, 116, 139, 0.14);
  padding: 0.1em 0.35em;
  font-size: 0.92em;
}
</style>
