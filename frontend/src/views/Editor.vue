<template>
  <div class="min-h-screen bg-gray-100">
    <!-- Editor Header -->
    <header class="bg-white shadow-sm no-print sticky top-0 z-40">
      <div class="max-w-full mx-auto px-4 py-3 flex items-center justify-between">
        <div class="flex items-center space-x-4">
          <button @click="goBack" class="text-gray-500 hover:text-gray-700 transition-colors">
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/></svg>
          </button>
          <input v-model="resumeTitle" @blur="autoSave"
                 class="text-lg font-semibold text-gray-800 border-none outline-none bg-transparent w-48">
        </div>
        <div class="flex items-center space-x-3">
          <select v-model="currentTemplate" @change="autoSave"
                  class="text-sm border border-gray-300 rounded-lg px-3 py-1.5 outline-none focus:ring-2 focus:ring-blue-500">
            <option v-for="t in templateList" :key="t.key" :value="t.key">{{ t.name }}</option>
          </select>
          <select v-model="currentTheme" @change="autoSave"
                  class="text-sm border border-gray-300 rounded-lg px-3 py-1.5 outline-none focus:ring-2 focus:ring-blue-500">
            <option v-for="theme in currentThemes" :key="theme" :value="theme">{{ theme }}</option>
          </select>
          <button @click="exportPDF" class="px-4 py-1.5 bg-green-600 text-white text-sm rounded-lg hover:bg-green-700 transition-colors">
            📥 导出 PDF
          </button>
          <button @click="shareResume" class="px-4 py-1.5 bg-indigo-600 text-white text-sm rounded-lg hover:bg-indigo-700 transition-colors">
            🔗 分享
          </button>
        </div>
      </div>
    </header>

    <!-- Main Editor Area -->
    <div class="flex h-[calc(100vh-57px)]">
      <!-- Left: Form Editor -->
      <div class="w-1/2 overflow-y-auto p-6 no-print bg-white border-r border-gray-200">
        <div class="max-w-lg mx-auto space-y-6">
          <!-- Basic Info -->
          <section>
            <h3 class="text-lg font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">1</span>
              <span>基本信息</span>
            </h3>
            <div class="grid grid-cols-2 gap-3">
              <input v-model="data.basicInfo.name" @input="autoSave" placeholder="姓名" class="col-span-1 px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.position" @input="autoSave" placeholder="职位" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.email" @input="autoSave" placeholder="邮箱" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.phone" @input="autoSave" placeholder="电话" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.location" @input="autoSave" placeholder="所在地" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model="data.basicInfo.website" @input="autoSave" placeholder="个人网站/GitHub" class="px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
            <textarea v-model="data.basicInfo.summary" @input="autoSave" placeholder="个人简介（一两句话概括你的核心优势）"
                      class="w-full mt-3 px-3 py-2 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
          </section>

          <!-- Work Experience -->
          <section>
            <h3 class="text-lg font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">2</span>
              <span>工作经历</span>
              <button @click="addExperience" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(exp, idx) in data.experiences" :key="idx" class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeExperience(idx)" class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="exp.company" @input="autoSave" placeholder="公司名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.position" @input="autoSave" placeholder="职位" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="exp.endDate" @input="autoSave" placeholder="结束时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <textarea v-model="exp.description" @input="autoSave" placeholder="工作描述（用要点描述你的职责和成就）"
                        class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
            </div>
          </section>

          <!-- Projects -->
          <section>
            <h3 class="text-lg font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">3</span>
              <span>项目经历</span>
              <button @click="addProject" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(proj, idx) in data.projects" :key="idx" class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeProject(idx)" class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="proj.name" @input="autoSave" placeholder="项目名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.role" @input="autoSave" placeholder="角色" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="proj.endDate" @input="autoSave" placeholder="结束时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <textarea v-model="proj.description" @input="autoSave" placeholder="项目描述"
                        class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500 resize-none" rows="3"></textarea>
              <input v-model="proj.technologies" @input="autoSave" placeholder="技术栈（逗号分隔）" class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
          </section>

          <!-- Education -->
          <section>
            <h3 class="text-lg font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">4</span>
              <span>教育经历</span>
              <button @click="addEducation" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(edu, idx) in data.education" :key="idx" class="border rounded-lg p-3 mb-3 relative group">
              <button @click="removeEducation(idx)" class="absolute top-2 right-2 text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
              <div class="grid grid-cols-2 gap-2">
                <input v-model="edu.school" @input="autoSave" placeholder="学校名称" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.major" @input="autoSave" placeholder="专业" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.degree" @input="autoSave" placeholder="学位" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
                <input v-model="edu.startDate" @input="autoSave" placeholder="开始时间" class="px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              </div>
              <input v-model="edu.endDate" @input="autoSave" placeholder="结束时间" class="w-full mt-2 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
            </div>
          </section>

          <!-- Skills -->
          <section>
            <h3 class="text-lg font-semibold text-gray-800 mb-3 flex items-center space-x-2">
              <span class="w-6 h-6 bg-blue-100 text-blue-600 rounded-full flex items-center justify-center text-xs font-bold">5</span>
              <span>专业技能</span>
              <button @click="addSkill" class="ml-auto text-sm text-blue-600 hover:text-blue-700">+ 添加</button>
            </h3>
            <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-2 mb-2 group">
              <input v-model="skill.name" @input="autoSave" placeholder="技能名称" class="flex-1 px-3 py-1.5 border rounded-lg text-sm outline-none focus:ring-2 focus:ring-blue-500">
              <input v-model.number="skill.level" @input="autoSave" type="range" min="10" max="100" class="w-24">
              <span class="text-xs text-gray-400 w-8">{{ skill.level }}%</span>
              <button @click="removeSkill(idx)" class="text-red-400 hover:text-red-600 opacity-0 group-hover:opacity-100 transition-opacity text-xs">✕</button>
            </div>
          </section>
        </div>
      </div>

      <!-- Right: Live Preview -->
      <div class="w-1/2 overflow-y-auto bg-gray-200 p-8 flex justify-center">
        <div class="w-full max-w-[210mm] bg-white shadow-lg rounded-sm print-area">
          <component :is="templateComponent" :data="data" :theme="currentTheme" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, shallowRef } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useResumeStore } from '../stores'
