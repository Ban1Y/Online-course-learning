import { defineStore } from 'pinia'
import { login as loginApi, getMe } from '@/api/auth'
import { TOKEN_KEY, USER_KEY } from '@/api/request'

/**
 * 用户状态：token 与用户信息同步存 localStorage，
 * 刷新页面后不用重新登录。
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),

  getters: {
    isLogin: (state) => !!state.token,
    isTeacher: (state) => state.user?.role === 'TEACHER',
    isStudent: (state) => state.user?.role === 'STUDENT',
    displayName: (state) => state.user?.realName || state.user?.username || '未登录',
    roleText: (state) => (state.user?.role === 'TEACHER' ? '教师' : '学生')
  },

  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.user = data.user
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data.user))
      return data.user
    },

    /** 刷新页面后校正一次用户信息（token 失效会在拦截器里跳登录） */
    async fetchMe() {
      const user = await getMe()
      this.user = user
      localStorage.setItem(USER_KEY, JSON.stringify(user))
      return user
    },

    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
