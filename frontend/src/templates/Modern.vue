<template>
  <div class="p-8 text-sm">
    <!-- Hero Header -->
    <div class="mb-6 text-center py-8 rounded-lg" :class="themeHero">
      <h1 class="text-3xl font-black tracking-tight text-white mb-1">{{ data.basicInfo.name || '你的名字' }}</h1>
      <p class="text-white/80 text-lg">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center flex-wrap gap-4 mt-4 text-xs text-white/70">
        <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
        <span v-if="data.basicInfo.website">{{ data.basicInfo.website }}</span>
      </div>
    </div>

    <div class="grid grid-cols-3 gap-6">
      <!-- Left Column -->
      <div class="col-span-2 space-y-6">
        <div v-if="data.basicInfo.summary">
          <h2 class="text-xs font-bold uppercase tracking-widest mb-2" :class="themeAccent">关于我</h2>
          <p class="text-gray-600 leading-5 text-xs">{{ data.basicInfo.summary }}</p>
        </div>

        <div v-if="data.experiences?.length">
          <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeAccent">工作经历</h2>
          <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4 pb-3 border-b border-gray-100">
            <div class="flex justify-between">
              <div>
                <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
                <p class="text-xs text-gray-500">{{ exp.position }}</p>
              </div>
              <span class="text-xs text-gray-400 whitespace-nowrap">{{ exp.startDate }} - {{ exp.endDate }}</span>
            </div>
            <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ exp.description }}</p>
          </div>
        </div>

        <div v-if="data.projects?.length">
          <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeAccent">项目经历</h2>
          <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4 pb-3 border-b border-gray-100">
            <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
            <p class="text-xs text-gray-400">{{ proj.role }} · {{ proj.technologies }}</p>
            <p class="mt-1 text-xs text-gray-600 whitespace-pre-line leading-5">{{ proj.description }}</p>
          </div>
        </div>
      </div>

      <!-- Right Column -->
      <div class="space-y-6">
        <div v-if="data.skills?.length">
          <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeAccent">技能</h2>
          <div class="space-y-2">
            <div v-for="(skill, idx) in data.skills" :key="idx">
              <span class="text-xs font-medium text-gray-700">{{ skill.name }}</span>
              <div class="h-1.5 rounded-full bg-gray-100 mt-1 overflow-hidden">
                <div class="h-full rounded-full skill-bar" :class="themeBar" :style="{ width: skill.level + '%' }"></div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="data.education?.length">
          <h2 class="text-xs font-bold uppercase tracking-widest mb-3" :class="themeAccent">教育</h2>
          <div v-for="(edu, idx) in data.education" :key="idx" class="mb-3">
            <p class="font-bold text-xs text-gray-800">{{ edu.school }}</p>
            <p class="text-xs text-gray-500">{{ edu.major }} · {{ edu.degree }}</p>
            <p class="text-xs text-gray-400">{{ edu.startDate }} - {{ edu.endDate }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ data: Object, theme: String })

const themes = {
  emerald: { hero: 'bg-emerald-600', accent: 'text-emerald-600', bar: 'bg-emerald-500' },
  blue:    { hero: 'bg-blue-600', accent: 'text-blue-600', bar: 'bg-blue-500' },
  slate:   { hero: 'bg-slate-700', accent: 'text-slate-600', bar: 'bg-slate-500' }
}

const t = computed(() => themes[props.theme] || themes.emerald)
const themeHero = computed(() => t.value.hero)
const themeAccent = computed(() => t.value.accent)
const themeBar = computed(() => t.value.bar)
</script>
