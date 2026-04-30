import Vue from 'vue'
import VueRouter from 'vue-router'
import Layout from '@/layout'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index'),
        meta: { title: '数据概览', icon: 'el-icon-data-analysis' }
      },
      {
        path: 'department',
        name: 'Department',
        component: () => import('@/views/department/index'),
        meta: { title: '部门管理', icon: 'el-icon-office-building' }
      },
      {
        path: 'position',
        name: 'Position',
        component: () => import('@/views/position/index'),
        meta: { title: '职位管理', icon: 'el-icon-suitcase' }
      },
      {
        path: 'resume',
        name: 'Resume',
        component: () => import('@/views/resume/index'),
        meta: { title: '简历库', icon: 'el-icon-document' }
      },
      {
        path: 'screening',
        name: 'Screening',
        component: () => import('@/views/screening/index'),
        meta: { title: '筛选评估', icon: 'el-icon-search' }
      },
      {
        path: 'interview',
        name: 'Interview',
        component: () => import('@/views/interview/index'),
        meta: { title: '面试管理', icon: 'el-icon-chat-dot-round' }
      },
      {
        path: 'offer',
        name: 'Offer',
        component: () => import('@/views/offer/index'),
        meta: { title: 'Offer管理', icon: 'el-icon-message' }
      },
      {
        path: 'onboarding',
        name: 'Onboarding',
        component: () => import('@/views/onboarding/index'),
        meta: { title: '入职办理', icon: 'el-icon-user' }
      },
      {
        path: 'report',
        name: 'Report',
        component: () => import('@/views/report/index'),
        meta: { title: '招聘报表', icon: 'el-icon-pie-chart' }
      }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
