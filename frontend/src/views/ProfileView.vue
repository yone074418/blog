<template>
  <main class="page profile-page">
    <aside class="profile-menu">
      <RouterLink to="/profile">个人资料</RouterLink>
      <RouterLink to="/profile/articles">我的文章</RouterLink>
      <RouterLink to="/profile/drafts">我的草稿</RouterLink>
      <RouterLink to="/profile/favorites">我的收藏</RouterLink>
    </aside>
    <section class="profile-card">
      <h1>个人中心</h1>
      <el-form label-position="top" :model="form">
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="头像地址"><el-input v-model="form.avatar" /></el-form-item>
        <el-button type="primary" @click="saveProfile">保存资料</el-button>
      </el-form>
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'

import { updateProfile } from '@/api/user'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const form = reactive({ nickname: '', email: '', avatar: '' })

async function saveProfile() {
  const user = await updateProfile(form)
  await authStore.fetchCurrentUser()
  ElMessage.success(`已保存 ${user.nickname || user.username} 的资料`)
}

onMounted(() => {
  form.nickname = authStore.user?.nickname || ''
  form.email = authStore.user?.email || ''
  form.avatar = authStore.user?.avatar || ''
})
</script>
