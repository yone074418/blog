<template>
  <main class="admin-page">
    <section class="admin-panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" clearable :placeholder="`${label}名称`" />
        <el-button type="primary" @click="loadData">筛选</el-button>
        <el-button @click="openDialog()">新增{{ label }}</el-button>
      </div>
      <el-table :data="page.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column :prop="nameKey" :label="`${label}名称`" />
        <el-table-column v-if="type === 'category'" prop="description" label="描述" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
    <el-dialog v-model="dialogVisible" :title="`${currentId ? '编辑' : '新增'}${label}`" width="460px">
      <el-form label-position="top">
        <el-form-item :label="`${label}名称`"><el-input v-model="form.name" /></el-form-item>
        <el-form-item v-if="type === 'category'" label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'

import { createCategory, deleteCategory, listAdminCategories, updateCategory, type Category } from '@/api/category'
import type { PageResult } from '@/api/request'
import { createTag, deleteTag, listAdminTags, updateTag, type Tag } from '@/api/tag'

const props = defineProps<{ type: 'category' | 'tag' }>()
const loading = ref(false)
const dialogVisible = ref(false)
const currentId = ref<number>()
const query = reactive({ pageNum: 1, pageSize: 20, keyword: '' })
const form = reactive({ name: '', description: '', status: 1 })
const page = ref<PageResult<Category | Tag>>({ records: [], total: 0, pageNum: 1, pageSize: 20, pages: 0 })
const label = computed(() => (props.type === 'category' ? '分类' : '标签'))
const nameKey = computed(() => (props.type === 'category' ? 'categoryName' : 'tagName'))

async function loadData() {
  loading.value = true
  try {
    page.value = props.type === 'category' ? await listAdminCategories(query) : await listAdminTags(query)
  } finally {
    loading.value = false
  }
}

function openDialog(row?: Category | Tag) {
  currentId.value = row?.id
  form.name = row ? String(row[nameKey.value as keyof typeof row] || '') : ''
  form.description = 'description' in (row || {}) ? String((row as Category).description || '') : ''
  form.status = row?.status ?? 1
  dialogVisible.value = true
}

async function save() {
  if (props.type === 'category') {
    const data = { categoryName: form.name, description: form.description, status: form.status }
    currentId.value ? await updateCategory(currentId.value, data) : await createCategory(data)
  } else {
    const data = { tagName: form.name, status: form.status }
    currentId.value ? await updateTag(currentId.value, data) : await createTag(data)
  }
  dialogVisible.value = false
  await loadData()
}

async function remove(id: number) {
  props.type === 'category' ? await deleteCategory(id) : await deleteTag(id)
  await loadData()
}

onMounted(loadData)
</script>
