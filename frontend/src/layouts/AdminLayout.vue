<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <RouterLink class="admin-logo" to="/admin/dashboard">Blog Admin</RouterLink>
      <el-menu :default-active="route.path" router>
        <el-menu-item index="/admin/dashboard">后台首页</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/articles">文章管理</el-menu-item>
        <el-menu-item index="/admin/comments">评论管理</el-menu-item>
        <el-menu-item index="/admin/categories">分类管理</el-menu-item>
        <el-menu-item index="/admin/tags">标签管理</el-menu-item>
        <el-menu-item v-if="authStore.isSuperAdmin" index="/admin/roles">角色权限</el-menu-item>
      </el-menu>
    </aside>
    <section class="admin-main">
      <header class="admin-topbar">
        <div>
          <p>后台管理</p>
          <h1>{{ route.meta.title || '控制台' }}</h1>
        </div>
        <div class="admin-topbar__actions">
          <el-button text @click="router.push('/')">返回前台</el-button>
          <el-button type="primary" plain @click="logout">退出</el-button>
        </div>
      </header>
      <RouterView />
    </section>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

function logout() {
  authStore.logout()
  router.push('/login')
}
</script>
