<template>
  <div class="p-8 text-sm leading-relaxed" :class="themeClasses">
    <!-- Header -->
    <div class="text-center mb-6">
      <h1 class="text-2xl font-bold tracking-wide">{{ data.basicInfo.name || '你的名字' }}</h1>
      <p class="text-lg mt-1 opacity-80">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center flex-wrap gap-3 mt-3 text-xs opacity-70">
        <span v-if="data.basicInfo.email">📧 {{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">📱 {{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">📍 {{ data.basicInfo.location }}</span>
        <span v-if="data.basicInfo.website">🔗 {{ data.basicInfo.website }}</span>
      </div>
    </div>

    <!-- Summary -->
    <div v-if="data.basicInfo.summary" class="mb-6">
      <h2 class="text-sm font-bold uppercase tracking-widest mb-2 pb-1 border-b-2">个人简介</h2>
      <p class="opacity-80">{{ data.basicInfo.summary }}</p>
    </div>

    <!-- Experience -->
    <div v-if="data.experiences?.length" class="mb-6">
      <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b-2">工作经历</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4">
        <div class="flex justify-between items-baseline">
          <h3 class="font-bold">{{ exp.company }}</h3>
          <span class="text-xs opacity-60">{{ exp.startDate }} - {{ exp.endDate }}</span>
        </div>
        <p class="text-sm opacity-70">{{ exp.position }}</p>
        <p class="mt-1 opacity-75 whitespace-pre-line text-xs leading-5">{{ exp.description }}</p>
      </div>
    </div>

    <!-- Projects -->
    <div v-if="data.projects?.length" class="mb-6">
      <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b-2">项目经历</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4">
        <div class="flex justify-between items-baseline">
          <h3 class="font-bold">{{ proj.name }}</h3>
          <span class="text-xs opacity-60">{{ proj.startDate }} - {{ proj.endDate }}</span>
        </div>
        <p class="text-xs opacity-60">{{ proj.role }} · {{ proj.technologies }}</p>
        <p class="mt-1 opacity-75 whitespace-pre-line text-xs leading-5">{{ proj.description }}</p>
      </div>
    </div>

    <!-- Education -->
    <div v-if="data.education?.length" class="mb-6">
      <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b-2">教育经历</h2>
      <div v-for="(edu, idx) in data.education" :key="idx" class="mb-2">
        <div class="flex justify-between items-baseline">
          <h3 class="font-bold">{{ edu.school }}</h3>
          <span class="text-xs opacity-60">{{ edu.startDate }} - {{ edu.endDate }}</span>
        </div>
        <p class="text-sm opacity-70">{{ edu.major }} · {{ edu.degree }}</p>
      </div>
    </div>

    <!-- Skills -->
    <div v-if="data.skills?.length" class="mb-6">
      <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b-2">专业技能</h2>
      <div class="space-y-2">
        <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-3">
          <span class="w-20 text-xs text-right opacity-80">{{ skill.name }}</span>
          <div class="flex-1 h-2 rounded-full bg-gray-200 overflow-hidden">
            <div class="h-full rounded-full skill-bar" :class="skillBarClass" :style="{ width: skill.level + '%' }"></div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ data: Object, theme: String })

const themeMap = {
  blue:   { header: 'text-blue-800', border: 'border-blue-600', bar: 'bg-blue-500' },
  green:  { header: 'text-green-800', border: 'border-green-600', bar: 'bg-green-500' },
  gray:   { header: 'text-gray-800', border: 'border-gray-600', bar: 'bg-gray-500' },
  red:    { header: 'text-red-800', border: 'border-red-600', bar: 'bg-red-500' },
  purple: { header: 'text-purple-800', border: 'border-purple-600', bar: 'bg-purple-500' }
}

const t = computed(() => themeMap[props.theme] || themeMap.blue)
const themeClasses = computed(() => t.value.header)
const skillBarClass = computed(() => t.value.bar)
</script>

<style scoped>
.border-b-2 { border-bottom-width: 2px; }
</style>
