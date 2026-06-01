<template>
  <main class="admin-page">
    <section class="admin-panel">
      <div class="toolbar">
        <el-input v-model="query.username" clearable placeholder="用户名" />
        <el-input v-model="query.nickname" clearable placeholder="昵称" />
        <el-select v-model="query.status" clearable placeholder="状态">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadData">筛选</el-button>
      </div>
      <el-table :data="page.records" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column label="角色">
          <template #default="{ row }">
            <el-tag v-for="role in row.roles || []" :key="role" size="small">{{ role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button text @click="toggleStatus(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-button v-if="authStore.isSuperAdmin" text @click="openRoleDialog(row)">角色</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination layout="prev, pager, next" :total="page.total" :page-size="query.pageSize" @current-change="changePage" />
    </section>

    <el-dialog v-model="roleDialogVisible" title="修改用户角色" width="420px">
      <el-checkbox-group v-model="selectedRoleIds">
        <el-checkbox v-for="role in roles" :key="role.id" :value="role.id">{{ role.roleName || role.roleKey }}</el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRoles">保存</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { listRoles, type Role } from '@/api/admin'
import type { PageResult } from '@/api/request'
import { listAdminUsers, updateAdminUserRoles, updateAdminUserStatus, type AdminUser } from '@/api/user'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const roles = ref<Role[]>([])
const currentUserId = ref<number>()
const roleDialogVisible = ref(false)
const selectedRoleIds = ref<number[]>([])
const query = reactive({ pageNum: 1, pageSize: 10, username: '', nickname: '', status: undefined as number | undefined })
const page = ref<PageResult<AdminUser>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 })

async function loadData() {
  loading.value = true
  try {
    page.value = await listAdminUsers(query)
  } finally {
    loading.value = false
  }
}

function changePage(value: number) {
  query.pageNum = value
  loadData()
}

async function toggleStatus(row: AdminUser) {
  await updateAdminUserStatus(row.id, row.status === 1 ? 0 : 1)
  await loadData()
}

async function openRoleDialog(row: AdminUser) {
  currentUserId.value = row.id
  if (!roles.value.length) roles.value = await listRoles()
  selectedRoleIds.value = roles.value.filter((role) => row.roles?.includes(role.roleKey || '')).map((role) => role.id)
  roleDialogVisible.value = true
}

async function saveRoles() {
  if (!currentUserId.value) return
  await updateAdminUserRoles(currentUserId.value, selectedRoleIds.value)
  ElMessage.success('角色已更新')
  roleDialogVisible.value = false
  await loadData()
}

onMounted(loadData)
</script>
