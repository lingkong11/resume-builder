<template>
  <div class="min-h-screen bg-gray-100 flex flex-col">
    <!-- Header -->
    <header class="bg-white shadow-sm py-3 px-6 flex items-center justify-between no-print">
      <div class="flex items-center space-x-2">
        <span class="text-xl">📄</span>
        <span class="font-bold text-gray-800">简历分享</span>
      </div>
      <button @click="printResume" class="px-4 py-1.5 bg-blue-600 text-white text-sm rounded-lg hover:bg-blue-700">📥 下载 PDF</button>
    </header>

    <!-- Content -->
    <main class="flex-1 flex justify-center p-8">
      <div v-if="loading" class="text-center py-16 text-gray-400">加载中...</div>
      <div v-else-if="error" class="text-center py-16">
        <div class="text-5xl mb-4">😔</div>
        <p class="text-gray-400">{{ error }}</p>
      </div>
      <div v-else-if="resume" class="w-full max-w-[210mm] bg-white shadow-lg rounded-sm">
        <component :is="templateComponent" :data="resumeData" :theme="resume.themeColor" />
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { shareAPI } from '../api'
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
const loading = ref(true)
const error = ref('')
const resume = ref(null)

const templateMap = {
  standard: TemplateStandard, alpine: TemplateAlpine, artist: TemplateArtist,
  column: TemplateColumn, mono: TemplateMono, timeline: TemplateTimeline,
  modern: TemplateModern, paper: TemplatePaper, pure: TemplatePure
}

const templateComponent = computed(() => templateMap[resume.value?.templateName] || TemplateStandard)
const resumeData = computed(() => resume.value ? JSON.parse(resume.value.dataJson) : {})

onMounted(async () => {
  try {
    const res = await shareAPI.view(route.params.token)
    resume.value = res.data
  } catch (e) {
    error.value = e.response?.data?.error || '简历不存在或链接已失效'
  } finally {
    loading.value = false
  }
})

function printResume() { window.print() }
</script>
