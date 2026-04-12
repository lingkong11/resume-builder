<template>
  <div class="min-h-screen bg-gray-100">

    <!-- ============================================================ -->
    <!-- Editor Header -->
    <!-- ============================================================ -->
    <header class="bg-white shadow-sm no-print sticky top-0 z-40">
      <div class="max-w-full mx-auto px-4 py-2.5 flex items-center justify-between">
        <!-- 左侧 -->
        <div class="flex items-center space-x-3">
          <button @click="goBack" class="text-gray-500 hover:text-gray-700 transition-colors">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
          </button>
          <input v-model="resumeTitle" @blur="autoSave"
                 class="text-lg font-semibold text-gray-800 border-none outline-none bg-transparent w-48">
        </div>

        <!-- 右侧工具栏 -->
        <div class="flex items-center space-x-2">
          <!-- 模板 -->
          <select v-model="currentTemplate" @change="autoSave"
                  class="text-sm border border-gray-300 rounded-lg px-3 py-1.5 outline-none focus:ring-2 focus:ring-blue-500">
            <option v-for="t in templateList" :key="t.key" :value="t.key">{{ t.name }}</option>
          </select>

          <!-- 主题色 -->
          <select v-model="currentTheme" @change="autoSave"
                  class="text-sm border border-gray-300 rounded-lg px-3 py-1.5 outline-none focus:ring-2 focus:ring-blue-500">
            <option v-for="theme in currentThemes" :key="theme" :value="theme">{{ theme }}</option>
          </select>

          <div class="w-px h-5 bg-gray-300 mx-1"></div>

          <!-- 简历优化 -->
          <button @click="handleOptimize"
                  :disabled="optimizing"
                  class="px-3 py-1.5 text-sm text-purple-600 border border-purple-200 rounded-lg hover:bg-purple-50 transition-colors disabled:opacity-50 flex items-center space-x-1">
            <span v-if="optimizing" class="animate-spin w-3.5 h-3.5 border-1.5 border-purple-500 border-t-transparent rounded-full"></span>
            <span>✨</span><span>优化</span>
          </button>

          <!-- 简历诊断 -->
          <button @click="handleScore"
                  :disabled="scoring"
                  class="px-3 py-1.5 text-sm text-emerald-600 border border-emerald-200 rounded-lg hover:bg-emerald-50 transition-colors disabled:opacity-50 flex items-center space-x-1">
            <span v-if="scoring" class="animate-spin w-3.5 h-3.5 border-1.5 border-emerald-500 border-t-transparent rounded-full"></span>
            <span>📊</span><span>诊断</span>
          </button>

          <div class="w-px h-5 bg-gray-300 mx-1"></div>

          <!-- 面试助手切换 -->
          <button @click="showInterview = !showInterview"
                  :class="['px-3 py-1.5 text-sm border rounded-lg transition-colors flex items-center space-x-1',
                    showInterview ? 'bg-purple-600 text-white border-purple-600' : 'text-purple-600 border-purple-200 hover:bg-purple-50']">
            <span>🎯</span><span>面试</span>
          </button>

          <!-- 导出PDF -->
          <button @click="exportPDF"
                  class="px-4 py-1.5 bg-green-600 text-white text-sm rounded-lg hover:bg-green-700 transition-colors flex items-center space-x-1">
            <span>📥</span><span>PDF</span>
          </button>

          <!-- 分享 -->
          <button @click="shareResume"
                  class="px-4 py-1.5 bg-indigo-600 text-white text-sm rounded-lg hover:bg-indigo-700 transition-colors flex items-center space-x-1">
            <span>🔗</span><span>分享</span>
          </button>
        </div>
      </div>
    </header>

    <!-- ============================================================ -->
    <!-- Main Editor Area -->
    <!-- ============================================================ -->
    <div class="flex h-[calc(100vh-49px)]">

      <!-- 左：表单编辑器 -->
      <div class="flex-1 overflow-y-auto p-6 no-print bg-white border-r border-gray-200">
        <div class="max-w-lg mx-auto space-y-6">

          <!-- 基本信息 -->
          <section>
            <h3 class="text-base font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">1</span>
              <span>基本信息</span>
            </h3>
            <div class="grid grid-cols-2 gap-3">
              <input v-model="data.basicInfo.name" @input="autoSave" placeholder="姓名" class="col-span-1 px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.position" @input="autoSave" placeholder="目标职位" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.email" @input="autoSave" placeholder="邮箱" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.phone" @input="autoSave" placeholder="电话" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.location" @input="autoSave" placeholder="所在地" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.website" @input="autoSave" placeholder="GitHub/个人网站" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
            <textarea v-model="data.basicInfo.summary" @input="autoSave"
                      placeholder="个人简介（一两句话概括你的核心优势）"
                      class="w-full mt-3 px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
          </section>

          <!-- 工作经历 -->
          <section>
            <h3 class="text-base font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">2</span>
              <span>工作经历</span>
              <button @click="addExperience" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(exp, idx) in data.experiences" :key="idx"
                 class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeExperience(idx)"
                      class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="exp.company" @input="autoSave" placeholder="公司名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.position" @input="autoSave" placeholder="职位" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.endDate" @input="autoSave" placeholder="结束时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <textarea v-model="exp.description" @input="autoSave"
                        placeholder="工作描述（用STAR法则：背景→任务→行动→成果，用数字量化成果）"
                        class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
            </div>
          </section>

          <!-- 项目经历 -->
          <section>
            <h3 class="text-base font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">3</span>
              <span>项目经历</span>
              <button @click="addProject" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(proj, idx) in data.projects" :key="idx"
                 class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeProject(idx)"
                      class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="proj.name" @input="autoSave" placeholder="项目名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.role" @input="autoSave" placeholder="角色" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.endDate" @input="autoSave" placeholder="结束时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <textarea v-model="proj.description" @input="autoSave"
                        placeholder="项目描述（技术难点、你的贡献、量化成果）"
                        class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
              <input v-model="proj.technologies" @input="autoSave"
                     placeholder="技术栈（逗号分隔）"
                     class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
          </section>

          <!-- 教育经历 -->
          <section>
            <h3 class="text-base font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">4</span>
              <span>教育经历</span>
              <button @click="addEducation" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(edu, idx) in data.education" :key="idx"
                 class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeEducation(idx)"
                      class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="edu.school" @input="autoSave" placeholder="学校名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.major" @input="autoSave" placeholder="专业" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.degree" @input="autoSave" placeholder="学位" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <input v-model="edu.endDate" @input="autoSave" placeholder="结束时间"
                     class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
          </section>

          <!-- 专业技能 -->
          <section>
            <h3 class="text-base font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">5</span>
              <span>专业技能</span>
              <button @click="addSkill" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(skill, idx) in data.skills" :key="idx"
                 class="flex items-center space-x-2 mb-2 group">
              <input v-model="skill.name" @input="autoSave" placeholder="技能名称"
                     class="flex-1 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model.number="skill.level" @input="autoSave" type="range" min="10" max="100" class="w-20">
              <span class="text-xs text-gray-400 w-8">{{ skill.level }}%</span>
              <button @click="removeSkill(idx)"
                      class="text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
            </div>
          </section>
        </div>
      </div>

      <!-- 右：实时预览 -->
      <div class="w-[680px] overflow-y-auto bg-gray-200 p-8 flex justify-center">
        <div class="w-full max-w-[210mm] bg-white shadow-lg rounded-sm print-area">
          <component :is="templateComponent" :data="data" :theme="currentTheme" />
        </div>
      </div>

      <!-- 右：面试助手面板（条件展开） -->
      <InterviewPanel v-if="showInterview"
                      :resumeJson="currentResumeJson"
                      @close="showInterview = false" />
    </div>

    <!-- ============================================================ -->
    <!-- 简历优化结果弹窗 -->
    <!-- ============================================================ -->
    <div v-if="optimizeResult" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[80vh] flex flex-col">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
          <div>
            <h3 class="font-bold text-gray-800">✨ 简历优化建议</h3>
            <p class="text-xs text-gray-400 mt-0.5">点击具体建议可直接修改简历内容</p>
          </div>
          <button @click="optimizeResult = null" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
        <div class="flex-1 overflow-y-auto p-6">
          <pre class="whitespace-pre-wrap text-sm text-gray-700 leading-relaxed font-sans">{{ optimizeResult }}</pre>
        </div>
        <div class="px-6 py-4 border-t border-gray-200">
          <button @click="optimizeResult = null"
                  class="w-full py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition-colors text-sm">
            关闭
          </button>
        </div>
      </div>
    </div>

    <!-- ============================================================ -->
    <!-- 简历诊断结果弹窗 -->
    <!-- ============================================================ -->
    <div v-if="scoreResult" class="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-md">
        <div class="px-6 py-4 border-b border-gray-200 flex items-center justify-between">
          <h3 class="font-bold text-gray-800">📊 简历诊断报告</h3>
          <button @click="scoreResult = null" class="text-gray-400 hover:text-gray-600">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
            </svg>
          </button>
        </div>
        <div class="p-6">
          <!-- 分数 -->
          <div class="text-center mb-5">
            <div class="inline-flex items-center justify-center w-20 h-20 rounded-full"
                 :class="scoreColor(scoreResult.data?.overall || scoreResult.overall)">
              <span class="text-2xl font-bold text-white">{{ scoreResult.data?.overall || scoreResult.overall }}</span>
            </div>
            <p class="mt-2 text-sm text-gray-500">{{ scoreLabel(scoreResult.data?.overall || scoreResult.overall) }}</p>
          </div>
          <!-- 维度条 -->
          <div class="space-y-3 mb-5">
            <div v-for="(val, key) in (scoreResult.data?.dimensions || scoreResult.dimensions || {})" :key="key">
              <div class="flex justify-between text-sm mb-1">
                <span class="text-gray-600">{{ {structure:'结构完整',keywords:'关键词密度',expression:'表达力度',competitiveness:'竞争力'}[key] || key }}</span>
                <span class="font-medium">{{ val }}</span>
              </div>
              <div class="bg-gray-200 rounded-full h-2">
                <div :class="barColor(val)" class="h-2 rounded-full transition-all" :style="{width: val + '%'}"></div>
              </div>
            </div>
          </div>
          <!-- 建议 -->
          <div v-if="(scoreResult.data?.suggestions || scoreResult.suggestions || []).length > 0">
            <h4 class="text-sm font-semibold text-gray-700 mb-2">💡 改进建议</h4>
            <ul class="space-y-1.5">
              <li v-for="(s, i) in (scoreResult.data?.suggestions || scoreResult.suggestions)" :key="i"
                  class="text-sm text-gray-600 flex items-start space-x-2">
                <span class="text-emerald-500 mt-0.5">✓</span>
                <span>{{ s }}</span>
              </li>
            </ul>
          </div>
        </div>
        <div class="px-6 py-4 border-t border-gray-200">
          <button @click="scoreResult = null"
                  class="w-full py-2 bg-gray-100 text-gray-600 rounded-lg hover:bg-gray-200 transition-colors text-sm">
            关闭
          </button>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useResumeStore } from '../stores'
