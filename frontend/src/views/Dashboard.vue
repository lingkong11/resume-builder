<template>
  <div class="min-h-screen bg-gray-50">
    <!-- Header -->
    <header class="bg-white shadow-sm no-print">
      <div class="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center space-x-3">
          <span class="text-2xl">📄</span>
          <h1 class="text-xl font-bold text-gray-800">简历生成系统</h1>
        </div>
        <div class="flex items-center space-x-4">
          <span class="text-gray-600">{{ userStore.username }}</span>
          <button @click="handleLogout" class="text-sm text-gray-500 hover:text-red-500 transition-colors">退出</button>
        </div>
      </div>
    </header>

    <!-- Main Content -->
    <main class="max-w-7xl mx-auto px-4 py-8">
      <!-- Action Bar -->
      <div class="flex items-center justify-between mb-8">
        <div>
          <h2 class="text-2xl font-bold text-gray-800">我的简历</h2>
          <p class="text-gray-500 mt-1">管理和编辑你的所有简历</p>
        </div>
        <div class="flex space-x-3">
          <button @click="showAiGenerate = true"
                  class="px-4 py-2 bg-gradient-to-r from-purple-500 to-indigo-600 text-white rounded-lg hover:from-purple-600 hover:to-indigo-700 transition-all text-sm font-medium flex items-center space-x-2">
            <span>🤖</span><span>AI 生成</span>
          </button>
          <button @click="createNewResume"
                  class="px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors text-sm font-medium flex items-center space-x-2">
            <span>+</span><span>新建简历</span>
          </button>
        </div>
      </div>

      <!-- Resume List -->
      <div v-if="loading" class="text-center py-12 text-gray-400">加载中...</div>
      <div v-else-if="resumes.length === 0" class="text-center py-16">
        <div class="text-6xl mb-4">📝</div>
        <p class="text-gray-400 text-lg">还没有简历，点击上方按钮创建你的第一份简历</p>
      </div>
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="resume in resumes" :key="resume.id"
             class="bg-white rounded-xl shadow-sm border border-gray-200 hover:shadow-md transition-shadow overflow-hidden">
          <div class="h-40 bg-gradient-to-br from-blue-400 to-indigo-500 flex items-center justify-center">
            <span class="text-white text-4xl">📄</span>
          </div>
          <div class="p-5">
            <h3 class="font-semibold text-gray-800 text-lg">{{ resume.title }}</h3>
            <div class="flex items-center space-x-3 mt-2 text-sm text-gray-400">
              <span>模板: {{ resume.templateName }}</span>
              <span>·</span>
              <span>{{ formatDate(resume.updatedAt) }}</span>
            </div>
            <div class="flex space-x-2 mt-4">
              <button @click="editResume(resume.id)"
                      class="flex-1 py-2 text-sm text-blue-600 border border-blue-200 rounded-lg hover:bg-blue-50 transition-colors">
                编辑
              </button>
              <button @click="handleDelete(resume.id)"
                      class="px-4 py-2 text-sm text-red-500 border border-red-200 rounded-lg hover:bg-red-50 transition-colors">
                删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- AI Generate Modal -->
    <div v-if="showAiGenerate" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md p-8">
        <h3 class="text-xl font-bold text-gray-800 mb-2">🤖 AI 简历助手</h3>
        <p class="text-gray-500 text-sm mb-6">输入你的目标职位，AI 将为你生成一份专业简历</p>
        <input v-model="aiPosition" type="text" placeholder="例如：Java开发工程师、前端工程师"
               class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent outline-none mb-4">
        <div class="flex space-x-3">
          <button @click="showAiGenerate = false"
                  class="flex-1 py-2.5 border border-gray-300 text-gray-600 rounded-lg hover:bg-gray-50 transition-colors">
            取消
          </button>
          <button @click="handleAiGenerate" :disabled="aiLoading || !aiPosition"
                  class="flex-1 py-2.5 bg-purple-600 text-white rounded-lg hover:bg-purple-700 transition-colors disabled:opacity-50">
            {{ aiLoading ? '生成中...' : '生成简历' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useResumeStore } from '../stores'
import { aiAPI } from '../api'

const router = useRouter()
const userStore = useUserStore()
const resumeStore = useResumeStore()

const loading = ref(false)
const resumes = ref([])
const showAiGenerate = ref(false)
const aiPosition = ref('')
const aiLoading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    resumes.value = await resumeStore.fetchResumes()
  } finally {
    loading.value = false
  }
})

function formatDate(dateStr) {
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

function createNewResume() {
  router.push('/editor')
}

function editResume(id) {
  router.push(`/editor/${id}`)
}

async function handleDelete(id) {
  if (!confirm('确定要删除这份简历吗？')) return
  await resumeStore.deleteResume(id)
  resumes.value = resumes.value.filter(r => r.id !== id)
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

async function handleAiGenerate() {
  aiLoading.value = true
  try {
    const res = await aiAPI.generate(aiPosition.value)
    const data = res.data.data
    const newResume = await resumeStore.createResume({
      title: `${aiPosition.value}简历 - ${data.basicInfo.name}`,
      dataJson: JSON.stringify(data),
      templateName: 'standard',
      themeColor: 'blue'
    })
    resumes.value.unshift(newResume)
    showAiGenerate.value = false
    router.push(`/editor/${newResume.id}`)
  } catch (e) {
    alert(e.response?.data?.error || 'AI 生成失败')
  } finally {
    aiLoading.value = false
  }
}
</script>
