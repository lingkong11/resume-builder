import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authAPI, resumeAPI } from '../api'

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

  return { resumes, currentResume, fetchResumes, fetchResume, createResume, updateResume, deleteResume }
})
