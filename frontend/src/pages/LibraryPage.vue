<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getData, postData } from '../api'
import GameCard from '../components/GameCard.vue'
import { useAuthStore } from '../stores/auth'
import type { Game, PageResponse } from '../types'

const auth = useAuthStore()
const games = ref<Game[]>([])
const total = ref(0)
const totalPages = ref(0)
const page = ref(1)
const keyword = ref('')
const genre = ref('')
const sort = ref('rating_desc')
const loading = ref(false)
const error = ref('')
const notice = ref('')
const selected = ref<Game | null>(null)
const score = ref(8)

async function load() {
  loading.value = true
  error.value = ''
  try {
    const data = await getData<PageResponse<Game>>('/games', { page: page.value, size: 12, keyword: keyword.value || undefined, genre: genre.value || undefined, sort: sort.value })
    games.value = data.items
    total.value = data.total
    totalPages.value = data.totalPages
  } catch (cause) { error.value = (cause as Error).message }
  finally { loading.value = false }
}
function search() { page.value = 1; load() }
async function favorite(game: Game) {
  if (!auth.authenticated) { notice.value = '登录后才能收藏游戏'; return }
  try { await postData(`/favorites/${game.id}`); notice.value = `已收藏《${game.name}》` }
  catch (cause) { notice.value = (cause as Error).message }
}
async function openGame(game: Game) {
  selected.value = await getData<Game>(`/games/${game.id}`)
  if (auth.authenticated) await postData('/behaviors/views', { gameCode: game.id })
}
async function rate() {
  if (!selected.value || !auth.authenticated) { notice.value = '登录后才能评分'; return }
  try {
    await postData(`/games/${selected.value.id}/ratings`, { score: score.value })
    notice.value = `已为《${selected.value.name}》评分 ${score.value}`
    selected.value = null
  } catch (cause) { notice.value = (cause as Error).message }
}
async function changePage(next: number) { page.value = next; await load(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
onMounted(load)
</script>

<template>
  <form class="toolbar" @submit.prevent="search">
    <input v-model="keyword" placeholder="搜索游戏名、开发商或描述…" />
    <input v-model="genre" placeholder="类型，例如 RPG" />
    <select v-model="sort"><option value="rating_desc">评分最高</option><option value="release_date_desc">最新发行</option><option value="price_asc">价格最低</option><option value="name_asc">名称排序</option></select>
    <button class="primary-button">搜索</button>
  </form>
  <p v-if="notice" class="notice">{{ notice }}</p>
  <p class="muted" style="margin-bottom:16px">共找到 {{ total }} 款游戏 · 数据来自本地数据库</p>
  <p v-if="error" class="error">{{ error }}</p><p v-else-if="loading" class="loading">正在检索游戏…</p>
  <div v-else class="game-grid"><GameCard v-for="game in games" :key="game.id" :game="game" action-label="收藏" @action="favorite" @open="openGame" /></div>
  <div v-if="totalPages > 1" class="pagination"><button class="ghost-button" :disabled="page === 1" @click="changePage(page - 1)">上一页</button><span class="muted">{{ page }} / {{ totalPages }}</span><button class="ghost-button" :disabled="page === totalPages" @click="changePage(page + 1)">下一页</button></div>
  <div v-if="selected" class="modal-backdrop" @click.self="selected = null">
    <section class="modal panel">
      <button class="modal-close" @click="selected = null">×</button>
      <span class="eyebrow">{{ selected.id }} · {{ selected.genre }}</span>
      <h2>{{ selected.name }}</h2>
      <p class="modal-copy">{{ selected.description }}</p>
      <div class="tags"><span v-for="tag in selected.tags" :key="tag">{{ tag }}</span></div>
      <dl class="detail-grid"><div><dt>开发商</dt><dd>{{ selected.developer }}</dd></div><div><dt>发行日期</dt><dd>{{ selected.release_date }}</dd></div><div><dt>平台</dt><dd>{{ selected.platforms.join(' / ') }}</dd></div><div><dt>评分</dt><dd>★ {{ selected.rating }}</dd></div></dl>
      <div class="actions"><button class="primary-button" @click="favorite(selected)">加入收藏</button><div class="rating-box"><input v-model.number="score" type="number" min="1" max="10" step="0.5" /><button class="ghost-button" @click="rate">提交评分</button></div></div>
    </section>
  </div>
</template>