import { templateAPI, shareAPI, resumeAPI } from '../api'
import TemplateStandard from '../templates/Standard.vue'
import TemplateAlpine from '../templates/Alpine.vue'
import TemplateArtist from '../templates/Artist.vue'
import TemplateColumn from '../templates/Column.vue'
import TemplateMono from '../templates/Mono.vue'
import TemplateTimeline from '../templates/Timeline.vue'
import TemplateModern from '../templates/Modern.vue'
import TemplatePaper from '../templates/Paper.vue'
import TemplatePure from '../templates/Pure.vue'
import InterviewPanel from '../components/InterviewPanel.vue'

const route = useRoute()
const router = useRouter()
const resumeStore = useResumeStore()

const resumeId = computed(() => route.params.id)
const resumeTitle = ref('未命名简历')
const currentTemplate = ref('standard')
const currentTheme = ref('blue')
const templateList = ref([])
const hasLoaded = ref(false)
const showInterview = ref(false)
const optimizing = ref(false)
const scoring = ref(false)
const optimizeResult = ref(null)
const scoreResult = ref(null)
let saveTimer = null

/** 默认简历数据结构 */
const defaultData = () => ({
  basicInfo: { name: '', position: '', email: '', phone: '', location: '', website: '', summary: '' },
  experiences: [],
  projects: [],
  education: [],
  skills: []
})

