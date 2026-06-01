<template>
  <main class="admin-page">
    <section class="admin-panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" clearable placeholder="评论内容" />
        <el-input-number v-model="query.articleId" :min="1" placeholder="文章 ID" />
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
      <el-table :data="page.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="articleTitle" label="文章" />
        <el-table-column prop="content" label="评论内容" min-width="260" />
        <el-table-column prop="userNickname" label="用户" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }"><el-button text type="danger" @click="deleteAdminComment(row.id).then(loadData)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination layout="prev, pager, next" :total="page.total" :page-size="query.pageSize" @current-change="changePage" />
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'

import { deleteAdminComment, listAdminComments, type AdminComment } from '@/api/comment'
import type { PageResult } from '@/api/request'

const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', articleId: undefined as number | undefined })
const page = ref<PageResult<AdminComment>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 })

async function loadData() {
  loading.value = true
  try {
    page.value = await listAdminComments(query)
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
