<template>
  <main class="page write-page">
    <section class="write-header">
      <div>
        <span class="eyebrow">WRITE</span>
        <h1>写文章</h1>
      </div>
      <div>
        <el-button @click="showPreview = !showPreview">{{ showPreview ? '继续编辑' : '预览' }}</el-button>
        <el-button @click="save(false)">保存草稿</el-button>
        <el-button type="primary" @click="save(true)">发布</el-button>
      </div>
    </section>

    <section class="write-form">
      <el-input v-model="form.title" class="title-input" placeholder="输入文章标题" />
      <el-input v-model="form.summary" type="textarea" :rows="2" placeholder="摘要，便于读者快速了解内容" />
      <div class="write-taxonomy">
        <el-select v-model="form.categoryId" placeholder="选择分类">
          <el-option v-for="item in categories" :key="item.id" :label="item.categoryName" :value="item.id" />
        </el-select>
        <el-select v-model="form.tagIds" multiple collapse-tags placeholder="选择标签">
          <el-option v-for="item in tags" :key="item.id" :label="item.tagName" :value="item.id" />
        </el-select>
      </div>
      <MarkdownViewer v-if="showPreview" :content="form.content" />
      <MarkdownEditor v-else v-model="form.content" />
    </section>
  </main>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { publishArticle, saveDraft } from '@/api/article'
import { listCategories, type Category } from '@/api/category'
import { listTags, type Tag } from '@/api/tag'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import MarkdownViewer from '@/components/MarkdownViewer.vue'

const router = useRouter()
const showPreview = ref(false)
const categories = ref<Category[]>([])
const tags = ref<Tag[]>([])
const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  categoryId: undefined as number | undefined,
  tagIds: [] as number[]
})

async function save(shouldPublish: boolean) {
  const saved = await saveDraft(form)
  if (shouldPublish) {
    await publishArticle(saved.id)
    ElMessage.success('发布成功')
    router.push(`/articles/${saved.id}`)
  } else {
    ElMessage.success('草稿已保存')
  }
}

onMounted(async () => {
  await Promise.all([
    listCategories().then((value) => (categories.value = value)),
    listTags().then((value) => (tags.value = value))
  ])
})
</script>
