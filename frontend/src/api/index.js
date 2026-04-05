import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// Request interceptor — attach JWT
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Response interceptor — handle 401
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

// Auth
export const authAPI = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data)
}

// Resume
export const resumeAPI = {
  list: () => api.get('/resume/list'),
  get: (id) => api.get(`/resume/${id}`),
  create: (data) => api.post('/resume', data),
  update: (id, data) => api.put(`/resume/${id}`, data),
  delete: (id) => api.delete(`/resume/${id}`)
}

// Share
export const shareAPI = {
  create: (resumeId) => api.post(`/resume/${resumeId}/share`),
  view: (token) => api.get(`/share/${token}`)
}

// Templates
export const templateAPI = {
  list: () => api.get('/templates'),
  get: (name) => api.get(`/templates/${name}`)
}

// AI
export const aiAPI = {
  generate: (position) => api.post('/ai/generate', { position }),
  polish: (content) => api.post('/ai/polish', { content })
}

export default api
