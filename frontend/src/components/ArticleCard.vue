<template>
  <article class="article-card" @click="router.push(`/articles/${article.id}`)">
    <div class="article-card__main">
      <div class="article-card__meta">
        <span>{{ article.authorNickname || '匿名作者' }}</span>
        <span v-if="article.category">{{ article.category.categoryName }}</span>
        <span>{{ article.publishTime || article.updateTime || article.createTime || '未发布' }}</span>
      </div>
      <h3>{{ article.title || '未命名文章' }}</h3>
      <p>{{ article.summary || '作者还没有填写摘要，点进去看看正文内容。' }}</p>
      <div class="article-card__tags">
        <el-tag v-for="tag in article.tags || []" :key="tag.id" size="small" effect="plain">
          {{ tag.tagName }}
        </el-tag>
      </div>
    </div>
    <div class="article-card__stats">
      <span>浏览 {{ article.viewCount || 0 }}</span>
      <span>点赞 {{ article.likeCount || 0 }}</span>
      <span>收藏 {{ article.favoriteCount || 0 }}</span>
      <span>评论 {{ article.commentCount || 0 }}</span>
    </div>
  </article>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

import type { ArticleSummary } from '@/api/article'

defineProps<{
  article: ArticleSummary
}>()

const router = useRouter()
</script>
