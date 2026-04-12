/**
 * API 统一入口
 * 作者：Lion
 * 版本：V2.0
 */
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 60000, // LLM调用需要更长超时
  headers: { 'Content-Type': 'application/json' }
})

// Request interceptor — 附加JWT
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor — 401跳转登录
api.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// ================================================================
// 认证 API
// ================================================================
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data)
}

// ================================================================
// 简历管理 API
// ================================================================
export const resumeAPI = {
  list: () => api.get('/resume/list'),
  get: (id) => api.get(`/resume/${id}`),
  create: (data) => api.post('/resume', data),
  update: (id, data) => api.put(`/resume/${id}`, data),
  delete: (id) => api.delete(`/resume/${id}`),
  /**
   * 简历智能优化
   * @param {string} resumeJson - 简历JSON
   * @param {string} targetPosition - 目标职位（可选）
   */
  optimize: (resumeJson, targetPosition) => api.post('/resume/optimize', {
    resumeJson,
    targetPosition
  }),
  /**
   * 简历诊断评分
   * @param {string} resumeJson - 简历JSON
   */
  score: (resumeJson) => api.post('/resume/score', { resumeJson })
}

// ================================================================
// 面试助手 API
// ================================================================
export const interviewAPI = {
  /**
   * 生成面试问题
   * @param {string} resumeJson - 简历JSON
   * @param {string} targetPosition - 目标职位（可选）
   */
  questions: (resumeJson, targetPosition) => api.post('/interview/questions', {
    resumeJson,
    targetPosition
  }),
  /**
   * 生成回答建议
   * @param {string} questionsJson - 面试问题JSON
   * @param {string} resumeJson - 简历JSON（可选）
   */
  answers: (questionsJson, resumeJson) => api.post('/interview/answers', {
    questionsJson,
    resumeJson
  })
}

// ================================================================
// LLM 配置 API
// ================================================================
export const llmAPI = {
  /** 获取当前LLM配置和Provider状态 */
  getConfig: () => api.get('/llm/config'),
  /** 获取可用模型列表 */
  getModels: () => api.get('/llm/models'),
  /**
   * 切换Provider
   * @param {string} provider - openai / deepseek / mock
   * @param {string} model - 模型名（可选）
   */
  switchProvider: (provider, model) => api.put('/llm/config', { provider, model })
}

// ================================================================
// 分享 API
// ================================================================
export const shareAPI = {
  create: (resumeId) => api.post(`/resume/${resumeId}/share`),
  view: (token) => api.get(`/share/${token}`)
}

// ================================================================
// 模板 API
// ================================================================
export const templateAPI = {
  list: () => api.get('/templates'),
  get: (name) => api.get(`/templates/${name}`)
}

// ================================================================
// 文件存储 API（MinIO）
// ================================================================
/**
 * 注意：文件上传使用 FormData + multipart/form-data，
 * 所以这里单独定义，不用默认的 JSON axios 实例。
 */
export const fileAPI = {
  /**
   * 上传简历 PDF 到 MinIO
   * @param {File} file - PDF 文件
   * @param {number|null} resumeId - 关联的简历ID（可选）
   * @returns {Promise} { success, objectName, previewUrl, fileName, fileSize }
   */
  upload: (file, resumeId = null) => {
    const formData = new FormData()
    formData.append('file', file)
    if (resumeId) formData.append('resumeId', resumeId)
    return api.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  /**
   * 获取简历 PDF 预览 URL
   * @param {number} resumeId
   */
  preview: (resumeId) => api.get(`/file/${resumeId}/preview`),
  /**
   * 获取简历 PDF 下载 URL
   * @param {number} resumeId
   */
  download: (resumeId) => api.get(`/file/${resumeId}/download`)
}

export default api
