<template>
  <main class="admin-page">
    <section class="admin-panel">
      <el-alert v-if="!authStore.isSuperAdmin" type="warning" title="只有超级管理员可以修改权限" :closable="false" />
      <el-table :data="roles">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="roleName" label="角色" />
        <el-table-column prop="roleKey" label="标识" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button text :disabled="!authStore.isSuperAdmin" @click="openDialog(row)">权限</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="角色权限" width="560px">
      <el-checkbox-group v-model="selectedPermissionIds" class="permission-list">
        <el-checkbox v-for="permission in permissions" :key="permission.id" :value="permission.id">
          {{ permission.permissionName || permission.permissionKey || permission.permissionCode }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { listPermissions, listRoles, updateRolePermissions, type Permission, type Role } from '@/api/admin'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const roles = ref<Role[]>([])
const permissions = ref<Permission[]>([])
const currentRoleId = ref<number>()
const selectedPermissionIds = ref<number[]>([])
const dialogVisible = ref(false)

function openDialog(role: Role) {
  currentRoleId.value = role.id
  selectedPermissionIds.value = (role.permissions || []).map((item) => item.id)
  dialogVisible.value = true
}

async function save() {
  if (!currentRoleId.value) return
  await updateRolePermissions(currentRoleId.value, selectedPermissionIds.value)
  ElMessage.success('权限已更新')
  dialogVisible.value = false
  roles.value = await listRoles()
}

onMounted(async () => {
  ;[roles.value, permissions.value] = await Promise.all([listRoles(), listPermissions()])
})
</script>
