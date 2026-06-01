<template>
  <main class="placeholder-page">
    <section>
      <p class="eyebrow">Blog Frontend</p>
      <h1>{{ pageTitle }}</h1>
      <p>登录注册页已接入，后续页面会继续沿用同一套前端工程结构扩展。</p>
      <RouterLink to="/login">返回登录页</RouterLink>
    </section>
  </main>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const pageTitle = computed(() => route.meta.title || '页面开发中')
</script>
