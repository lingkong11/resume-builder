/**
 * Pinia 状态管理
 * 作者：Lion
 * 版本：V2.0
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authAPI, resumeAPI, interviewAPI, llmAPI } from '../api'

// ================================================================
// 用户认证 Store
// ================================================================
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('user') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || 0)

  function setAuth(data) {
    token.value = data.token
    username.value = data.username
    userId.value = data.userId
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', data.username)
    localStorage.setItem('userId', data.userId)
  }

  function logout() {
    token.value = ''
    username.value = ''
    userId.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('userId')
  }

  async function register(credentials) {
    const res = await authAPI.register(credentials)
    setAuth(res.data)
    return res.data
  }

  async function login(credentials) {
    const res = await authAPI.login(credentials)
    setAuth(res.data)
    return res.data
  }

  return { token, username, userId, setAuth, logout, register, login }
})

// ================================================================
// 简历管理 Store
// ================================================================
export const useResumeStore = defineStore('resume', () => {
  const resumes = ref([])
  const currentResume = ref(null)

  async function fetchResumes() {
    const res = await resumeAPI.list()
    resumes.value = res.data
    return res.data
  }

  async function fetchResume(id) {
    const res = await resumeAPI.get(id)
    currentResume.value = res.data
    return res.data
  }

  async function createResume(data) {
    const res = await resumeAPI.create(data)
    return res.data
  }

  async function updateResume(id, data) {
    const res = await resumeAPI.update(id, data)
    currentResume.value = res.data
    return res.data
  }

  async function deleteResume(id) {
    await resumeAPI.delete(id)
    resumes.value = resumes.value.filter(r => r.id !== id)
  }

  /** 简历优化 */
  async function optimizeResume(resumeJson, targetPosition) {
    const res = await resumeAPI.optimize(resumeJson, targetPosition)
    return res.data
  }

  /** 简历诊断评分 */
  async function scoreResume(resumeJson) {
    const res = await resumeAPI.score(resumeJson)
    return res.data
  }

  return {
    resumes,
    currentResume,
    fetchResumes,
    fetchResume,
    createResume,
    updateResume,
    deleteResume,
    optimizeResume,
    scoreResume
  }
})

// ================================================================
// 面试助手 Store
// ================================================================
export const useInterviewStore = defineStore('interview', () => {
  /** 面试问题列表 */
  const questions = ref([])
  /** 回答建议列表 */
  const answers = ref([])
  /** 当前选中的问题ID */
  const selectedQuestionId = ref(null)
  /** 加载状态 */
  const loading = ref(false)
  /** 错误信息 */
  const error = ref(null)

  /**
   * 生成面试问题
   * @param {string} resumeJson - 简历JSON
   * @param {string} targetPosition - 目标职位
   */
  async function generateQuestions(resumeJson, targetPosition) {
    loading.value = true
    error.value = null
    questions.value = []
    try {
      const res = await interviewAPI.questions(resumeJson, targetPosition)
      // 兼容LLM返回的JSON结构和Mock返回的文本
      const data = res.data.data
      if (Array.isArray(data)) {
        questions.value = data
      } else if (data && data.questions) {
        questions.value = data.questions
      }
      return questions.value
    } catch (e) {
      error.value = e.response?.data?.error || '生成面试问题失败'
      throw e
    } finally {
      loading.value = false
    }
  }

  /**
   * 生成回答建议
   * @param {string} questionsJson - 问题JSON字符串
   * @param {string} resumeJson - 简历JSON（可选）
   */
  async function generateAnswers(questionsJson, resumeJson) {
    loading.value = true
    error.value = null
    try {
      const res = await interviewAPI.answers(questionsJson, resumeJson)
      const data = res.data.data
      if (Array.isArray(data)) {
        answers.value = data
      } else if (data && data.answers) {
        answers.value = data.answers
      }
      return answers.value
    } catch (e) {
      error.value = e.response?.data?.error || '生成回答建议失败'
      throw e
    } finally {
      loading.value = false
    }
  }

  function selectQuestion(id) {
    selectedQuestionId.value = id
  }

  function clearAll() {
    questions.value = []
    answers.value = []
    selectedQuestionId.value = null
    error.value = null
  }

  return {
    questions,
    answers,
    selectedQuestionId,
    loading,
    error,
    generateQuestions,
    generateAnswers,
    selectQuestion,
    clearAll
  }
})

// ================================================================
// LLM 配置 Store
// ================================================================
export const useLlmStore = defineStore('llm', () => {
  /** 当前Provider类型 */
  const activeProvider = ref('mock')
  /** Provider可用状态 */
  const providerStatus = ref({})
  /** 可用模型列表 */
  const models = ref([])
  /** 是否已加载 */
  const loaded = ref(false)

  async function fetchConfig() {
    try {
      const res = await llmAPI.getConfig()
      activeProvider.value = res.data.activeProvider
      providerStatus.value = res.data.status
      models.value = res.data.models || []
      loaded.value = true
    } catch (e) {
      console.error('LLM配置加载失败', e)
    }
  }

  async function switchProvider(provider) {
    const res = await llmAPI.switchProvider(provider)
    if (res.data.success) {
      activeProvider.value = provider
    }
    return res.data
  }

  return {
    activeProvider,
    providerStatus,
    models,
    loaded,
    fetchConfig,
    switchProvider
  }
})
