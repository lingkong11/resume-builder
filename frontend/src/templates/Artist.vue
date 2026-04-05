<template>
  <div class="p-8 text-sm bg-gray-950 text-gray-100">
    <div class="mb-6 flex items-center space-x-4">
      <div class="w-14 h-14 bg-green-500 rounded-full flex items-center justify-center text-xl font-bold text-gray-950">
        {{ data.basicInfo.name?.charAt(0) || '?' }}
      </div>
      <div>
        <h1 class="text-2xl font-bold text-green-400 font-mono">{{ data.basicInfo.name || '你的名字' }}</h1>
        <p class="text-gray-400 font-mono text-xs">{{ data.basicInfo.position || '目标职位' }}</p>
      </div>
    </div>
    <div class="flex flex-wrap gap-3 text-xs text-gray-400 font-mono mb-6 pb-4 border-b border-gray-800">
      <span v-if="data.basicInfo.email">{{ data.basicInfo.email }}</span>
      <span v-if="data.basicInfo.phone">{{ data.basicInfo.phone }}</span>
      <span v-if="data.basicInfo.location">{{ data.basicInfo.location }}</span>
      <span v-if="data.basicInfo.website">{{ data.basicInfo.website }}</span>
    </div>

    <div v-if="data.basicInfo.summary" class="mb-6">
      <h2 class="text-green-400 font-mono text-xs font-bold mb-2">&gt; 个人简介</h2>
      <p class="text-gray-300 leading-5 font-mono text-xs">{{ data.basicInfo.summary }}</p>
    </div>

    <div v-if="data.experiences?.length" class="mb-6">
      <h2 class="text-green-400 font-mono text-xs font-bold mb-3">&gt; 工作经历</h2>
      <div v-for="(exp, idx) in data.experiences" :key="idx" class="mb-4 pl-3 border-l-2 border-green-500/50">
        <h3 class="font-bold text-gray-200 font-mono">{{ exp.company }}</h3>
        <p class="text-xs text-gray-500 font-mono">{{ exp.position }} · {{ exp.startDate }} - {{ exp.endDate }}</p>
        <p class="mt-1 text-xs text-gray-400 whitespace-pre-line leading-5 font-mono">{{ exp.description }}</p>
      </div>
    </div>

    <div v-if="data.projects?.length" class="mb-6">
      <h2 class="text-green-400 font-mono text-xs font-bold mb-3">&gt; 项目经历</h2>
      <div v-for="(proj, idx) in data.projects" :key="idx" class="mb-4 pl-3 border-l-2 border-yellow-500/50">
        <h3 class="font-bold text-gray-200 font-mono">{{ proj.name }}</h3>
        <p class="text-xs text-gray-500 font-mono">{{ proj.role }} · {{ proj.technologies }}</p>
        <p class="mt-1 text-xs text-gray-400 whitespace-pre-line leading-5 font-mono">{{ proj.description }}</p>
      </div>
    </div>

    <div v-if="data.skills?.length" class="mb-6">
      <h2 class="text-green-400 font-mono text-xs font-bold mb-3">&gt; 技能树</h2>
      <div class="grid grid-cols-2 gap-2">
        <div v-for="(skill, idx) in data.skills" :key="idx" class="text-xs font-mono">
          <span class="text-gray-300">{{ skill.name }}</span>
          <span class="text-gray-600 ml-2">{{ '█'.repeat(Math.floor(skill.level / 10)) }}{{ '░'.repeat(10 - Math.floor(skill.level / 10)) }}</span>
        </div>
      </div>
    </div>

    <div v-if="data.education?.length" class="mb-6">
      <h2 class="text-green-400 font-mono text-xs font-bold mb-3">&gt; 教育经历</h2>
      <div v-for="(edu, idx) in data.education" :key="idx" class="mb-2 text-xs font-mono">
        <span class="text-gray-200">{{ edu.school }}</span>
        <span class="text-gray-600 ml-2">{{ edu.major }} · {{ edu.degree }}</span>
        <span class="text-gray-600 ml-2">{{ edu.startDate }} - {{ edu.endDate }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({ data: Object, theme: String })
</script>
