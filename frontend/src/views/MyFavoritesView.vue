<template>
  <main class="page">
    <h1>我的收藏</h1>
    <el-skeleton v-if="loading" :rows="5" animated />
    <el-empty v-else-if="!page.records.length" description="暂无收藏" />
    <template v-else>
      <ArticleCard v-for="article in page.records" :key="article.id" :article="article" />
      <el-pagination
        layout="prev, pager, next"
        :current-page="query.pageNum"
        :page-size="query.pageSize"
        :total="page.total"
        @current-change="(value: number) => { query.pageNum = value; loadData() }"
      />
    </template>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import { listMyFavorites, type ArticleSummary } from '@/api/article'
import type { PageResult } from '@/api/request'
import ArticleCard from '@/components/ArticleCard.vue'

const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10 })
const page = ref<PageResult<ArticleSummary>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 })

async function loadData() {
  loading.value = true
  try {
    page.value = await listMyFavorites(query)
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
