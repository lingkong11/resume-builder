<template>
  <div class="min-h-screen bg-gray-50">
    <!-- Header -->
    <header class="bg-white shadow-sm no-print">
      <div class="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center space-x-3">
          <span class="text-2xl">📋</span>
          <h1 class="text-xl font-bold text-gray-800">简历助手</h1>
          <!-- LLM状态指示器 -->
          <span :class="['ml-2 px-2 py-0.5 text-xs rounded-full',
            llmStore.activeProvider === 'mock' ? 'bg-yellow-100 text-yellow-700' :
            'bg-green-100 text-green-700']">
            {{ llmStore.activeProvider === 'mock' ? '演示模式' : llmStore.activeProvider }}
          </span>
        </div>
        <div class="flex items-center space-x-4">
          <!-- 模型切换 -->
          <select v-model="selectedModel" @change="switchModel"
                  class="text-sm border border-gray-300 rounded-lg px-3 py-1.5 outline-none">
            <option v-for="m in llmStore.models" :key="m.type"
                    :value="m.type"
                    :disabled="!m.available">
              {{ m.type === 'mock' ? '演示模式' : (m.model || m.type) }}
              {{ !m.available ? '(未配置)' : '' }}
            </option>
          </select>
          <span class="text-gray-600">{{ userStore.username }}</span>
          <button @click="handleLogout"
                  class="text-sm text-gray-500 hover:text-red-500 transition-colors">退出</button>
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
          <button @click="showUploadModal = true"
                  class="px-4 py-2 bg-gradient-to-r from-emerald-500 to-teal-600 text-white rounded-lg hover:from-emerald-600 hover:to-teal-700 transition-all text-sm font-medium flex items-center space-x-2">
            <span>📄</span><span>上传PDF</span>
          </button>
          <button @click="showAiGenerate = true"
                  class="px-4 py-2 bg-gradient-to-r from-purple-500 to-indigo-600 text-white rounded-lg hover:from-purple-600 hover:to-indigo-700 transition-all text-sm font-medium flex items-center space-x-2">
            <span>✨</span><span>AI 生成</span>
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
        <p class="text-gray-400 text-lg mb-6">还没有简历，点击上方按钮创建</p>
        <div class="flex justify-center space-x-4">
          <button @click="showUploadModal = true"
                  class="px-6 py-2.5 border-2 border-dashed border-gray-300 rounded-lg text-gray-500 hover:border-emerald-400 hover:text-emerald-600 transition-colors">
            📄 上传PDF简历
          </button>
          <button @click="showAiGenerate = true"
                  class="px-6 py-2.5 border-2 border-dashed border-gray-300 rounded-lg text-gray-500 hover:border-purple-400 hover:text-purple-600 transition-colors">
            ✨ AI智能生成
          </button>
        </div>
      </div>
      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <div v-for="resume in resumes" :key="resume.id"
             class="bg-white rounded-xl shadow-sm border border-gray-200 hover:shadow-md transition-shadow overflow-hidden">
          <!-- 简历封面 -->
          <div class="h-40 bg-gradient-to-br from-blue-400 to-indigo-500 flex items-center justify-center relative">
            <span class="text-white text-4xl">📄</span>
            <!-- 快捷操作 -->
            <div class="absolute top-3 right-3 flex space-x-1">
              <button @click="quickScore(resume)"
                      class="w-7 h-7 bg-white/80 rounded-full flex items-center justify-center text-xs hover:bg-white"
                      title="简历诊断">📊</button>
            </div>
          </div>
          <div class="p-5">
            <h3 class="font-semibold text-gray-800 text-lg">{{ resume.title }}</h3>
            <div class="flex items-center space-x-3 mt-2 text-sm text-gray-400">
              <span>{{ resume.templateName }}</span>
              <span>·</span>
              <span>{{ formatDate(resume.updatedAt) }}</span>
            </div>
            <div class="flex space-x-2 mt-4">
              <button @click="editResume(resume.id)"
                      class="flex-1 py-2 text-sm text-blue-600 border border-blue-200 rounded-lg hover:bg-blue-50 transition-colors">
                编辑
              </button>
              <button @click="handlePreview(resume)"
                      class="px-3 py-2 text-sm text-gray-600 border border-gray-200 rounded-lg hover:bg-gray-50 transition-colors"
                      title="预览PDF">
                👁️ 预览
              </button>
              <button @click="handleDownload(resume)"
                      class="px-3 py-2 text-sm text-gray-600 border border-gray-200 rounded-lg hover:bg-gray-50 transition-colors"
                      title="下载PDF">
                📥 下载
              </button>
              <button @click="handleDelete(resume.id)"
                      class="px-3 py-2 text-sm text-red-500 border border-red-200 rounded-lg hover:bg-red-50 transition-colors">
                删除
              </button>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- ============================================================ -->
    <!-- PDF上传弹窗 -->
    <!-- ============================================================ -->
    <div v-if="showUploadModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-lg p-8">
        <h3 class="text-xl font-bold text-gray-800 mb-2">📄 上传PDF简历</h3>
        <p class="text-gray-500 text-sm mb-6">上传你的简历PDF，系统将解析内容并自动生成结构化简历</p>

        <!-- 拖拽上传区 -->
        <div @dragover.prevent="dragOver = true" @dragleave="dragOver = false"
             @drop.prevent="handleDrop"
             @click="triggerFileInput"
             :class="['border-2 border-dashed rounded-xl p-8 text-center cursor-pointer transition-all',
               dragOver ? 'border-emerald-400 bg-emerald-50' : 'border-gray-300 hover:border-emerald-300']">
          <div class="text-4xl mb-3">📋</div>
          <p class="text-gray-600 font-medium">拖拽PDF文件到这里，或点击选择</p>
          <p class="text-gray-400 text-sm mt-1">支持 .pdf 文件，最大 10MB</p>
          <input ref="fileInput" type="file" accept=".pdf" class="hidden" @change="handleFileChange">
        </div>

        <!-- 解析进度 -->
        <div v-if="uploading" class="mt-4">
          <div class="flex items-center space-x-3">
            <div class="animate-spin w-5 h-5 border-2 border-emerald-500 border-t-transparent rounded-full"></div>
            <span class="text-gray-600 text-sm">正在解析PDF内容...</span>
          </div>
          <div class="mt-2 bg-gray-200 rounded-full h-2">
            <div class="bg-emerald-500 h-2 rounded-full transition-all" style="width: 60%"></div>
          </div>
        </div>

        <!-- 解析结果预览 -->
        <div v-if="parsedData" class="mt-4 p-4 bg-gray-50 rounded-lg max-h-48 overflow-y-auto">
          <p class="text-sm text-gray-600 font-medium mb-2">✅ 解析成功，请确认以下内容：</p>
          <div class="text-sm text-gray-500 space-y-1">
            <p v-if="parsedData.name">👤 {{ parsedData.name }}</p>
            <p v-if="parsedData.position">💼 {{ parsedData.position }}</p>
            <p v-if="parsedData.email">📧 {{ parsedData.email }}</p>
            <p class="text-xs text-gray-400">已识别 {{ parsedData._rawText?.length || 0 }} 字内容</p>
          </div>
        </div>

        <!-- 简历标题 -->
        <input v-model="uploadTitle" placeholder="给这份简历起个名字"
               class="w-full mt-4 px-4 py-2.5 border border-gray-300 rounded-lg text-sm outline-none focus:ring-2 focus:ring-emerald-500">

        <div class="flex space-x-3 mt-6">
          <button @click="showUploadModal = false"
                  class="flex-1 py-2.5 border border-gray-300 text-gray-600 rounded-lg hover:bg-gray-50 transition-colors">
            取消
          </button>
          <button @click="createFromUpload"
                  :disabled="!parsedData || uploading"
                  class="flex-1 py-2.5 bg-emerald-600 text-white rounded-lg hover:bg-emerald-700 transition-colors disabled:opacity-50">
            创建简历
          </button>
        </div>
      </div>
    </div>

    <!-- ============================================================ -->
    <!-- AI生成弹窗 -->
    <!-- ============================================================ -->
    <div v-if="showAiGenerate" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md p-8">
        <h3 class="text-xl font-bold text-gray-800 mb-2">✨ AI 简历助手</h3>
        <p class="text-gray-500 text-sm mb-6">输入你的目标职位，AI将为你生成一份专业简历</p>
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

    <!-- ============================================================ -->
    <!-- 简历诊断评分弹窗 -->
    <!-- ============================================================ -->
    <div v-if="showScoreModal" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-lg p-8">
        <h3 class="text-xl font-bold text-gray-800 mb-1">📊 简历诊断报告</h3>
        <p class="text-gray-500 text-sm mb-6">{{ scoreData.resumeTitle }}</p>

        <!-- 加载中 -->
        <div v-if="scoreLoading" class="text-center py-8">
          <div class="animate-spin w-8 h-8 border-3 border-purple-500 border-t-transparent rounded-full mx-auto mb-3"></div>
          <p class="text-gray-500 text-sm">正在分析简历，请稍候...</p>
        </div>

        <!-- 诊断结果 -->
        <div v-else-if="scoreData">
          <!-- 综合分数 -->
          <div class="text-center mb-6">
            <div class="inline-flex items-center justify-center w-24 h-24 rounded-full"
                 :class="scoreColorClass">
              <span class="text-3xl font-bold text-white">{{ scoreData.data?.overall || scoreData.overall }}</span>
            </div>
            <p class="mt-2 text-gray-500 text-sm">{{ scoreLabel }}</p>
            <p class="text-xs text-gray-400">诊断模式：{{ scoreData.mode === 'llm' ? 'AI智能分析' : '规则引擎分析' }}</p>
          </div>

          <!-- 雷达图（简化版：横向条形） -->
          <div class="space-y-3 mb-6">
            <div v-for="(value, key) in scoreDimensions" :key="key">
              <div class="flex justify-between text-sm mb-1">
                <span class="text-gray-600">{{ dimensionLabel[key] }}</span>
                <span class="font-medium text-gray-800">{{ value }}</span>
              </div>
              <div class="bg-gray-200 rounded-full h-2.5">
                <div class="h-2.5 rounded-full transition-all"
                     :class="dimensionColor(value)"
                     :style="{ width: value + '%' }"></div>
              </div>
            </div>
          </div>

          <!-- 改进建议 -->
          <div v-if="scoreSuggestions.length > 0" class="mb-6">
            <h4 class="text-sm font-semibold text-gray-700 mb-2">💡 改进建议</h4>
            <ul class="space-y-2">
              <li v-for="(s, i) in scoreSuggestions" :key="i"
                  class="text-sm text-gray-600 flex items-start space-x-2">
                <span class="text-emerald-500 mt-0.5">✓</span>
                <span>{{ s }}</span>
              </li>
            </ul>
          </div>
        </div>

        <div class="flex space-x-3 mt-4">
          <button @click="showScoreModal = false"
                  class="flex-1 py-2.5 border border-gray-300 text-gray-600 rounded-lg hover:bg-gray-50 transition-colors">
            关闭
          </button>
          <button @click="openEditorFromScore"
                  v-if="scoreData && scoreTargetResume"
                  class="flex-1 py-2.5 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors">
            编辑简历
          </button>
        </div>
      </div>
    </div>

    <!-- ============================================================ -->
    <!-- PDF预览弹窗（内嵌 iframe） -->
    <!-- ============================================================ -->
    <div v-if="showPdfPreview" class="fixed inset-0 bg-black/80 flex items-center justify-center z-50 p-6">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl h-full flex flex-col">
        <!-- 标题栏 -->
        <div class="flex items-center justify-between px-6 py-4 border-b">
          <h3 class="font-bold text-gray-800">📄 {{ previewResumeTitle }}</h3>
          <div class="flex items-center space-x-3">
            <a :href="pdfDownloadUrl" :download="previewResumeTitle + '.pdf'"
               class="px-4 py-1.5 text-sm bg-blue-600 text-white rounded-lg hover:bg-blue-700">
              📥 下载
            </a>
            <button @click="showPdfPreview = false"
                    class="w-8 h-8 flex items-center justify-center rounded-full bg-gray-100 hover:bg-gray-200 text-gray-600">
              ✕
            </button>
          </div>
        </div>
        <!-- PDF 内嵌预览 -->
        <div class="flex-1 overflow-hidden">
          <iframe v-if="pdfPreviewUrl" :src="pdfPreviewUrl"
                  class="w-full h-full border-0" title="PDF预览"></iframe>
          <div v-else class="w-full h-full flex items-center justify-center text-gray-400">
            <p>加载中...</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useResumeStore, useLlmStore } from '../stores'
