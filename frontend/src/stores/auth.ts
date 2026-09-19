import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { postData } from '../api'
import type { AuthData } from '../types'

const TOKEN_KEY = 'gameinsight.token'
const USER_KEY = 'gameinsight.user'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) ?? '')
  const savedUser = localStorage.getItem(USER_KEY)
  const user = ref<AuthData['user'] | null>(savedUser ? JSON.parse(savedUser) : null)
  const authenticated = computed(() => Boolean(token.value && user.value))

  async function authenticate(mode: 'login' | 'register', username: string, password: string) {
    const data = await postData<AuthData>(`/auth/${mode}`, { username, password })
    token.value = data.accessToken
    user.value = data.user
    localStorage.setItem(TOKEN_KEY, data.accessToken)
    localStorage.setItem(USER_KEY, JSON.stringify(data.user))
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, user, authenticated, authenticate, logout }
})
