import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘' },
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', role: 'ADMIN' },
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('@/views/role/index.vue'),
        meta: { title: '角色管理', role: 'ADMIN' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (to.path === '/login') {
    // 已登录则跳到首页
    if (userStore.token) {
      next('/')
    } else {
      next()
    }
    return
  }

  // 未登录跳转登录页
  if (!userStore.token) {
    next('/login')
    return
  }

  // 已有 token 但没有用户信息，获取用户信息
  if (!userStore.userInfo) {
    try {
      await userStore.getInfo()
    } catch (e) {
      userStore.logout()
      next('/login')
      return
    }
  }

  // 检查角色权限
  if (to.meta.role && !userStore.userInfo?.roles?.includes(to.meta.role)) {
    next('/dashboard')
    return
  }

  next()
})

export default router