import { resumeAPI, fileAPI } from '../api'
import * as pdfjsLib from 'pdfjs-dist/build/pdf.mjs'

// 【关键】使用 new URL() 语法加载 Worker（Vite 原生支持）
// 不要用 ?url 后缀，Vite 会把它处理成错误的缓存路径
pdfjsLib.GlobalWorkerOptions.workerSrc = new URL(
  'pdfjs-dist/build/pdf.worker.min.mjs',
  import.meta.url
).href

const router = useRouter()
const userStore = useUserStore()
const resumeStore = useResumeStore()
const llmStore = useLlmStore()

const loading = ref(false)
const resumes = ref([])
const showUploadModal = ref(false)
const showAiGenerate = ref(false)
const showScoreModal = ref(false)
const aiPosition = ref('')
const aiLoading = ref(false)
const selectedModel = ref('mock')

// PDF上传相关
const fileInput = ref(null)
const dragOver = ref(false)
const uploading = ref(false)
const parsedData = ref(null)
const uploadTitle = ref('')
const uploadPdfFile = ref(null) // 保留原始PDF引用，用于上传到MinIO
const scoreTargetResume = ref(null)

// 诊断评分相关
const scoreLoading = ref(false)
const scoreData = ref(null)

// PDF 预览相关
const showPdfPreview = ref(false)
const pdfPreviewUrl = ref('')
const pdfDownloadUrl = ref('')
const previewResumeTitle = ref('')

