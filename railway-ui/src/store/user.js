import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('railway_token') || '',
    userInfo: {},
    menus: []
  }),
  actions: {
    setLoginData(data) {
      this.token = data.token
      localStorage.setItem('railway_token', data.token || '')
      this.userInfo = data.user || {}
    },
    logout() {
      this.token = ''
      localStorage.removeItem('railway_token')
      this.userInfo = {}
      this.menus = []
    }
  }
})
