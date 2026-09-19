<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { deleteData, getData } from '../api'
import GameCard from '../components/GameCard.vue'
import { useAuthStore } from '../stores/auth'
import type { Game } from '../types'

const auth = useAuthStore()
const mode = ref<'login' | 'register'>('login')
const username = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const favorites = ref<Game[]>([])

async function submit() {
  loading.value = true; error.value = ''
  try { await auth.authenticate(mode.value, username.value, password.value); await loadFavorites() }
  catch (cause) { error.value = (cause as Error).message }
  finally { loading.value = false }
}
async function loadFavorites() { if (auth.authenticated) favorites.value = await getData<Game[]>('/favorites') }
async function remove(game: Game) { await deleteData(`/favorites/${game.id}`); await loadFavorites() }
function logout() { auth.logout(); favorites.value = [] }
onMounted(loadFavorites)
</script>

<template>
  <section v-if="!auth.authenticated" class="panel auth-card">
    <div class="panel-header"><h2>欢迎来到 GameInsight</h2><span>SECURE JWT</span></div>
    <div class="tabs"><button :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button><button :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button></div>
    <form class="form-grid" @submit.prevent="submit"><label>用户名<input v-model="username" minlength="3" maxlength="30" autocomplete="username" required /></label><label>密码<input v-model="password" type="password" minlength="8" maxlength="72" autocomplete="current-password" required /></label><p v-if="error" class="error" style="padding:0">{{ error }}</p><button class="primary-button" :disabled="loading">{{ loading ? '正在处理…' : mode === 'login' ? '安全登录' : '创建账户' }}</button></form>
  </section>
  <template v-else>
    <section class="panel profile-head"><span class="avatar">{{ auth.user?.username[0].toUpperCase() }}</span><div><h2>{{ auth.user?.username }}</h2><span class="muted">{{ auth.user?.role }} · JWT 已认证</span></div><button class="ghost-button" style="margin-left:auto" @click="logout">退出登录</button></section>
    <h2 class="section-title">我的收藏 · {{ favorites.length }}</h2>
    <div v-if="favorites.length" class="game-grid"><GameCard v-for="game in favorites" :key="game.id" :game="game" action-label="移除" @action="remove" /></div><div v-else class="panel empty">还没有收藏，去游戏库挑几款吧。</div>
  </template>
</template>