import { templateAPI, shareAPI } from '../api'
import TemplateStandard from '../templates/Standard.vue'
import TemplateAlpine from '../templates/Alpine.vue'
import TemplateArtist from '../templates/Artist.vue'
import TemplateColumn from '../templates/Column.vue'
import TemplateMono from '../templates/Mono.vue'
import TemplateTimeline from '../templates/Timeline.vue'
import TemplateModern from '../templates/Modern.vue'
import TemplatePaper from '../templates/Paper.vue'
import TemplatePure from '../templates/Pure.vue'

const route = useRoute()
const router = useRouter()
const resumeStore = useResumeStore()

const resumeId = computed(() => route.params.id)
const resumeTitle = ref('未命名简历')
const currentTemplate = ref('standard')
const currentTheme = ref('blue')
const templateList = ref([])
const hasLoaded = ref(false)
let saveTimer = null

const defaultData = () => ({
  basicInfo: { name: '', position: '', email: '', phone: '', location: '', website: '', summary: '' },
  experiences: [],
  projects: [],
  education: [],
  skills: []
})

const data = ref(defaultData())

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
  // Load templates
  try {
    const res = await templateAPI.list()
    templateList.value = res.data
  } catch (e) {
    console.error('Failed to load templates', e)
  }

  // Load resume if editing
  if (resumeId.value) {
    try {
      const resume = await resumeStore.fetchResume(resumeId.value)
      resumeTitle.value = resume.title
      currentTemplate.value = resume.templateName
      currentTheme.value = resume.themeColor
      data.value = JSON.parse(resume.dataJson)
      hasLoaded.value = true
    } catch (e) {
      console.error('Failed to load resume', e)
    }
  } else {
    hasLoaded.value = true
  }
})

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
      console.error('Auto-save failed', e)
    }
  }, 1500)
}

function addExperience() {
  data.value.experiences.push({ company: '', position: '', startDate: '', endDate: '', description: '' })
}
function removeExperience(idx) { data.value.experiences.splice(idx, 1) }
function addProject() {
  data.value.projects.push({ name: '', role: '', startDate: '', endDate: '', description: '', technologies: '' })
}
function removeProject(idx) { data.value.projects.splice(idx, 1) }
function addEducation() {
  data.value.education.push({ school: '', major: '', degree: '', startDate: '', endDate: '' })
}
function removeEducation(idx) { data.value.education.splice(idx, 1) }
function addSkill() {
  data.value.skills.push({ name: '', level: 70 })
}
function removeSkill(idx) { data.value.skills.splice(idx, 1) }

function goBack() { router.push('/dashboard') }

function exportPDF() { window.print() }

async function shareResume() {
  if (!resumeId.value) return
  try {
    const res = await shareAPI.create(resumeId.value)
    const url = res.data.shareUrl
    if (navigator.clipboard) {
      await navigator.clipboard.writeText(url)
      alert(`分享链接已复制：${url}`)
    } else {
      alert(`分享链接：${url}`)
    }
  } catch (e) {
    alert(e.response?.data?.error || '分享失败')
  }
}
</script>
