import { reactive } from 'vue'

const TOKEN_KEY = 'admin_rbac_token'

/**
 * 简单的登录态存储：token 放 localStorage，当前用户信息放内存。
 * 演示前端使用 reactive 管理登录态，未引入 Pinia。
 */
export const auth = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: null,

  setToken(token) {
    this.token = token || ''
    if (token) {
      localStorage.setItem(TOKEN_KEY, token)
    } else {
      localStorage.removeItem(TOKEN_KEY)
    }
  },

  setUser(user) {
    this.user = user
  },

  clear() {
    this.token = ''
    this.user = null
    localStorage.removeItem(TOKEN_KEY)
  },

  /**
   * 按钮级权限判断：/auth/me 返回的 perms 里包含该标识，或者管理员通配符 *
   */
  hasPerm(perm) {
    const perms = this.user?.perms || []
    return perms.includes('*') || perms.includes(perm)
  }
})
