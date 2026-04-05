<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
    <div class="bg-white rounded-2xl shadow-xl w-full max-w-md p-8">
      <div class="text-center mb-8">
        <div class="text-5xl mb-3">📄</div>
        <h1 class="text-2xl font-bold text-gray-800">简历生成系统</h1>
        <p class="text-gray-500 mt-2">五分钟打造你的专业简历</p>
      </div>

      <div class="flex bg-gray-100 rounded-lg p-1 mb-6">
        <button @click="mode = 'login'" :class="mode === 'login' ? 'bg-white shadow text-blue-600' : 'text-gray-500'"
                class="flex-1 py-2 text-sm font-medium rounded-md transition-all">
          登录
        </button>
        <button @click="mode = 'register'" :class="mode === 'register' ? 'bg-white shadow text-blue-600' : 'text-gray-500'"
                class="flex-1 py-2 text-sm font-medium rounded-md transition-all">
          注册
        </button>
      </div>

      <form @submit.prevent="handleSubmit" class="space-y-4">
        <div v-if="mode === 'register'">
          <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
          <input v-model="form.username" type="text" required minlength="3"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                 placeholder="至少3个字符">
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">邮箱</label>
          <input v-model="form.email" type="email"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                 placeholder="选填">
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
          <input v-model="form.password" type="password" required minlength="6"
                 class="w-full px-4 py-2.5 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent outline-none transition-all"
                 placeholder="至少6个字符">
        </div>

        <div v-if="error" class="text-red-500 text-sm bg-red-50 p-3 rounded-lg">
          {{ error }}
        </div>

        <button type="submit" :disabled="loading"
                class="w-full bg-blue-600 hover:bg-blue-700 text-white font-medium py-2.5 rounded-lg transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
          {{ loading ? '处理中...' : (mode === 'login' ? '登录' : '注册') }}
        </button>
      </form>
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
const form = ref({ username: '', email: '', password: '' })

async function handleSubmit() {
  loading.value = true
  error.value = ''
  try {
    if (mode.value === 'register') {
      await userStore.register(form.value)
    } else {
      // 登录时将 email 作为 username 发送
      await userStore.login({
        username: form.value.email || form.value.username,
        password: form.value.password
      })
    }
    router.push('/dashboard')
  } catch (e) {
    error.value = e.response?.data?.error || '操作失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
