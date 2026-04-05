<template>
  <div class="p-8 text-sm bg-gray-50">
    <div class="text-center mb-6">
      <h1 class="text-xl font-bold text-gray-900">{{ data.basicInfo.name || '你的名字' }}</h1>
      <p class="text-sm text-gray-500">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center gap-4 mt-3 text-xs text-gray-400">
        <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
      </div>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-6 bg-white rounded-lg p-4 shadow-sm">
      <p class="text-gray-600 text-xs leading-5">{{ data.basicInfo.summary }}</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-6">
      <h2 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-3">工作经历</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4 bg-white rounded-lg p-4 shadow-sm">
        <div class="flex justify-between">
          <h3 class="font-bold text-gray-800">{{ exp.company }}</h3>
          <span class="text-xs text-gray-400">{{ exp.startDate }} - {{ exp.endDate }}</span>
        </div>
        <p class="text-xs text-gray-500">{{ exp.position }}</p>
        <p class="mt-2 text-xs text-gray-600 whitespace-pre-line leading-5">{{ exp.description }}</p>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-6">
      <h2 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-3">项目经历</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4 bg-white rounded-lg p-4 shadow-sm">
        <h3 class="font-bold text-gray-800">{{ proj.name }}</h3>
        <p class="text-xs text-gray-400">{{ proj.role }} · {{ proj.technologies }}</p>
        <p class="mt-2 text-xs text-gray-600 whitespace-pre-line leading-5">{{ proj.description }}</p>
      </div>
    </div>

    <div class="grid grid-cols-2 gap-6">
      <div v-if="data.skills?.length" class="bg-white rounded-lg p-4 shadow-sm">
        <h2 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-3">技能</h2>
        <div class="space-y-2">
          <div v-for="(skill, idx) in data.skills" :key="idx" class="flex items-center space-x-2">
            <span class="text-xs text-gray-600 w-16">{{ skill.name }}</span>
            <div class="flex-1 h-1.5 bg-gray-100 rounded-full overflow-hidden">
              <div class="h-full bg-gray-400 rounded-full skill-bar" :style="{ width: skill.level + '%' }"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-if="data.education?.length" class="bg-white rounded-lg p-4 shadow-sm">
        <h2 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-3">教育</h2>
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