onMounted(async () => {
  loading.value = true
  try {
    resumes.value = await resumeStore.fetchResumes()
    await llmStore.fetchConfig()
    selectedModel.value = llmStore.activeProvider
  } finally {
    loading.value = false
  }
})

// ========== 模型切换 ==========
async function switchModel() {
  try {
    await llmStore.switchProvider(selectedModel.value)
  } catch (e) {
    alert('切换失败')
    selectedModel.value = llmStore.activeProvider
  }
}

// ========== PDF解析 ==========
function triggerFileInput() {
  fileInput.value?.click()
}

async function handleFileChange(e) {
  const file = e.target.files[0]
  if (file) {
    uploadPdfFile.value = file // 保留引用，供 MinIO 上传使用
    await processPdf(file)
  }
}

async function handleDrop(e) {
  dragOver.value = false
  const file = e.dataTransfer.files[0]
  if (file && file.type === 'application/pdf') {
    uploadPdfFile.value = file
    await processPdf(file)
  } else {
    alert('请上传PDF文件')
  }
}

async function processPdf(file) {
  if (file.size > 10 * 1024 * 1024) {
    alert('文件大小不能超过10MB')
    return
  }
  uploading.value = true
  try {
    const arrayBuffer = await file.arrayBuffer()
    const loadingTask = pdfjsLib.getDocument({ data: arrayBuffer })
    const pdf = await loadingTask.promise

    let fullText = ''
    for (let i = 1; i <= Math.min(pdf.numPages, 5); i++) {
      const page = await pdf.getPage(i)
      const content = await page.getTextContent()
      // 处理多行文本（items 中每个 item 是一段连续同字体文本）
      const pageText = content.items.map(item => item.str).join(' ')
      fullText += pageText + '\n'
    }

    // 简单信息提取（正则匹配关键字段）
    parsedData.value = {
      name: extractField(fullText, ['姓名', '名字', 'name'], 20),
      position: extractField(fullText, ['职位', '岗位', 'position'], 30),
      email: extractField(fullText, ['邮箱', 'email', 'E-mail'], 50),
      phone: extractField(fullText, ['电话', '手机', 'phone', 'Tel'], 20),
      _rawText: fullText
    }

    // 自动生成标题
    const name = parsedData.value.name || '我的简历'
    const pos = parsedData.value.position || ''
    uploadTitle.value = `${name}${pos ? ' - ' + pos : ''}`
  } catch (e) {
    console.error('PDF解析失败', e)
    alert('PDF解析失败（' + (e.message || '请检查PDF格式') + '），请尝试手动创建简历')
    parsedData.value = null
  } finally {
    uploading.value = false
  }
}

