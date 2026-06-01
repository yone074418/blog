<template>
  <main class="home-minimal">
    <section class="minimal-hero">
      <div>
        <p class="minimal-kicker">NOTES</p>
        <h1>安静地阅读，认真地写作。</h1>
        <p class="minimal-intro">
          这里保留真实文章、真实分类和真实标签。没有内容时，页面会保持空白和清爽。
        </p>
      </div>
      <div class="minimal-search">
        <el-input
          v-model="query.keyword"
          clearable
          placeholder="搜索文章"
          @keyup.enter="loadArticles"
        />
        <el-button type="primary" @click="loadArticles">搜索</el-button>
      </div>
    </section>

    <section class="minimal-layout">
      <aside class="minimal-sidebar">
        <section>
          <h2>分类</h2>
          <button
            v-for="channel in channels"
            :key="channel.key"
            :class="{ active: activeChannel === channel.key }"
            @click="selectChannel(channel)"
          >
            {{ channel.label }}
          </button>
        </section>

        <section v-if="displayTags.length">
          <h2>标签</h2>
          <div class="minimal-tags">
            <button
              v-for="tag in displayTags"
              :key="tag.id"
              :class="{ active: query.tagId === tag.id }"
              @click="filterByTag(tag.id)"
            >
              # {{ tag.tagName }}
            </button>
          </div>
        </section>
      </aside>

      <section class="minimal-feed">
        <div class="feed-head">
          <span>{{ page.total }} 篇文章</span>
          <button v-if="query.keyword || query.categoryId || query.tagId" @click="resetFilters">清除筛选</button>
        </div>

        <el-skeleton v-if="loading" :rows="8" animated />
        <template v-else>
          <article
            v-for="article in feedArticles"
            :key="article.id || article.title"
            class="minimal-article"
            @click="goArticle(article)"
          >
            <div class="article-date">
              <strong>{{ formatDay(article.publishTime || article.updateTime) }}</strong>
              <span>{{ formatMonth(article.publishTime || article.updateTime) }}</span>
            </div>
            <div class="article-main">
              <div class="article-meta">
                <span>{{ article.authorNickname || '匿名作者' }}</span>
                <span>{{ article.category?.categoryName || '未分类' }}</span>
              </div>
              <h2>{{ article.title }}</h2>
              <p>{{ article.summary || '这篇文章暂时没有摘要。' }}</p>
              <div class="article-foot">
                <span>浏览 {{ article.viewCount || 0 }}</span>
                <span>点赞 {{ article.likeCount || 0 }}</span>
                <span>收藏 {{ article.favoriteCount || 0 }}</span>
                <span>评论 {{ article.commentCount || 0 }}</span>
              </div>
            </div>
          </article>

          <el-empty v-if="!feedArticles.length" description="暂无文章" />

          <el-pagination
            v-if="page.total > query.pageSize"
            background
            layout="prev, pager, next"
            :current-page="query.pageNum"
            :page-size="query.pageSize"
            :total="page.total"
            @current-change="changePage"
          />
        </template>
      </section>
    </section>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { listPublicArticles, type ArticleSummary } from '@/api/article'
import { listCategories, type Category } from '@/api/category'
import type { PageResult } from '@/api/request'
import { listTags, type Tag } from '@/api/tag'

interface Channel {
  key: string
  label: string
  categoryId?: number
}

const router = useRouter()
const loading = ref(false)
const activeChannel = ref('all')
const categories = ref<Category[]>([])
const tags = ref<Tag[]>([])
const query = reactive({
  pageNum: 1,
  pageSize: 8,
  keyword: '',
  categoryId: undefined as number | undefined,
  tagId: undefined as number | undefined
})
const page = ref<PageResult<ArticleSummary>>({ records: [], total: 0, pageNum: 1, pageSize: 8, pages: 0 })

const channels = computed<Channel[]>(() => {
  const categoryChannels = categories.value.slice(0, 8).map((item) => ({
    key: `category-${item.id}`,
    label: item.categoryName,
    categoryId: item.id
  }))
  return [{ key: 'all', label: '全部' }, ...categoryChannels]
})
const feedArticles = computed(() => page.value.records)
const displayTags = computed<Tag[]>(() => tags.value.slice(0, 12))

async function loadArticles() {
  loading.value = true
  try {
    page.value = await listPublicArticles(query)
  } finally {
    loading.value = false
  }
}

function selectChannel(channel: Channel) {
  activeChannel.value = channel.key
  query.categoryId = channel.categoryId
  query.tagId = undefined
  query.pageNum = 1
  loadArticles()
}

function filterByTag(tagId: number) {
  query.tagId = query.tagId === tagId ? undefined : tagId
  query.pageNum = 1
  loadArticles()
}

function resetFilters() {
  activeChannel.value = 'all'
  query.keyword = ''
  query.categoryId = undefined
  query.tagId = undefined
  query.pageNum = 1
  loadArticles()
}

function changePage(value: number) {
  query.pageNum = value
  loadArticles()
}

function goArticle(article: ArticleSummary) {
  if (article.id) {
    router.push(`/articles/${article.id}`)
  }
}

function formatDay(value?: string) {
  if (!value) return '--'
  const date = new Date(value.replace(/-/g, '/'))
  return Number.isNaN(date.getTime()) ? '--' : String(date.getDate()).padStart(2, '0')
}

function formatMonth(value?: string) {
  if (!value) return ''
  const date = new Date(value.replace(/-/g, '/'))
  return Number.isNaN(date.getTime())
    ? ''
    : date.toLocaleString('en-US', { month: 'short' }).toUpperCase()
}

onMounted(async () => {
  await Promise.all([
    loadArticles(),
    listCategories().then((value) => (categories.value = value)),
    listTags().then((value) => (tags.value = value))
  ])
})
</script>
