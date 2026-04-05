<template>
  <div class="p-8 text-sm bg-amber-50" style="font-family: 'Georgia', 'Songti SC', serif;">
    <div class="text-center mb-8 pb-4 border-b-2 border-amber-300">
      <h1 class="text-2xl font-bold text-gray-800 tracking-wide">{{ data.basicInfo.name || '你的名字' }}</h1>
      <p class="text-amber-700 mt-1 text-sm">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center gap-4 mt-3 text-xs text-amber-600/60">
        <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
      </div>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-8 text-center px-8">
      <p class="text-gray-600 text-xs leading-6 italic">「{{ data.basicInfo.summary }}」</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-amber-600/70 uppercase mb-4 text-center">— 经历 —</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-5 border-l-2 border-amber-300 pl-4">
        <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
        <p class="text-xs text-amber-600/60 mt-0.5">{{ exp.position }} · {{ exp.startDate }} - {{ exp.endDate }}</p>
        <p class="mt-2 text-xs text-gray-600 whitespace-pre-line leading-6">{{ exp.description }}</p>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-amber-600/70 uppercase mb-4 text-center">— 项目 —</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-5 border-l-2 border-amber-200 pl-4">
        <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
        <p class="text-xs text-amber-600/60 mt-0.5">{{ proj.role }} · {{ proj.technologies }}</p>
        <p class="mt-2 text-xs text-gray-600 whitespace-pre-line leading-6">{{ proj.description }}</p>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-8">
      <div v-if="data.skills?.length">
        <h2 class="text-xs tracking-[0.3em] text-amber-600/70 uppercase mb-3 text-center">— 技能 —</h2>
        <div class="space-y-1.5">
          <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-2">
            <span class="text-xs text-gray-600 w-16">{{ skill.name }}</span>
            <div class="flex-1 h-1 bg-amber-200 rounded-full overflow-hidden">
              <div class="h-full bg-amber-500 rounded-full skill-bar" :style="{ width: skill.level + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="data.education?.length">
        <h2 class="text-xs tracking-[0.3em] text-amber-600/70 uppercase mb-3 text-center">— 教育 —</h2>
        <div v-for="(edu, idx) in data.education" :key="idx" class="mb-2">
          <p class="font-bold text-xs text-gray-800">{{ edu.school }}</p>
          <p class="text-xs text-gray-500">{{ edu.major }} · {{ edu.degree }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({ data: Object, theme: String })
</script>