/**
 * 从文本中提取指定字段
 * @param {string} text - 原始文本
 * @param {string[]} keywords - 关键词列表
 * @param {number} maxLen - 最大截取长度
 */
function extractField(text, keywords, maxLen) {
  for (const kw of keywords) {
    const regex = new RegExp(`${kw}[：:s]*(.{1,${maxLen}})`, 'i')
    const match = text.match(regex)
    if (match) {
      return match[1].trim().replace(/\s+/g, ' ')
    }
  }
  return ''
}

async function createFromUpload() {
  if (!parsedData.value) return
  try {
    const resumeData = buildResumeFromParsed(parsedData.value)

    // 1. 先创建简历记录（获取 resumeId）
    const newResume = await resumeStore.createResume({
      title: uploadTitle.value || '上传的简历',
      dataJson: JSON.stringify(resumeData),
      templateName: 'standard',
      themeColor: 'blue'
    })

    // 2. 如果有原始 PDF，上传到 MinIO
    if (uploadPdfFile.value) {
      try {
        const res = await fileAPI.upload(uploadPdfFile.value, newResume.id)
        // 3. 将 objectName 回填到简历记录
        await resumeStore.updateResume(newResume.id, {
          title: newResume.title,
          dataJson: newResume.dataJson,
          templateName: newResume.templateName,
          themeColor: newResume.themeColor,
          originalFileUrl: res.data.objectName
        })
        newResume.originalFileUrl = res.data.objectName
      } catch (uploadErr) {
        console.warn('PDF上传MinIO失败，不阻塞简历创建:', uploadErr)
        // 上传失败不影响简历本身，仅记录警告
      }
    }

    showUploadModal.value = false
    resumes.value.unshift(newResume)
    // 重置上传状态
    uploadPdfFile.value = null
    parsedData.value = null
    uploadTitle.value = ''
    router.push(`/editor/${newResume.id}`)
  } catch (e) {
    alert('创建失败')
  }
}

