import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    redirect: '/dashboard',
    component: () => import('../layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'students',
        name: 'Students',
        component: () => import('../views/Students.vue'),
        meta: { roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'grades',
        name: 'Grades',
        component: () => import('../views/Grades.vue'),
        meta: { roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('../views/Users.vue'),
        meta: { roles: ['ADMIN'] }
      },
      {
        path: 'classes',
        name: 'Classes',
        component: () => import('../views/Classes.vue'),
        meta: { roles: ['ADMIN'] }
      },
      {
        path: 'my-portal',
        name: 'StudentPortal',
        component: () => import('../views/StudentPortal.vue'),
        meta: { roles: ['STUDENT'] }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('../views/Settings.vue'),
        meta: { roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('role')

  if (to.meta.requiresAuth && !token) {
    // 需要认证但没有token，跳转到登录页
    next('/login')
  } else if (to.path === '/login' && token) {
    // 已登录用户访问登录页，跳转到首页
    const role = userRole || 'STUDENT'
    if (role === 'STUDENT') {
      next('/my-portal')
    } else {
      next('/dashboard')
    }
  } else if (to.meta.roles && to.meta.roles.length > 0) {
    // 检查角色权限
    if (to.meta.roles.includes(userRole)) {
      next()
    } else {
      // 没有权限，根据角色跳转到对应页面
      if (userRole === 'STUDENT') {
        next('/my-portal')
      } else {
        next('/dashboard')
      }
    }
  } else {
    next()
  }
})

export default router
