<template>
  <!-- 面试助手面板 -->
  <div class="bg-white border-l border-gray-200 w-96 flex flex-col h-full">

    <!-- 面板头部 -->
    <div class="px-4 py-3 border-b border-gray-200 flex items-center justify-between">
      <div>
        <h3 class="font-semibold text-gray-800 text-sm">🎯 面试助手</h3>
        <p class="text-xs text-gray-400 mt-0.5">基于简历智能生成</p>
      </div>
      <button @click="$emit('close')" class="text-gray-400 hover:text-gray-600">
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
        </svg>
      </button>
    </div>

    <!-- 目标职位 -->
    <div class="px-4 py-3 border-b border-gray-100">
      <input v-model="targetPosition" placeholder="输入目标职位（可选，影响问题方向）"
             class="w-full px-3 py-2 text-sm border border-gray-200 rounded-lg outline-none focus:ring-2 focus:ring-purple-500">
    </div>

    <!-- 操作按钮 -->
    <div class="px-4 py-3 border-b border-gray-100 flex space-x-2">
      <button @click="generateQuestions"
              :disabled="interviewStore.loading || !hasResumeData"
              class="flex-1 py-2 text-xs bg-purple-50 text-purple-600 rounded-lg hover:bg-purple-100 transition-colors disabled:opacity-50 flex items-center justify-center space-x-1">
        <span v-if="interviewStore.loading" class="animate-spin w-3 h-3 border-1.5 border-purple-500 border-t-transparent rounded-full"></span>
        <span>🎯 生成面试题</span>
      </button>
      <button @click="generateAnswers"
              :disabled="interviewStore.loading || interviewStore.questions.length === 0"
              class="flex-1 py-2 text-xs bg-emerald-50 text-emerald-600 rounded-lg hover:bg-emerald-100 transition-colors disabled:opacity-50 flex items-center justify-center space-x-1">
        <span>💡 回答建议</span>
      </button>
    </div>

    <!-- 加载状态 -->
    <div v-if="interviewStore.loading" class="flex-1 flex items-center justify-center">
      <div class="text-center">
        <div class="w-8 h-8 border-2.5 border-purple-500 border-t-transparent rounded-full animate-spin mx-auto mb-2"></div>
        <p class="text-xs text-gray-400">正在生成...</p>
      </div>
    </div>

    <!-- 错误提示 -->
    <div v-else-if="interviewStore.error" class="mx-4 my-3 p-3 bg-red-50 rounded-lg">
      <p class="text-xs text-red-600">{{ interviewStore.error }}</p>
    </div>

    <!-- 面试问题列表 -->
    <div v-else-if="interviewStore.questions.length > 0" class="flex-1 overflow-y-auto">
      <div class="px-4 py-2 bg-gray-50 border-b border-gray-100">
        <span class="text-xs text-gray-500">共 {{ interviewStore.questions.length }} 题</span>
      </div>

      <div v-for="(q, idx) in interviewStore.questions" :key="q.id || idx"
           class="px-4 py-3 border-b border-gray-100 hover:bg-gray-50 transition-colors">

        <!-- 问题标签 -->
        <div class="flex items-center space-x-2 mb-2">
          <span class="px-1.5 py-0.5 text-xs rounded"
                :class="categoryClass(q.category)">{{ q.category || '通用' }}</span>
          <span class="px-1.5 py-0.5 text-xs rounded"
                :class="difficultyClass(q.difficulty)">
            {{ difficultyLabel[q.difficulty] || q.difficulty }}
          </span>
          <span v-if="q.frequency === 'high'" class="text-xs text-red-500">🔥 高频</span>
        </div>

        <!-- 问题内容 -->
        <p class="text-sm text-gray-800 font-medium leading-snug">{{ idx + 1 }}. {{ q.question }}</p>

        <!-- 展开回答 -->
        <div v-if="interviewStore.answers[idx]"
             class="mt-2 p-3 bg-purple-50 rounded-lg text-xs text-gray-600 leading-relaxed">
          <p class="font-semibold text-purple-700 mb-1">💡 参考回答</p>
          <pre class="whitespace-pre-wrap font-sans">{{ interviewStore.answers[idx] }}</pre>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="flex-1 flex items-center justify-center">
      <div class="text-center px-6">
        <div class="text-3xl mb-3">🎯</div>
        <p class="text-sm text-gray-500">点击上方按钮生成面试问题</p>
        <p class="text-xs text-gray-400 mt-1">基于简历内容智能预测HR问题</p>
      </div>
    </div>

    <!-- 全局提示 -->
    <div class="px-4 py-3 border-t border-gray-100 bg-gray-50">
      <p class="text-xs text-gray-400">💡 建议：先用STAR法则组织回答，突出个人贡献</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useInterviewStore } from '../stores'

const props = defineProps({
  /** 简历JSON字符串 */
  resumeJson: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['close'])

const interviewStore = useInterviewStore()
const targetPosition = ref('')

/** 是否有简历数据 */
const hasResumeData = computed(() => {
  return props.resumeJson && props.resumeJson.length > 50
})

/**
 * 生成面试问题
 */
async function generateQuestions() {
  if (!hasResumeData.value) {
    alert('请先确保简历有内容')
    return
  }

  // 先生成问题
  const questions = await interviewStore.generateQuestions(
    props.resumeJson,
    targetPosition.value
  )

  // 生成问题后自动生成回答建议
  if (questions && questions.length > 0) {
    const questionsJson = JSON.stringify({ questions })
    await interviewStore.generateAnswers(questionsJson, props.resumeJson)
  }
}

/**
 * 重新生成回答建议（当前问题的）
 */
async function generateAnswers() {
  if (interviewStore.questions.length === 0) return

  const questionsJson = JSON.stringify({ questions: interviewStore.questions })
  const answers = await interviewStore.generateAnswers(questionsJson, props.resumeJson)

  // 将回答与问题关联显示
  if (Array.isArray(answers)) {
    answers.forEach((ans, idx) => {
      // 兼容不同格式：直接是文本，或包含sampleAnswer字段
      interviewStore.answers[idx] = typeof ans === 'string'
        ? ans
        : (ans.sampleAnswer || ans.answer || ans.framework || JSON.stringify(ans))
    })
  }
}

/** 分类颜色 */
function categoryClass(cat) {
  const map = {
    '项目经历': 'bg-blue-100 text-blue-700',
    '技术能力': 'bg-green-100 text-green-700',
    '行为面试': 'bg-yellow-100 text-yellow-700',
    '职业发展': 'bg-purple-100 text-purple-700'
  }
  return map[cat] || 'bg-gray-100 text-gray-600'
}

/** 难度颜色 */
function difficultyClass(diff) {
  const map = {
    easy: 'bg-green-50 text-green-600',
    medium: 'bg-yellow-50 text-yellow-600',
    hard: 'bg-red-50 text-red-600'
  }
  return map[diff] || 'bg-gray-100 text-gray-600'
}

const difficultyLabel = {
  easy: '简单',
  medium: '中等',
  hard: '困难'
}
</script>
