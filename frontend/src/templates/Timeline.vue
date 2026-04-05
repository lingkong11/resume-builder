<template>
  <div class="p-8 text-sm" :class="themeBg">
    <div class="text-center mb-8">
      <h1 class="text-2xl font-bold text-gray-900">{{ data.basicInfo.name || '你的名字' }}</h1>
      <p class="text-gray-500 mt-1">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center gap-4 mt-3 text-xs text-gray-400">
        <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
      </div>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-8 text-center">
      <p class="text-gray-600 max-w-md mx-auto leading-5 text-xs">{{ data.basicInfo.summary }}</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-8">
      <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-4">经历</h2>
      <div class="space-y-6 relative">
        <div class="absolute left-[7px] top-2 bottom-2 w-px bg-gray-200"></div>
        <div v-for="(exp, idx) in data.experiences" :key="idx" class="relative pl-8">
          <div class="absolute left-0 top-1.5 w-[15px] h-[15px] rounded-full border-2 bg-white" :class="themeDot"></div>
          <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
          <p class="text-xs text-gray-400">{{ exp.position }} · {{ exp.startDate }} - {{ exp.endDate }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ exp.description }}</p>
        </div>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-8">
      <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-4">项目</h2>
      <div class="space-y-4 relative">
        <div class="absolute left-[7px] top-2 bottom-2 w-px bg-gray-200"></div>
        <div v-for="(proj, idx) in data.projects" :key="idx" class="relative pl-8">
          <div class="absolute left-0 top-1.5 w-[15px] h-[15px] rounded-full border-2 bg-white" :class="themeDot"></div>
          <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
          <p class="text-xs text-gray-400">{{ proj.role }} · {{ proj.technologies }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ proj.description }}</p>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-8">
      <div v-if="data.skills?.length">
        <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-3">技能</h2>
        <div class="space-y-1.5">
          <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-3">
            <span class="text-xs text-gray-600 w-20 text-right">{{ skill.name }}</span>
            <div class="flex-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
              <div class="h-full rounded-full skill-bar" :class="themeBar" :style="{ width: skill.level + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="data.education?.length">
        <h2 class="text-xs font-bold uppercase tracking-widest text-gray-400 mb-3">教育</h2>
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
  slate:  { bg: 'bg-white', dot: 'border-slate-400', bar: 'bg-slate-400' },
  blue:   { bg: 'bg-white', dot: 'border-blue-400', bar: 'bg-blue-400' },
  green:  { bg: 'bg-white', dot: 'border-green-400', bar: 'bg-green-400' }
}

const t = computed(() => themes[props.theme] || themes.slate)
const themeBg = computed(() => t.value.bg)
const themeDot = computed(() => t.value.dot)
const themeBar = computed(() => t.value.bar)
</script>
