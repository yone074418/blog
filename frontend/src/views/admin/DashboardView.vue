<template>
  <main class="admin-page">
    <div class="stat-grid">
      <section v-for="card in cards" :key="card.label" class="stat-card">
        <span>{{ card.label }}</span>
        <strong>{{ card.value }}</strong>
      </section>
    </div>
    <section class="admin-panel">
      <h2>热门文章</h2>
      <el-table :data="dashboard?.hotArticles || []" empty-text="暂无热门文章">
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="viewCount" label="浏览" width="100" />
        <el-table-column prop="likeCount" label="点赞" width="100" />
        <el-table-column prop="commentCount" label="评论" width="100" />
      </el-table>
    </section>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { getDashboard, type Dashboard } from '@/api/admin'

const dashboard = ref<Dashboard>()
const cards = computed(() => [
  { label: '用户总数', value: dashboard.value?.userTotal || 0 },
  { label: '文章总数', value: dashboard.value?.articleTotal || 0 },
  { label: '评论总数', value: dashboard.value?.commentTotal || 0 },
  { label: '今日新用户', value: dashboard.value?.todayNewUsers || 0 },
  { label: '今日新文章', value: dashboard.value?.todayNewArticles || 0 }
])

onMounted(async () => {
  dashboard.value = await getDashboard()
})
</script>
