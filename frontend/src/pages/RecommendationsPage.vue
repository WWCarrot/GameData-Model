<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getData, postData } from '../api'
import GameCard from '../components/GameCard.vue'
import { useAuthStore } from '../stores/auth'
import type { Game, Recommendation } from '../types'

const auth = useAuthStore()
const items = ref<Recommendation[]>([])
const loading = ref(false)
const error = ref('')
const notice = ref('')
async function load() {
  if (!auth.authenticated) return
  loading.value = true
  try { items.value = await getData<Recommendation[]>('/recommendations', { limit: 12 }) }
  catch (cause) { error.value = (cause as Error).message }
  finally { loading.value = false }
}
async function favorite(game: Game) {
  try { await postData(`/favorites/${game.id}`); notice.value = `已收藏《${game.name}》，推荐偏好将随之更新` }
  catch (cause) { notice.value = (cause as Error).message }
}
onMounted(load)
</script>

<template>
  <div v-if="!auth.authenticated" class="panel empty"><h2>登录后生成你的专属推荐</h2><p>收藏、评分与浏览行为都会成为可解释的推荐信号。</p><RouterLink class="primary-button" to="/account">前往登录</RouterLink></div>
  <template v-else>
    <div class="notice">推荐算法综合评分、类型、标签和平台偏好，每张卡片都会说明主要匹配原因。</div>
    <p v-if="notice" class="notice">{{ notice }}</p><p v-if="error" class="error">{{ error }}</p><p v-else-if="loading" class="loading">正在计算个性化结果…</p>
    <div v-else class="game-grid"><GameCard v-for="item in items" :key="item.game.id" :game="item.game" :reason="item.reason" :score="item.matchScore" action-label="收藏" @action="favorite" /></div>
  </template>
</template>
