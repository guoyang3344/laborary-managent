import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'laboratory',
        name: 'Laboratory',
        component: () => import('@/views/laboratory/index.vue'),
        meta: { title: '实验室管理' }
      },
      {
        path: 'equipment',
        name: 'Equipment',
        component: () => import('@/views/equipment/index.vue'),
        meta: { title: '设备管理' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'approval',
        name: 'Approval',
        component: () => import('@/views/approval/index.vue'),
        meta: { title: '预约审批' }
      },
      {
        path: 'usage-record',
        name: 'UsageRecord',
        component: () => import('@/views/usage-record/index.vue'),
        meta: { title: '使用记录' }
      },
      {
        path: 'violation',
        name: 'Violation',
        component: () => import('@/views/violation/index.vue'),
        meta: { title: '违规记录' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '统计分析' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 实验室预约管理系统' : '实验室预约管理系统'
  const userStore = useUserStore()
  if (to.path === '/login') {
    if (userStore.userInfo) {
      next('/')
    } else {
      next()
    }
  } else {
    if (userStore.userInfo) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