const data = ref(defaultData())

/** 当前简历的JSON字符串（供面试助手等模块使用） */
const currentResumeJson = computed(() => JSON.stringify(data.value))

/** 模板映射 */
const templateMap = {
  standard: TemplateStandard,
  alpine: TemplateAlpine,
  artist: TemplateArtist,
  column: TemplateColumn,
  mono: TemplateMono,
  timeline: TemplateTimeline,
  modern: TemplateModern,
  paper: TemplatePaper,
  pure: TemplatePure
}

const templateComponent = computed(() => templateMap[currentTemplate.value] || TemplateStandard)

const currentThemes = computed(() => {
  const t = templateList.value.find(t => t.key === currentTemplate.value)
  return t?.themes || ['blue']
})

onMounted(async () => {
  // 加载模板列表
  try {
    const res = await templateAPI.list()
    templateList.value = res.data
  } catch (e) {
    console.error('加载模板失败', e)
  }

  // 加载简历
  if (resumeId.value) {
    try {
      const resume = await resumeStore.fetchResume(resumeId.value)
      resumeTitle.value = resume.title
      currentTemplate.value = resume.templateName
      currentTheme.value = resume.themeColor
      data.value = JSON.parse(resume.dataJson)
      hasLoaded.value = true
    } catch (e) {
      console.error('加载简历失败', e)
    }
  } else {
    hasLoaded.value = true
  }
})

