<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useAuthStore } from './stores/auth'

const route = useRoute()
const auth = useAuthStore()
const mobileOpen = ref(false)
const pageTitles: Record<string, string> = {
  '/': '数据总览',
  '/library': '发现游戏',
  '/recommendations': '为你推荐',
  '/advisor': 'AI 游戏顾问',
  '/account': '我的账户',
  '/admin': '后台管理',
}
const title = computed(() => pageTitles[route.path] ?? 'GameInsight')
const navItems = computed(() => [
  { to: '/', icon: '◫', label: '数据总览' },
  { to: '/library', icon: '⌕', label: '游戏库' },
  { to: '/recommendations', icon: '✦', label: '个性推荐' },
  { to: '/advisor', icon: '⌁', label: 'AI 顾问' },
  { to: '/account', icon: '◎', label: '我的账户' },
  ...(auth.user?.role === 'ADMIN' ? [{ to: '/admin', icon: '◇', label: '后台管理' }] : []),
])
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar" :class="{ open: mobileOpen }">
      <div class="brand">
        <div class="brand-mark">G</div>
        <div><strong>GameInsight</strong><span>PLAY SMARTER</span></div>
      </div>
      <nav>
        <RouterLink v-for="item in navItems" :key="item.to" :to="item.to" @click="mobileOpen = false">
          <span class="nav-icon">{{ item.icon }}</span>{{ item.label }}
        </RouterLink>
      </nav>
      <div class="sidebar-foot">
        <span class="status-dot"></span>
        <div><strong>服务在线</strong><small>Spring Boot 3.5.9</small></div>
      </div>
    </aside>

    <main class="main-area">
      <header class="topbar">
        <button class="menu-button" @click="mobileOpen = !mobileOpen">☰</button>
        <div><span class="eyebrow">GAME DATA PLATFORM</span><h1>{{ title }}</h1></div>
        <RouterLink to="/account" class="user-chip">
          <span class="avatar">{{ auth.user?.username?.[0]?.toUpperCase() ?? '?' }}</span>
          <span>{{ auth.user?.username ?? '登录' }}</span>
        </RouterLink>
      </header>
      <div class="page-content"><RouterView /></div>
    </main>
    <div v-if="mobileOpen" class="overlay" @click="mobileOpen = false"></div>
  </div>
</template>
