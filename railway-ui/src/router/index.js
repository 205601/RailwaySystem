import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: Layout,
    redirect: '/system',
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { requiresAuth: true } },
      { path: 'system', component: () => import('../views/SystemManage.vue'), meta: { requiresAuth: true } },
      { path: 'equipment', component: () => import('../views/EquipmentManage.vue'), meta: { requiresAuth: true } },
      { path: 'safety', component: () => import('../views/SafetyManage.vue'), meta: { requiresAuth: true } },
      { path: 'dispatch', component: () => import('../views/DispatchManage.vue'), meta: { requiresAuth: true } },
      { path: 'repair', component: () => import('../views/RepairManage.vue'), meta: { requiresAuth: true } },
      { path: 'scrap', component: () => import('../views/ScrapManage.vue'), meta: { requiresAuth: true } },
      { path: 'schedule', component: () => import('../views/ScheduleManage.vue'), meta: { requiresAuth: true } },
      { path: 'notice', component: () => import('../views/NoticeManage.vue'), meta: { requiresAuth: true } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('railway_token')
  if (to.path === '/login' && token) {
    return '/system'
  }
  if (to.matched.some((record) => record.meta.requiresAuth) && !token) {
    return '/login'
  }
  return true
})

export default router
