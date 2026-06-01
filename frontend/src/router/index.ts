import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

import AdminLayout from '@/layouts/AdminLayout.vue'
import FrontLayout from '@/layouts/FrontLayout.vue'
import { useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { guestOnly: true, title: '登录注册' }
  },
  {
    path: '/',
    component: FrontLayout,
    children: [
      { path: '', name: 'home', component: () => import('@/views/HomeView.vue'), meta: { title: '首页' } },
      { path: 'articles/:id', name: 'article-detail', component: () => import('@/views/ArticleDetailView.vue'), meta: { title: '文章详情' } },
      { path: 'write', name: 'write', component: () => import('@/views/WriteArticleView.vue'), meta: { title: '写文章', requiresAuth: true } },
      { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue'), meta: { title: '个人中心', requiresAuth: true } },
      { path: 'profile/articles', name: 'my-articles', component: () => import('@/views/MyArticlesView.vue'), meta: { title: '我的文章', requiresAuth: true } },
      { path: 'profile/drafts', name: 'my-drafts', component: () => import('@/views/MyDraftsView.vue'), meta: { title: '我的草稿', requiresAuth: true } },
      { path: 'profile/favorites', name: 'my-favorites', component: () => import('@/views/MyFavoritesView.vue'), meta: { title: '我的收藏', requiresAuth: true } }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('@/views/admin/DashboardView.vue'), meta: { title: '后台首页', requiresAuth: true, requiresAdmin: true } },
      { path: 'users', name: 'admin-users', component: () => import('@/views/admin/UsersView.vue'), meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true } },
      { path: 'articles', name: 'admin-articles', component: () => import('@/views/admin/ArticlesView.vue'), meta: { title: '文章管理', requiresAuth: true, requiresAdmin: true } },
      { path: 'comments', name: 'admin-comments', component: () => import('@/views/admin/CommentsView.vue'), meta: { title: '评论管理', requiresAuth: true, requiresAdmin: true } },
      { path: 'categories', name: 'admin-categories', component: () => import('@/views/admin/CategoriesView.vue'), meta: { title: '分类管理', requiresAuth: true, requiresAdmin: true } },
      { path: 'tags', name: 'admin-tags', component: () => import('@/views/admin/TagsView.vue'), meta: { title: '标签管理', requiresAuth: true, requiresAdmin: true } },
      { path: 'roles', name: 'admin-roles', component: () => import('@/views/admin/RolesView.vue'), meta: { title: '角色权限管理', requiresAuth: true, requiresAdmin: true, requiresSuperAdmin: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()

  if (authStore.token && !authStore.user) {
    await authStore.fetchCurrentUser().catch(() => authStore.logout())
  }

  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return '/'
  }

  if (to.meta.requiresSuperAdmin && !authStore.isSuperAdmin) {
    return '/admin/dashboard'
  }

  if (to.meta.guestOnly && authStore.isLoggedIn) {
    return authStore.isAdmin ? '/admin/dashboard' : '/'
  }

  return true
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '博客'} - 多用户技术博客`
})

export default router
