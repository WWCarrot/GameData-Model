<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent } from 'echarts/components'
import { graphic, init, use, type ECharts } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { getData } from '../api'
import type { Overview } from '../types'

use([BarChart, GridComponent, TooltipComponent, CanvasRenderer])

const overview = ref<Overview | null>(null)
const error = ref('')
const chartEl = ref<HTMLElement | null>(null)
let chart: ECharts | null = null
const resizeChart = () => chart?.resize()

function renderChart() {
  if (!chartEl.value || !overview.value) return
  chart = init(chartEl.value)
  chart.setOption({
    grid: { left: 32, right: 15, top: 15, bottom: 28 },
    tooltip: { trigger: 'axis', backgroundColor: '#151e2d', borderColor: '#2a3548', textStyle: { color: '#fff' } },
    xAxis: { type: 'category', data: overview.value.topGenres.map((item) => item.name), axisLabel: { color: '#77849a' }, axisLine: { lineStyle: { color: '#263147' } } },
    yAxis: { type: 'value', axisLabel: { color: '#77849a' }, splitLine: { lineStyle: { color: 'rgba(150,170,200,.08)' } } },
    series: [{ type: 'bar', data: overview.value.topGenres.map((item) => item.count), barWidth: 25, itemStyle: { borderRadius: [7, 7, 0, 0], color: new graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#8795ff' }, { offset: 1, color: '#4654c8' }]) } }],
  })
}

onMounted(async () => {
  try {
    overview.value = await getData<Overview>('/statistics/overview')
    await nextTick()
    renderChart()
    window.addEventListener('resize', resizeChart)
  } catch (cause) { error.value = (cause as Error).message }
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  chart?.dispose()
})
</script>

<template>
  <section class="hero">
    <div class="hero-copy">
      <span class="eyebrow">INTELLIGENT DISCOVERY</span>
      <h2>看懂数据，找到你的<br><span>下一款游戏</span></h2>
      <p>聚合游戏目录、用户行为和可解释推荐，用 Java 全栈项目展示从数据建模到 AI 应用的完整链路。</p>
      <div class="hero-actions"><RouterLink class="primary-button" to="/recommendations">查看我的推荐</RouterLink><RouterLink class="ghost-button" to="/library">浏览游戏库</RouterLink></div>
    </div>
  </section>
  <p v-if="error" class="error">{{ error }}</p>
  <template v-if="overview">
    <section class="stats-grid">
      <div class="stat-card"><small>收录游戏</small><strong>{{ overview.totalGames }}</strong><em>{{ overview.freeGames }} 款免费</em></div>
      <div class="stat-card"><small>平均评分</small><strong>{{ overview.averageRating }}</strong><em>满分 10 分</em></div>
      <div class="stat-card"><small>活跃用户</small><strong>{{ overview.totalUsers }}</strong><em>{{ overview.totalBehaviors }} 次行为</em></div>
      <div class="stat-card"><small>偏好信号</small><strong>{{ overview.totalFavorites + overview.totalRatings }}</strong><em>收藏与评分</em></div>
    </section>
    <section class="two-columns">
      <div class="panel"><div class="panel-header"><h2>类型分布</h2><span>TOP GENRES</span></div><div ref="chartEl" class="chart"></div></div>
      <div class="panel"><div class="panel-header"><h2>热门游戏</h2><span>REAL-TIME</span></div><div class="rank-list"><div v-for="(item, index) in overview.popularGames" :key="item.name" class="rank-item"><span class="rank-number">0{{ index + 1 }}</span><small>{{ item.name }}</small><strong>{{ item.count }} 热度</strong></div></div></div>
    </section>
  </template>
  <p v-else-if="!error" class="loading">正在加载数据看板…</p>
</template>
