<template>
  <div class="p-8 text-sm bg-gray-50">
    <div class="text-center mb-8">
      <h1 class="text-3xl font-extralight tracking-[0.2em] text-gray-900 uppercase">{{ data.basicInfo.name || '你的名字' }}</h1>
      <div class="w-12 h-px bg-gray-300 mx-auto my-3"></div>
      <p class="text-xs tracking-widest text-gray-400 uppercase">{{ data.basicInfo.position || '目标职位' }}</p>
      <div class="flex justify-center gap-6 mt-4 text-xs text-gray-400">
        <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
        <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
        <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
      </div>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-8">
      <p class="text-gray-500 text-center text-xs leading-6 max-w-md mx-auto">{{ data.basicInfo.summary }}</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-gray-300 uppercase mb-4 text-center">经历</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-5 text-center">
        <h3 class="font-medium text-gray-800">{{ exp.company }}</h3>
        <p class="text-xs text-gray-400 mt-0.5">{{ exp.position }}</p>
        <p class="text-xs text-gray-300 mt-0.5">{{ exp.startDate }} - {{ exp.endDate }}</p>
        <p class="mt-2 text-xs text-gray-500 whitespace-pre-line leading-5 text-left max-w-md mx-auto">{{ exp.description }}</p>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-gray-300 uppercase mb-4 text-center">项目</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-5 text-center">
        <h3 class="font-medium text-gray-800">{{ proj.name }}</h3>
        <p class="text-xs text-gray-400 mt-0.5">{{ proj.role }} · {{ proj.technologies }}</p>
        <p class="mt-2 text-xs text-gray-500 whitespace-pre-line leading-5 text-left max-w-md mx-auto">{{ proj.description }}</p>
      </div>
    </div>

    <div v-if="data.skills?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-gray-300 uppercase mb-4 text-center">技能</h2>
      <div class="flex flex-wrap justify-center gap-3">
        <span v-for="(skill, idx) in data.skills" :key="idx"
              class="px-3 py-1 bg-white border border-gray-200 rounded-full text-xs text-gray-600">
          {{ skill.name }}
        </span>
      </div>
    </div>

    <div v-if="data.education?.length" class="mb-8">
      <h2 class="text-xs tracking-[0.3em] text-gray-300 uppercase mb-4 text-center">教育</h2>
      <div v-for="(edu, idx) in data.education" :key="idx" class="mb-2 text-center">
        <p class="text-gray-700 text-xs">{{ edu.school }}</p>
        <p class="text-gray-400 text-xs">{{ edu.major }} · {{ edu.degree }} · {{ edu.startDate }} - {{ edu.endDate }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({ data: Object, theme: String })
</script>
