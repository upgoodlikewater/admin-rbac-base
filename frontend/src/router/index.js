import { createRouter, createWebHashHistory } from 'vue-router'
import { auth } from '../store/auth'
import { getMe } from '../api/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layout/Layout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'Home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
      { path: 'system/user', name: 'User', component: () => import('../views/UserView.vue'), meta: { title: '用户管理' } },
      { path: 'system/role', name: 'Role', component: () => import('../views/RoleView.vue'), meta: { title: '角色管理' } },
      { path: 'system/menu', name: 'Menu', component: () => import('../views/MenuView.vue'), meta: { title: '菜单管理' } },
      { path: 'system/dept', name: 'Dept', component: () => import('../views/DeptView.vue'), meta: { title: '部门管理' } },
      { path: 'system/dict', name: 'Dict', component: () => import('../views/DictView.vue'), meta: { title: '字典管理' } },
      { path: 'system/log', name: 'Log', component: () => import('../views/LogView.vue'), meta: { title: '操作日志' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 全局前置守卫：没 token 去登录页；有 token 但还没拉过用户信息就先调 /auth/me
router.beforeEach(async (to) => {
  if (to.meta.public) {
    return true
  }
  if (!auth.token) {
    return '/login'
  }
  if (!auth.user) {
    try {
      const me = await getMe()
      auth.setUser(me)
    } catch (e) {
      auth.clear()
      return '/login'
    }
  }
  return true
})

export default router
