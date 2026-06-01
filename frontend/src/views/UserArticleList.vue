<template>
  <main class="page">
    <div class="page-heading">
      <h1>{{ title }}</h1>
      <el-button type="primary" @click="router.push('/write')">写新文章</el-button>
    </div>
    <el-skeleton v-if="loading" :rows="5" animated />
    <el-empty v-else-if="!filteredRecords.length" description="暂无内容" />
    <template v-else>
      <ArticleCard v-for="article in filteredRecords" :key="article.id" :article="article" />
    </template>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { listMyArticles, type ArticleSummary } from '@/api/article'
import ArticleCard from '@/components/ArticleCard.vue'

const props = defineProps<{
  title: string
  statusFilter?: number
}>()

const router = useRouter()
const loading = ref(false)
const records = ref<ArticleSummary[]>([])

const filteredRecords = computed(() =>
  typeof props.statusFilter === 'number'
    ? records.value.filter((item) => item.status === props.statusFilter)
    : records.value
)

async function loadData() {
  loading.value = true
  try {
    records.value = (await listMyArticles({ pageNum: 1, pageSize: 50 })).records
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
