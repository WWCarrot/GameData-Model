<script setup lang="ts">
import type { Game } from '../types'

defineProps<{ game: Game; reason?: string; score?: number; actionLabel?: string }>()
defineEmits<{ action: [game: Game]; open: [game: Game] }>()

const palettes = [
  ['#5b6cff', '#0b1939'], ['#a855f7', '#24103f'], ['#0ea5e9', '#082d42'],
  ['#10b981', '#092f2b'], ['#f97316', '#3a1609'], ['#ec4899', '#3d1028'],
]
function palette(id: string) {
  const value = [...id].reduce((sum, char) => sum + char.charCodeAt(0), 0)
  const [start, end] = palettes[value % palettes.length]
  return `linear-gradient(145deg, ${start}, ${end})`
}
</script>

<template>
  <article class="game-card" tabindex="0" @click="$emit('open', game)" @keydown.enter="$emit('open', game)">
    <div class="game-cover" :style="{ background: palette(game.id) }">
      <span>{{ game.name.slice(0, 2).toUpperCase() }}</span><b>{{ game.genre }}</b>
    </div>
    <div class="game-body">
      <div class="game-heading"><h3>{{ game.name }}</h3><span class="rating">★ {{ game.rating }}</span></div>
      <p v-if="reason" class="reason">{{ reason }}<b v-if="score"> · {{ score }} 分</b></p>
      <p v-else class="description">{{ game.description }}</p>
      <div class="tags"><span v-for="tag in game.tags.slice(0, 3)" :key="tag">{{ tag }}</span></div>
      <div class="game-footer">
        <span>{{ game.price === 0 ? '免费' : `¥ ${game.price}` }}</span>
        <button v-if="actionLabel" @click.stop="$emit('action', game)">{{ actionLabel }}</button>
      </div>
    </div>
  </article>
</template>
