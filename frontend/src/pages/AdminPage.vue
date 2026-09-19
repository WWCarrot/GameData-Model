<script setup lang="ts">
import { reactive, ref } from 'vue'
import { deleteData, postData, putData } from '../api'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const notice = ref('')
const editing = ref(false)
const form = reactive({
  gameCode: 'game-061', name: '', platforms: '电脑', genre: '', price: 0, rating: 8,
  good: 80, medium: 15, poor: 5, tags: '单人,剧情', releaseDate: '2026-01-01', developer: '', description: '',
})
function payload() {
  return {
    gameCode: form.gameCode, name: form.name,
    platforms: form.platforms.split(',').map((item) => item.trim()).filter(Boolean),
    genre: form.genre, price: form.price, rating: form.rating,
    reviewDistribution: { good: form.good, medium: form.medium, poor: form.poor },
    tags: form.tags.split(',').map((item) => item.trim()).filter(Boolean),
    releaseDate: form.releaseDate, developer: form.developer, description: form.description,
  }
}
async function save() {
  try {
    if (editing.value) await putData(`/admin/games/${form.gameCode}`, payload())
    else await postData('/admin/games', payload())
    notice.value = editing.value ? '游戏已更新' : '游戏已新增'
  } catch (cause) { notice.value = (cause as Error).message }
}
async function remove() {
  if (!confirm(`确定删除 ${form.gameCode} 吗？`)) return
  try { await deleteData(`/admin/games/${form.gameCode}`); notice.value = '游戏已删除' }
  catch (cause) { notice.value = (cause as Error).message }
}
</script>

<template>
  <div v-if="auth.user?.role !== 'ADMIN'" class="panel empty"><h2>仅管理员可访问</h2><p>后台接口同时受 Spring Security RBAC 保护。</p></div>
  <section v-else class="panel">
    <div class="panel-header"><h2>游戏目录维护</h2><span>ADMIN ONLY</span></div>
    <p class="notice">新增与更新会在同一事务中维护游戏、平台和标签关系，并使统计缓存失效。</p>
    <p v-if="notice" class="notice">{{ notice }}</p>
    <div class="tabs"><button :class="{ active: !editing }" @click="editing = false">新增游戏</button><button :class="{ active: editing }" @click="editing = true">更新游戏</button></div>
    <form class="admin-form" @submit.prevent="save">
      <label>业务编号<input v-model="form.gameCode" pattern="game-[0-9]{3}" required /></label>
      <label>游戏名称<input v-model="form.name" required /></label>
      <label>类型<input v-model="form.genre" required /></label>
      <label>开发商<input v-model="form.developer" required /></label>
      <label>平台（逗号分隔）<input v-model="form.platforms" required /></label>
      <label>标签（逗号分隔）<input v-model="form.tags" required /></label>
      <label>价格<input v-model.number="form.price" type="number" min="0" step="0.01" required /></label>
      <label>评分<input v-model.number="form.rating" type="number" min="0" max="10" step="0.1" required /></label>
      <label>好评占比<input v-model.number="form.good" type="number" min="0" max="100" required /></label>
      <label>中评占比<input v-model.number="form.medium" type="number" min="0" max="100" required /></label>
      <label>差评占比<input v-model.number="form.poor" type="number" min="0" max="100" required /></label>
      <label>发行日期<input v-model="form.releaseDate" type="date" required /></label>
      <label class="full-row">简介<textarea v-model="form.description" rows="5" required></textarea></label>
      <div class="actions full-row"><button class="primary-button">{{ editing ? '保存更新' : '新增游戏' }}</button><button v-if="editing" type="button" class="ghost-button danger" @click="remove">删除这个游戏</button></div>
    </form>
  </section>
</template>
