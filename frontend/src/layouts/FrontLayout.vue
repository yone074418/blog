<template>
  <div class="front-shell">
    <header class="front-header">
      <RouterLink class="front-logo" to="/">
        <span class="logo-mark">N</span>
        <strong>Notes</strong>
      </RouterLink>

      <nav>
        <RouterLink to="/">首页</RouterLink>
        <RouterLink v-if="authStore.isLoggedIn" to="/profile">个人中心</RouterLink>
        <RouterLink v-if="authStore.isLoggedIn" to="/profile/articles">我的文章</RouterLink>
        <RouterLink v-if="authStore.isAdmin" to="/admin/dashboard">后台</RouterLink>
      </nav>

      <div class="front-actions">
        <el-button class="write-entry" type="primary" @click="router.push(authStore.isLoggedIn ? '/write' : '/login')">
          写文章
        </el-button>
        <el-button v-if="!authStore.isLoggedIn" plain round @click="router.push('/login')">
          登录
        </el-button>
        <el-dropdown v-else>
          <button class="user-chip">
            {{ authStore.user?.nickname || authStore.user?.username }}
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/profile')">个人资料</el-dropdown-item>
              <el-dropdown-item @click="router.push('/profile/articles')">我的文章</el-dropdown-item>
              <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <RouterView />
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

function logout() {
  authStore.logout()
  router.push('/')
}
</script>
