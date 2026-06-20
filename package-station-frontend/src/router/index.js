import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'ADMIN' },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '数据概览' } },
      { path: 'inbound', name: 'PackageInbound', component: () => import('@/views/admin/PackageInbound.vue'), meta: { title: '包裹入库' } },
      { path: 'packages', name: 'PackageList', component: () => import('@/views/admin/PackageList.vue'), meta: { title: '包裹列表' } },
      { path: 'outbound', name: 'PackageOutbound', component: () => import('@/views/admin/PackageOutbound.vue'), meta: { title: '出库管理' } },
      { path: 'users', name: 'UserManage', component: () => import('@/views/admin/UserManage.vue'), meta: { title: '用户管理' } },
      { path: 'couriers', name: 'CourierManage', component: () => import('@/views/admin/CourierManage.vue'), meta: { title: '快递公司' } },
      { path: 'logs', name: 'OperationLog', component: () => import('@/views/admin/OperationLog.vue'), meta: { title: '操作日志' } }
    ]
  },
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    meta: { requiresAuth: true },
    redirect: '/home',
    children: [
      { path: 'home', name: 'UserHome', component: () => import('@/views/user/Home.vue'), meta: { title: '首页' } },
      { path: 'query', name: 'PackageQuery', component: () => import('@/views/user/PackageQuery.vue'), meta: { title: '包裹查询' } },
      { path: 'history', name: 'PickupHistory', component: () => import('@/views/user/PickupHistory.vue'), meta: { title: '取件记录' } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/user/Profile.vue'), meta: { title: '个人中心' } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.public) {
    if (userStore.isLoggedIn && to.path === '/login') {
      next(userStore.isAdmin ? '/admin/dashboard' : '/home')
    } else {
      next()
    }
    return
  }
  if (!userStore.isLoggedIn) {
    next('/login')
    return
  }
  if (to.meta.role === 'ADMIN' && !userStore.isAdmin) {
    next('/home')
    return
  }
  if (to.path.startsWith('/admin') && !userStore.isAdmin) {
    next('/home')
    return
  }
  next()
})

export default router
