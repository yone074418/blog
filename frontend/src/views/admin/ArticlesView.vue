<template>
  <main class="admin-page">
    <section class="admin-panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" clearable placeholder="标题或作者" />
        <el-select v-model="query.status" clearable placeholder="状态">
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已下架" :value="2" />
        </el-select>
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
      <el-table :data="page.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="authorNickname" label="作者" />
        <el-table-column prop="viewCount" label="浏览" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag>{{ statusText(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button text @click="router.push(`/articles/${row.id}`)">查看</el-button>
            <el-button text @click="restoreAdminArticle(row.id).then(loadData)">恢复</el-button>
            <el-button text type="warning" @click="offlineAdminArticle(row.id).then(loadData)">下架</el-button>
            <el-button text type="danger" @click="deleteAdminArticle(row.id).then(loadData)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination layout="prev, pager, next" :total="page.total" :page-size="query.pageSize" @current-change="changePage" />
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { deleteAdminArticle, listAdminArticles, offlineAdminArticle, restoreAdminArticle } from '@/api/admin'
import type { ArticleSummary } from '@/api/article'
import type { PageResult } from '@/api/request'

const router = useRouter()
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined as number | undefined })
const page = ref<PageResult<ArticleSummary>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 })

function statusText(status?: number) {
  return ({ 0: '草稿', 1: '已发布', 2: '已下架' } as Record<number, string>)[status ?? -1] || '未知'
}

async function loadData() {
  loading.value = true
  try {
    page.value = await listAdminArticles(query)
  } finally {
    loading.value = false
  }
}

function changePage(value: number) {
  query.pageNum = value
  loadData()
}

onMounted(loadData)
</script>
