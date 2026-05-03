import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => {
    let savedUserInfo = {}
    try {
      const stored = localStorage.getItem('railway_user')
      if (stored) savedUserInfo = JSON.parse(stored)
    } catch (e) {}
    return {
      token: localStorage.getItem('railway_token') || '',
      userInfo: savedUserInfo,
      menus: []
    }
  },
  actions: {
    setLoginData(data) {
      this.token = data.token
      localStorage.setItem('railway_token', data.token || '')
      this.userInfo = data.user || {}
      localStorage.setItem('railway_user', JSON.stringify(this.userInfo))
    },
    logout() {
      this.token = ''
      localStorage.removeItem('railway_token')
      this.userInfo = {}
      localStorage.removeItem('railway_user')
      this.menus = []
    }
  }
})
