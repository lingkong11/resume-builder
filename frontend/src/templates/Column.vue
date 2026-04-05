<template>
  <div class="flex min-h-full text-sm" :class="themeBg">
    <!-- Sidebar -->
    <div class="w-1/3 p-6 text-white" :class="themeSidebar">
      <div class="text-center mb-6">
        <div class="w-20 h-20 bg-white/20 rounded-full mx-auto flex items-center justify-center text-3xl mb-3">
          {{ data.basicInfo.name?.charAt(0) || '?' }}
        </div>
        <h1 class="text-xl font-bold">{{ data.basicInfo.name || '你的名字' }}</h1>
        <p class="text-sm opacity-80 mt-1">{{ data.basicInfo.position }}</p>
      </div>

      <!-- Contact -->
      <div class="space-y-2 text-xs mb-6">
        <p v-if="data.basicInfo.email">📧 {{ data.basicInfo.email }}</p>
        <p v-if="data.basicInfo.phone">📱 {{ data.basicInfo.phone }}</p>
        <p v-if="data.basicInfo.location">📍 {{ data.basicInfo.location }}</p>
        <p v-if="data.basicInfo.website">🔗 {{ data.basicInfo.website }}</p>
      </div>

      <!-- Skills -->
      <div v-if="data.skills?.length" class="mb-6">
        <h2 class="text-xs font-bold uppercase tracking-widest mb-3 opacity-80">技能</h2>
        <div class="space-y-2">
          <div v-for="(skill, idx) in data.skills" :key="idx">
            <div class="flex justify-between text-xs mb-1">
              <span>{{ skill.name }}</span>
              <span>{{ skill.level }}%</span>
            </div>
            <div class="h-1.5 rounded-full bg-white/20 overflow-hidden">
              <div class="h-full rounded-full bg-white/80 skill-bar" :style="{ width: skill.level + '%' }"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Education -->
      <div v-if="data.education?.length">
        <h2 class="text-xs font-bold uppercase tracking-widest mb-3 opacity-80">教育</h2>
        <div v-for="(edu, idx) in data.education" :key="idx" class="mb-3">
          <p class="font-semibold text-xs">{{ edu.school }}</p>
          <p class="text-xs opacity-70">{{ edu.major }} · {{ edu.degree }}</p>
          <p class="text-xs opacity-50">{{ edu.startDate }} - {{ edu.endDate }}</p>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="flex-1 p-8">
      <div v-if="data.basicInfo.summary" class="mb-6">
        <h2 class="text-sm font-bold uppercase tracking-widest mb-2 pb-1 border-b" :class="themeText">个人简介</h2>
        <p class="text-gray-600 leading-5">{{ data.basicInfo.summary }}</p>
      </div>

      <div v-if="data.experiences?.length" class="mb-6">
        <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b" :class="themeText">工作经历</h2>
        <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4 relative pl-4 border-l-2" :class="themeBorder">
          <div class="flex justify-between items-baseline">
            <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
            <span class="text-xs text-gray-400">{{ exp.startDate }} - {{ exp.endDate }}</span>
          </div>
          <p class="text-xs text-gray-500 mt-0.5">{{ exp.position }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ exp.description }}</p>
        </div>
      </div>

      <div v-if="data.projects?.length" class="mb-6">
        <h2 class="text-sm font-bold uppercase tracking-widest mb-3 pb-1 border-b" :class="themeText">项目经历</h2>
        <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4">
          <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
          <p class="text-xs text-gray-400">{{ proj.role }} · {{ proj.technologies }}</p>
          <p class="text-xs text-gray-400">{{ proj.startDate }} - {{ proj.endDate }}</p>
          <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ proj.description }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ data: Object, theme: String })

const themeConfig = {
  yellow: { sidebar: 'bg-amber-600', border: 'border-amber-500', text: 'text-amber-600', bg: 'bg-amber-50' },
  blue:   { sidebar: 'bg-blue-600', border: 'border-blue-500', text: 'text-blue-600', bg: 'bg-blue-50' },
  green:  { sidebar: 'bg-emerald-600', border: 'border-emerald-500', text: 'text-emerald-600', bg: 'bg-emerald-50' }
}

const tc = computed(() => themeConfig[props.theme] || themeConfig.yellow)
const themeSidebar = computed(() => tc.value.sidebar)
const themeBorder = computed(() => tc.value.border)
const themeText = computed(() => tc.value.text)
const themeBg = computed(() => tc.value.bg)
</script>
