<template>
  <main class="login-page matrix-login">
    <section class="matrix-hero" @pointermove="handlePointerMove">
      <div class="matrix-grid"></div>
      <div class="matrix-glow"></div>

      <div class="matrix-copy">
        <p class="matrix-kicker">TECH BLOG SYSTEM</p>
        <div
          ref="binaryTitleRef"
          class="binary-title"
          aria-label="Code Notes"
          @pointermove="handleBinaryMove"
          @pointerleave="resetBinaryBits"
        >
          <span
            v-for="bit in bits"
            :key="bit.id"
            class="binary-bit"
            :style="{
              left: `${bit.x}px`,
              top: `${bit.y}px`,
              transform: `translate(${bit.dx}px, ${bit.dy}px)`,
              opacity: bit.opacity
            }"
          >
            {{ bit.value }}
          </span>
        </div>
        <p class="matrix-subtitle">
          写文章、存草稿、读想法。这里是属于技术内容的安静入口。
        </p>
      </div>

      <div class="matrix-hints">
        <span>Hover letters</span>
        <span>Private workspace</span>
      </div>
    </section>

    <section class="matrix-auth-panel">
      <div class="matrix-auth-card">
        <div class="auth-card-head">
          <span class="matrix-badge">N</span>
          <div>
            <p>{{ activeTab === 'login' ? '欢迎回来' : '创建账号' }}</p>
            <h2>{{ activeTab === 'login' ? '登录到 Notes' : '加入 Notes' }}</h2>
          </div>
        </div>

        <el-tabs v-model="activeTab" stretch class="auth-tabs matrix-tabs">
          <el-tab-pane label="登录" name="login">
            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="loginRules"
              label-position="top"
              size="large"
              @submit.prevent
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model.trim="loginForm.username" placeholder="请输入用户名" autocomplete="username" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  autocomplete="current-password"
                  show-password
                  @keyup.enter="submitLogin"
                />
              </el-form-item>
              <el-button class="submit-button matrix-submit" type="primary" :loading="submitting" @click="submitLogin">
                登录
              </el-button>
            </el-form>

            <div class="quick-fill matrix-quick-fill">
              <span>测试账号</span>
              <el-button
                v-for="account in demoAccounts"
                :key="account.username"
                size="small"
                plain
                @click="fillAccount(account.username)"
              >
                {{ account.label }}
              </el-button>
            </div>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form
              ref="registerFormRef"
              :model="registerForm"
              :rules="registerRules"
              label-position="top"
              size="large"
              @submit.prevent
            >
              <el-form-item label="用户名" prop="username">
                <el-input v-model.trim="registerForm.username" placeholder="3 到 50 个字符" autocomplete="username" />
              </el-form-item>
              <el-form-item label="昵称" prop="nickname">
                <el-input v-model.trim="registerForm.nickname" placeholder="希望大家怎么称呼你" />
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model.trim="registerForm.email" placeholder="name@example.com" autocomplete="email" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input
                  v-model="registerForm.password"
                  type="password"
                  placeholder="至少 6 位"
                  autocomplete="new-password"
                  show-password
                  @keyup.enter="submitRegister"
                />
              </el-form-item>
              <el-button class="submit-button matrix-submit" type="primary" :loading="submitting" @click="submitRegister">
                注册
              </el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { registerApi } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeTab = ref<'login' | 'register'>('login')
const submitting = ref(false)
const loginFormRef = ref<FormInstance>()
const registerFormRef = ref<FormInstance>()
const binaryTitleRef = ref<HTMLElement>()
const bits = ref<Array<{ id: number; value: string; x: number; y: number; dx: number; dy: number; opacity: number }>>([])

const loginForm = reactive({
  username: '',
  password: ''
})

const registerForm = reactive({
  username: '',
  nickname: '',
  email: '',
  password: ''
})

const demoAccounts = [
  { label: 'user01', username: 'user01' },
  { label: 'admin01', username: 'admin01' },
  { label: 'root', username: 'root' }
]

