<template>
  <div class="p-8 text-sm" :class="themeBg">
    <div class="flex items-center justify-between mb-6 pb-4 border-b-2" :class="themeBorder">
      <div>
        <h1 class="text-2xl font-bold" :class="themeText">{{ data.basicInfo.name || '你的名字' }}</h1>
        <p class="text-sm mt-0.5 opacity-70">{{ data.basicInfo.position || '目标职位' }}</p>
      </div>
      <div class="text-right text-xs opacity-60 space-y-0.5">
        <p v-if="data.basicInfo.email">{{ data.basicInfo.email }}</p>
        <p v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</p>
        <p v-if="data.basicInfo.location">{{ data.basicInfo.location }}</p>
      </div>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-6 px-4 py-3 rounded-lg" :class="themeSummary">
      <p class="text-xs leading-5">{{ data.basicInfo.summary }}</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-6">
      <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeText">工作经历</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4 flex gap-4">
        <div class="text-xs text-gray-400 w-32 shrink-0 pt-0.5">
          <p>{{ exp.startDate }}</p>
          <p>{{ exp.endDate }}</p>
        </div>
        <div class="flex-1">
          <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
          <p class="text-xs text-gray-500">{{ exp.position }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ exp.description }}</p>
        </div>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-6">
      <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeText">项目经历</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4 flex gap-4">
        <div class="text-xs text-gray-400 w-32 shrink-0 pt-0.5">
          <p>{{ proj.startDate }}</p>
          <p>{{ proj.endDate }}</p>
        </div>
        <div class="flex-1">
          <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
          <p class="text-xs text-gray-400">{{ proj.role }} · {{ proj.technologies }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ proj.description }}</p>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-6">
      <div v-if="data.skills?.length">
        <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeText">技能</h2>
        <div class="space-y-1.5">
          <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-2">
            <span class="text-xs text-gray-600 w-16">{{ skill.name }}</span>
            <div class="flex-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
              <div class="h-full rounded-full skill-bar" :class="themeBar" :style="{ width: skill.level + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="data.education?.length">
        <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeText">教育</h2>
        <div v-for="(edu, idx) in data.education" :key="idx" class="mb-2">
          <p class="font-bold text-xs text-gray-800">{{ edu.school }}</p>
          <p class="text-xs text-gray-500">{{ edu.major }} · {{ edu.degree }}</p>
          <p class="text-xs text-gray-400">{{ edu.startDate }} - {{ edu.endDate }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ data: Object, theme: String })

const themes = {
  white: { bg: 'bg-white text-gray-900', border: 'border-gray-300', text: 'text-gray-700', bar: 'bg-gray-400', summary: 'bg-gray-50 text-gray-600' },
  dark:  { bg: 'bg-gray-900 text-gray-100', border: 'border-gray-700', text: 'text-gray-300', bar: 'bg-gray-500', summary: 'bg-gray-800 text-gray-400' }
}

const t = computed(() => themes[props.theme] || themes.white)
const themeBg = computed(() => t.value.bg)
const themeBorder = computed(() => t.value.border)
const themeText = computed(() => t.value.text)
const themeBar = computed(() => t.value.bar)
const themeSummary = computed(() => t.value.summary)
</script>
