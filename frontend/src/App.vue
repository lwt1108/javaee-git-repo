<template>
  <div class="header">
    <div class="inner">
      <div class="brand">VALORANT · VCT CN</div>
      <div>前后端分离 Vue 3 前端 · REST API 演示</div>
    </div>
  </div>

  <div class="container">
    <div class="tabs">
      <button v-for="t in tabs" :key="t.key" :class="{ active: current === t.key }" @click="switchTab(t.key)">
        {{ t.label }}
      </button>
    </div>

    <div class="card">
      <div class="loading" v-if="loading">正在加载 {{ currentLabel }} 数据...</div>

      <table v-if="!loading && current === 'teams'">
        <thead><tr><th>ID</th><th>队标</th><th>战队名称</th><th>全称</th><th>赛区</th></tr></thead>
        <tbody>
          <tr v-for="item in rows" :key="item.id">
            <td>{{ item.id }}</td><td><img :src="item.logo" alt=""></td>
            <td>{{ item.name }}</td><td>{{ item.fullName }}</td><td>{{ item.region }}</td>
          </tr>
        </tbody>
      </table>

      <table v-if="!loading && current === 'players'">
        <thead><tr><th>ID</th><th>头像</th><th>选手</th><th>姓名</th><th>位置</th><th>战队</th></tr></thead>
        <tbody>
          <tr v-for="item in rows" :key="item.id">
            <td>{{ item.id }}</td><td><img :src="item.avatar" alt=""></td>
            <td>{{ item.name }}</td><td>{{ item.realName }}</td><td>{{ item.position }}</td><td>{{ item.teamNameDisplay || item.teamName }}</td>
          </tr>
        </tbody>
      </table>

      <table v-if="!loading && current === 'matches'">
        <thead><tr><th>ID</th><th>对阵</th><th>阶段</th><th>时间</th><th>状态</th></tr></thead>
        <tbody>
          <tr v-for="item in rows" :key="item.id">
            <td>{{ item.id }}</td><td>{{ item.teamAName }} vs {{ item.teamBName }}</td>
            <td>{{ item.stage }}</td><td>{{ item.matchTime }}</td><td>{{ item.statusText || item.status }}</td>
          </tr>
        </tbody>
      </table>

      <table v-if="!loading && current === 'news'">
        <thead><tr><th>ID</th><th>封面</th><th>标题</th><th>浏览量</th><th>发布时间</th></tr></thead>
        <tbody>
          <tr v-for="item in rows" :key="item.id">
            <td>{{ item.id }}</td><td><img :src="item.cover" alt=""></td>
            <td>{{ item.title }}</td><td>{{ item.viewCount }}</td><td>{{ item.publishTime }}</td>
          </tr>
        </tbody>
      </table>

      <div class="stat-grid" v-if="!loading && current === 'stats'">
        <div v-for="(list, key) in stats" :key="key">
          <h3>{{ key === 'teamHeat' ? '战队综合热度' : key === 'playerHeat' ? '选手综合热度' : '资讯浏览量' }}</h3>
          <div class="bar-row" v-for="item in list" :key="item.name">
            <span>{{ item.name }}</span>
            <div class="bar" :style="{ width: Math.max(12, item.value * 3) + 'px' }">{{ item.value }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const tabs = [
  { key: 'teams', label: 'CN 战队', url: '/api/teams' },
  { key: 'players', label: 'CN 选手', url: '/api/players' },
  { key: 'matches', label: '国内赛程', url: '/api/matches' },
  { key: 'news', label: '赛事资讯', url: '/api/news' },
  { key: 'stats', label: '统计看板', url: '/api/statistics' }
]
const current = ref('teams')
const rows = ref([])
const stats = ref({})
const loading = ref(false)
const currentLabel = computed(() => tabs.find(t => t.key === current.value)?.label)

async function load() {
  loading.value = true
  const tab = tabs.find(t => t.key === current.value)
  try {
    const res = await axios.get(tab.url)
    if (current.value === 'stats') stats.value = res.data
    else rows.value = res.data
  } finally {
    loading.value = false
  }
}
function switchTab(key) {
  current.value = key
  load()
}
onMounted(load)
</script>
