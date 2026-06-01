<template>
  <main class="page detail-page">
    <el-skeleton v-if="loading" :rows="8" animated />
    <template v-else-if="article">
      <article class="article-detail">
        <div class="article-detail__meta">
          <span>{{ article.authorNickname || '匿名作者' }}</span>
          <span>{{ article.category?.categoryName || '未分类' }}</span>
          <span>{{ article.publishTime || article.updateTime }}</span>
        </div>
        <h1>{{ article.title }}</h1>
        <p class="summary">{{ article.summary }}</p>
        <div class="article-detail__tags">
          <el-tag v-for="tag in article.tags || []" :key="tag.id" effect="plain">{{ tag.tagName }}</el-tag>
        </div>
        <div class="detail-actions">
          <el-button :type="article.liked ? 'primary' : 'default'" @click="toggleLike">
            点赞 {{ article.likeCount || 0 }}
          </el-button>
          <el-button :type="article.favorited ? 'warning' : 'default'" @click="toggleFavorite">
            收藏 {{ article.favoriteCount || 0 }}
          </el-button>
        </div>
        <MarkdownViewer :content="article.content" />
      </article>

      <section class="comment-panel">
        <h2>评论</h2>
        <div v-if="authStore.isLoggedIn" class="comment-editor">
          <el-input v-model="commentText" type="textarea" :rows="3" placeholder="写下你的想法" />
          <el-button type="primary" @click="submitComment">发表评论</el-button>
        </div>
        <el-alert v-else title="登录后可以发表评论" type="info" :closable="false" />
        <el-empty v-if="!comments.records.length" description="暂无评论" />
        <div v-for="comment in comments.records" :key="comment.id" class="comment-item">
          <div>
            <strong>{{ comment.userNickname || '匿名用户' }}</strong>
            <span>{{ comment.createTime }}</span>
          </div>
          <p>{{ comment.content }}</p>
          <el-button v-if="canDeleteComment(comment.userId)" text type="danger" @click="removeComment(comment.id)">
            删除
          </el-button>
        </div>
      </section>
    </template>
  </main>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getArticleDetail, type ArticleDetail } from '@/api/article'
import { createComment, deleteComment, listArticleComments, type Comment } from '@/api/comment'
import { favoriteArticle, likeArticle, unfavoriteArticle, unlikeArticle } from '@/api/interaction'
import type { PageResult } from '@/api/request'
import MarkdownViewer from '@/components/MarkdownViewer.vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const article = ref<ArticleDetail>()
const commentText = ref('')
const comments = ref<PageResult<Comment>>({ records: [], total: 0, pageNum: 1, pageSize: 10, pages: 0 })

const articleId = Number(route.params.id)

async function loadArticle() {
  loading.value = true
  try {
    article.value = await getArticleDetail(articleId)
  } finally {
    loading.value = false
  }
}

async function loadComments() {
  comments.value = await listArticleComments(articleId, { pageNum: 1, pageSize: 20 })
}

function requireLogin() {
  if (!authStore.isLoggedIn) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function toggleLike() {
  if (!article.value || !requireLogin()) return
  if (article.value.liked) {
    await unlikeArticle(articleId)
  } else {
    await likeArticle(articleId)
  }
  await loadArticle()
}

async function toggleFavorite() {
  if (!article.value || !requireLogin()) return
  if (article.value.favorited) {
    await unfavoriteArticle(articleId)
  } else {
    await favoriteArticle(articleId)
  }
  await loadArticle()
}

async function submitComment() {
  if (!requireLogin()) return
  if (!commentText.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  await createComment(articleId, commentText.value)
  commentText.value = ''
  await loadComments()
}

function canDeleteComment(userId?: number) {
  return authStore.isAdmin || userId === authStore.user?.id
}

async function removeComment(id: number) {
  await deleteComment(id)
  await loadComments()
}

onMounted(async () => {
  await Promise.all([loadArticle(), loadComments()])
})
</script>
