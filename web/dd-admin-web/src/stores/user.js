import { defineStore } from 'pinia'
import { login as loginApi, getMe } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null, // { id, username, nickname, email, roles }
  }),
  getters: {
    isAdmin: (state) => state.userInfo?.roles?.includes('ADMIN') || false,
  },
  actions: {
    async login(loginForm) {
      const res = await loginApi(loginForm)
      this.token = res.data.token
      this.userInfo = res.data.user
      localStorage.setItem('token', this.token)
    },
    async getInfo() {
      const res = await getMe()
      this.userInfo = res.data
    },
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
    },
  },
})
