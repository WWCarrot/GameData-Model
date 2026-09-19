<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getData, postData } from '../api'
import { useAuthStore } from '../stores/auth'
import type { AgentChat, AgentStatus, Recommendation } from '../types'

const auth = useAuthStore()
const status = ref<AgentStatus | null>(null)
const input = ref('')
const sending = ref(false)
const conversationId = ref<number>()
const recommendations = ref<Recommendation[]>([])
const messages = ref<{ role: 'user' | 'assistant'; content: string; meta?: string }[]>([
  { role: 'assistant', content: '你好，我是 GameInsight 游戏顾问。告诉我你的预算、喜欢的类型，或者直接问“最近适合玩什么？”' },
])
const suggestions = ['推荐几款适合周末玩的游戏', '我喜欢 RPG，有什么高分选择？', '推荐几款免费的游戏']

async function send(preset?: string) {
  const message = (preset ?? input.value).trim()
  if (!message || sending.value) return
  messages.value.push({ role: 'user', content: message })
  input.value = ''
  sending.value = true
  try {
    const result = await postData<AgentChat>('/agent/chat', { conversationId: conversationId.value, message })
    conversationId.value = result.conversationId
    recommendations.value = result.recommendations
    messages.value.push({ role: 'assistant', content: result.answer, meta: `${result.provider} · ${result.durationMs} ms` })
  } catch (cause) { messages.value.push({ role: 'assistant', content: `请求失败：${(cause as Error).message}` }) }
  finally { sending.value = false }
}
onMounted(async () => { if (auth.authenticated) status.value = await getData<AgentStatus>('/agent/status') })
</script>

<template>
  <div v-if="!auth.authenticated" class="panel empty"><h2>登录后使用游戏顾问</h2><p>顾问只会访问当前用户的偏好数据，不接收前端传入的 userId。</p><RouterLink class="primary-button" to="/account">前往登录</RouterLink></div>
  <div v-else class="advisor-layout">
    <section class="panel chat-panel">
      <div class="panel-header"><h2>对话</h2><span>{{ status?.aiEnabled ? 'DEEPSEEK AGENT' : 'LOCAL ENGINE' }}</span></div>
      <div class="messages"><div v-for="(message, index) in messages" :key="index" class="message" :class="message.role"><span>{{ message.content }}</span><small v-if="message.meta">{{ message.meta }}</small></div><div v-if="sending" class="message assistant">正在分析你的偏好…</div></div>
      <form class="chat-form" @submit.prevent="send()"><textarea v-model="input" maxlength="1000" placeholder="说说你想玩的游戏…" @keydown.enter.exact.prevent="send()"></textarea><button class="primary-button" :disabled="sending">发送</button></form>
    </section>
    <aside class="panel">
      <div class="panel-header"><h2>运行模式</h2><span>{{ status?.provider }}</span></div>
      <p class="notice">{{ status?.description ?? '正在读取顾问状态…' }}</p>
      <h3 class="section-title">试着这样问</h3><div class="suggestions"><button v-for="item in suggestions" :key="item" class="suggestion" @click="send(item)">{{ item }}</button></div>
      <template v-if="recommendations.length"><h3 class="section-title">本轮候选</h3><div class="rank-list"><div v-for="(item, index) in recommendations.slice(0, 4)" :key="item.game.id" class="rank-item"><span class="rank-number">0{{ index + 1 }}</span><small>{{ item.game.name }}</small><strong>{{ item.matchScore }}</strong></div></div></template>
    </aside>
  </div>
</template>