/** 自动保存（1.5s防抖） */
function autoSave() {
  clearTimeout(saveTimer)
  saveTimer = setTimeout(async () => {
    if (!hasLoaded.value) return
    try {
      const payload = {
        title: resumeTitle.value,
        dataJson: JSON.stringify(data.value),
        templateName: currentTemplate.value,
        themeColor: currentTheme.value
      }
      if (resumeId.value) {
        await resumeStore.updateResume(resumeId.value, payload)
      } else {
        const created = await resumeStore.createResume(payload)
        router.replace(`/editor/${created.id}`)
      }
    } catch (e) {
      console.error('自动保存失败', e)
    }
  }, 1500)
}

/** 简历优化 */
async function handleOptimize() {
  optimizing.value = true
  try {
    const res = await resumeStore.optimizeResume(currentResumeJson.value, data.value.basicInfo.position)
    optimizeResult.value = res.data?.suggestions || res.data || res
  } catch (e) {
    alert('优化失败：' + (e.response?.data?.error || e.message))
  } finally {
    optimizing.value = false
  }
}

/** 简历诊断 */
async function handleScore() {
  scoring.value = true
  scoreResult.value = null
  try {
    const res = await resumeAPI.score(currentResumeJson.value)
    scoreResult.value = res.data
  } catch (e) {
    alert('诊断失败：' + (e.response?.data?.error || e.message))
  } finally {
    scoring.value = false
  }
}

// ========== 辅助方法 ==========
function addExperience() { data.value.experiences.push({ company: '', position: '', startDate: '', endDate: '', description: '' }) }
function removeExperience(idx) { data.value.experiences.splice(idx, 1); autoSave() }
function addProject() { data.value.projects.push({ name: '', role: '', startDate: '', endDate: '', description: '', technologies: '' }) }
function removeProject(idx) { data.value.projects.splice(idx, 1); autoSave() }
function addEducation() { data.value.education.push({ school: '', major: '', degree: '', startDate: '', endDate: '' }) }
function removeEducation(idx) { data.value.education.splice(idx, 1); autoSave() }
function addSkill() { data.value.skills.push({ name: '', level: 70 }) }
function removeSkill(idx) { data.value.skills.splice(idx, 1); autoSave() }

function goBack() { router.push('/dashboard') }
function exportPDF() { window.print() }

async function shareResume() {
  if (!resumeId.value) return
  try {
    const res = await shareAPI.create(resumeId.value)
    const url = res.data.shareUrl
    if (navigator.clipboard) {
      await navigator.clipboard.writeText(url)
      alert('分享链接已复制：' + url)
    } else {
      alert('分享链接：' + url)
    }
  } catch (e) {
    alert(e.response?.data?.error || '分享失败')
  }
}

function scoreLabel(score) {
  if (score >= 85) return '优秀 · 竞争力强'
  if (score >= 70) return '良好 · 可进一步优化'
  if (score >= 55) return '一般 · 建议针对性改进'
  return '待提升 · 建议全面优化'
}

function scoreColor(score) {
  if (score >= 85) return 'bg-emerald-500'
  if (score >= 70) return 'bg-blue-500'
  if (score >= 55) return 'bg-yellow-500'
  return 'bg-red-500'
}

function barColor(val) {
  if (val >= 80) return 'bg-emerald-500'
  if (val >= 60) return 'bg-blue-500'
  if (val >= 40) return 'bg-yellow-500'
  return 'bg-red-400'
}
</script>
