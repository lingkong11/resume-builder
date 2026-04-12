<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-xl w-full max-w-md p-8">

      <!-- Logo区 -->
      <div class="text-center mb-8">
        <div class="text-5xl mb-3">📋</div>
        <h1 class="text-2xl font-bold text-gray-800">简历助手</h1>
        <p class="text-gray-400 text-sm mt-1">智能简历优化 · 面试问题预测 · 职场竞争力提升</p>
      </div>

      <!-- Tab切换 -->
      <div class="flex mb-6 bg-gray-100 rounded-lg p-1">
        <button @click="mode = 'login'"
                :class="['flex-1 py-2 text-sm font-medium rounded-md transition-all',
                  mode === 'login' ? 'bg-white shadow text-blue-600' : 'text-gray-500 hover:text-gray-700']">
          登录
        </button>
        <button @click="mode = 'register'"
                :class="['flex-1 py-2 text-sm font-medium rounded-md transition-all',
                  mode === 'register' ? 'bg-white shadow text-blue-600' : 'text-gray-500 hover:text-gray-700']">
          注册
        </button>
      </div>

      <!-- 登录表单 -->
      <div v-if="mode === 'login'" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="loginForm.username" type="text" placeholder="请输入用户名"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="loginForm.password" type="password" placeholder="请输入密码"
                 @keyup.enter="handleLogin"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <button @click="handleLogin" :disabled="loading"
                class="w-full py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 text-sm font-medium">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </div>

      <!-- 注册表单 -->
      <div v-else class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="registerForm.username" type="text" placeholder="设置用户名"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
          <input v-model="registerForm.email" type="email" placeholder="填写邮箱（可选）"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="registerForm.password" type="password" placeholder="设置密码（至少6位）"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg outline-none focus:ring-2 focus:ring-blue-500">
        </div>
        <button @click="handleRegister" :disabled="loading"
                class="w-full py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 text-sm font-medium">
          {{ loading ? '注册中...' : '注册' }}
        </button>
      </div>

      <!-- 错误提示 -->
      <div v-if="error" class="mt-3 p-3 bg-red-50 rounded-lg">
        <p class="text-sm text-red-600">{{ error }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores'

const router = useRouter()
const userStore = useUserStore()

const mode = ref('login')
const loading = ref(false)
const error = ref('')

const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', email: '', password: '' })

async function handleLogin() {
  if (!loginForm.value.username || !loginForm.value.password) {
    error.value = '请填写用户名和密码'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await userStore.login(loginForm.value)
    router.push('/dashboard')
  } catch (e) {
    error.value = e.response?.data?.error || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  if (!registerForm.value.username || !registerForm.value.password) {
    error.value = '请填写用户名和密码'
    return
  }
  if (registerForm.value.password.length < 6) {
    error.value = '密码至少6位'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await userStore.register(registerForm.value)
    router.push('/dashboard')
  } catch (e) {
    error.value = e.response?.data?.error || '注册失败，用户名可能已存在'
  } finally {
    loading.value = false
  }
}
</script>