/**
 * 将解析结果转为简历数据格式
 */
function buildResumeFromParsed(parsed) {
  return {
    basicInfo: {
      name: parsed.name || '',
      position: parsed.position || '',
      email: parsed.email || '',
      phone: parsed.phone || '',
      location: '',
      website: '',
      summary: ''
    },
    experiences: [],
    projects: [],
    education: [],
    skills: []
  }
}

// ========== 简历诊断 ==========
async function quickScore(resume) {
  scoreTargetResume.value = resume
  scoreData.value = null
  showScoreModal.value = true
  scoreLoading.value = true

  try {
    const res = await resumeAPI.score(resume.dataJson)
    scoreData.value = res.data
    scoreData.value.resumeTitle = resume.title
  } catch (e) {
    alert('诊断失败，请稍后重试')
  } finally {
    scoreLoading.value = false
  }
}

function openEditorFromScore() {
  if (scoreTargetResume.value) {
    showScoreModal.value = false
    router.push(`/editor/${scoreTargetResume.value.id}`)
  }
}

// ========== 计算属性 ==========
const scoreDimensions = computed(() => {
  if (!scoreData.value) return {}
  const data = scoreData.value.data || scoreData.value
  return data.dimensions || {}
})

const scoreSuggestions = computed(() => {
  if (!scoreData.value) return []
  const data = scoreData.value.data || scoreData.value
  return data.suggestions || []
})

