import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { fetchCurrentUserApi, loginApi, type LoginPayload, type UserInfo } from '@/api/auth'

const TOKEN_KEY = 'blog_token'
const USER_KEY = 'blog_user'

function readStoredUser(): UserInfo | null {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) return null

  try {
    return JSON.parse(raw) as UserInfo
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref<UserInfo | null>(readStoredUser())

  const roles = computed(() => user.value?.roles || [])
  const isLoggedIn = computed(() => Boolean(token.value))
  const isAdmin = computed(() => roles.value.includes('admin') || roles.value.includes('super_admin'))
  const isSuperAdmin = computed(() => roles.value.includes('super_admin'))

  function persist(nextToken: string, nextUser: UserInfo) {
    token.value = nextToken
    user.value = nextUser
    localStorage.setItem(TOKEN_KEY, nextToken)
    localStorage.setItem(USER_KEY, JSON.stringify(nextUser))
  }

  async function login(payload: LoginPayload) {
    const response = await loginApi(payload)
    persist(response.token, response.user)
    return response.user
  }

  async function fetchCurrentUser() {
    if (!token.value) return null

    const response = await fetchCurrentUserApi()
    user.value = response
    localStorage.setItem(USER_KEY, JSON.stringify(response))
    return response
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return {
    token,
    user,
    roles,
    isLoggedIn,
    isAdmin,
    isSuperAdmin,
    login,
    fetchCurrentUser,
    logout
  }
})