const loginRules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度需要在 3 到 50 个字符之间', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度需要在 6 到 50 个字符之间', trigger: 'blur' }
  ]
}

function handlePointerMove(event: PointerEvent) {
  const target = event.currentTarget
  if (!(target instanceof HTMLElement)) return
  const rect = target.getBoundingClientRect()
  target.style.setProperty('--mx', `${event.clientX - rect.left}px`)
  target.style.setProperty('--my', `${event.clientY - rect.top}px`)
}

function buildBinaryTitle() {
  const container = binaryTitleRef.value
  if (!container) return

  const width = Math.max(320, Math.floor(container.clientWidth))
  const height = Math.max(150, Math.floor(container.clientHeight))
  const canvas = document.createElement('canvas')
  const scale = window.devicePixelRatio || 1
  canvas.width = width * scale
  canvas.height = height * scale

  const context = canvas.getContext('2d', { willReadFrequently: true })
  if (!context) return

  context.scale(scale, scale)
  context.clearRect(0, 0, width, height)
  context.fillStyle = '#ffffff'
  context.textAlign = 'center'
  context.textBaseline = 'middle'
  context.font = `900 ${Math.min(width / 5.6, 104)}px "Courier New", Consolas, monospace`
  context.fillText('CODE NOTES', width / 2, height / 2 + 4)

  const image = context.getImageData(0, 0, width * scale, height * scale).data
  const step = width < 520 ? 8 : 7
  const nextBits: typeof bits.value = []
  let id = 0

  for (let y = 0; y < height; y += step) {
    for (let x = 0; x < width; x += step) {
      const alphaIndex = ((Math.floor(y * scale) * canvas.width) + Math.floor(x * scale)) * 4 + 3
      if (image[alphaIndex] > 40) {
        nextBits.push({
          id: id++,
          value: Math.random() > 0.5 ? '1' : '0',
          x,
          y,
          dx: 0,
          dy: 0,
          opacity: 0.9
        })
      }
    }
  }

  bits.value = nextBits
}

function handleBinaryMove(event: PointerEvent) {
  const container = binaryTitleRef.value
  if (!container) return

  const rect = container.getBoundingClientRect()
  const pointerX = event.clientX - rect.left
  const pointerY = event.clientY - rect.top
  const radius = 78

  bits.value = bits.value.map((bit) => {
    const bitX = bit.x + 3
    const bitY = bit.y + 5
    const distanceX = bitX - pointerX
    const distanceY = bitY - pointerY
    const distance = Math.hypot(distanceX, distanceY)

    if (distance > radius) {
      return { ...bit, dx: 0, dy: 0, opacity: 0.86 }
    }

    const force = (radius - distance) / radius
    const angle = Math.atan2(distanceY, distanceX)
    const drift = 46 * force

    return {
      ...bit,
      dx: Math.cos(angle) * drift,
      dy: Math.sin(angle) * drift,
      opacity: Math.max(0.15, 0.9 - force * 0.55)
    }
  })
}

function resetBinaryBits() {
  bits.value = bits.value.map((bit) => ({ ...bit, dx: 0, dy: 0, opacity: 0.9 }))
}

function fillAccount(username: string) {
  loginForm.username = username
  loginForm.password = '12345678'
}

function resolveLoginTarget() {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  if (redirect && redirect !== '/login') return redirect
  return authStore.isAdmin ? '/admin/dashboard' : '/'
}

async function submitLogin() {
  const valid = await loginFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await authStore.login(loginForm)
    ElMessage.success('登录成功')
    router.replace(resolveLoginTarget())
  } finally {
    submitting.value = false
  }
}

async function submitRegister() {
  const valid = await registerFormRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    await registerApi(registerForm)
    ElMessage.success('注册成功，请登录')
    loginForm.username = registerForm.username
    loginForm.password = registerForm.password
    activeTab.value = 'login'
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await nextTick()
  buildBinaryTitle()
  window.addEventListener('resize', buildBinaryTitle)
})

onUnmounted(() => {
  window.removeEventListener('resize', buildBinaryTitle)
})
</script>