const scoreLabel = computed(() => {
  const score = scoreData.value?.data?.overall || scoreData.value?.overall || 0
  if (score >= 85) return '优秀 · 竞争力强'
  if (score >= 70) return '良好 · 可进一步优化'
  if (score >= 55) return '一般 · 建议针对性改进'
  return '待提升 · 建议全面优化'
})

const scoreColorClass = computed(() => {
  const score = scoreData.value?.data?.overall || scoreData.value?.overall || 0
  if (score >= 85) return 'bg-emerald-500'
  if (score >= 70) return 'bg-blue-500'
  if (score >= 55) return 'bg-yellow-500'
  return 'bg-red-500'
})

function dimensionColor(value) {
  if (value >= 80) return 'bg-emerald-500'
  if (value >= 60) return 'bg-blue-500'
  if (value >= 40) return 'bg-yellow-500'
  return 'bg-red-400'
}

const dimensionLabel = {
  structure: '结构完整',
  keywords: '关键词密度',
  expression: '表达力度',
  competitiveness: '竞争力评估'
}

// ========== 其他 ==========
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

// ========== PDF 预览 & 下载 ==========
async function handlePreview(resume) {
  if (!resume.originalFileUrl) {
    alert('该简历还没有上传PDF附件')
    return
  }
  try {
    const res = await fileAPI.preview(resume.id)
    pdfPreviewUrl.value = res.data.previewUrl
    pdfDownloadUrl.value = res.data.previewUrl // 预签名URL本身就能预览+下载
    previewResumeTitle.value = resume.title
    showPdfPreview.value = true
  } catch (e) {
    alert('获取预览链接失败，请稍后重试')
  }
}

async function handleDownload(resume) {
  if (!resume.originalFileUrl) {
    alert('该简历还没有上传PDF附件')
    return
  }
  try {
    const res = await fileAPI.download(resume.id)
    // 打开下载链接（浏览器自动下载）
    window.open(res.data.downloadUrl, '_blank')
  } catch (e) {
    alert('获取下载链接失败，请稍后重试')
  }
}

async function handleAiGenerate() {
  aiLoading.value = true
  try {
    // 使用占位数据，实际会由后端LLM生成
    const mockData = {
      basicInfo: { name: '', position: aiPosition.value, email: '', phone: '', location: '', website: '', summary: '' },
      experiences: [], projects: [], education: [], skills: []
    }
    const newResume = await resumeStore.createResume({
      title: `AI生成 - ${aiPosition.value}`,
      dataJson: JSON.stringify(mockData),
      templateName: 'standard',
      themeColor: 'blue'
    })
    resumes.value.unshift(newResume)
    showAiGenerate.value = false
    router.push(`/editor/${newResume.id}`)
  } catch (e) {
    alert(e.response?.data?.error || 'AI生成失败')
  } finally {
    aiLoading.value = false
  }
}
</script>
