import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import BasicLayout from '@/layouts/BasicLayout.vue'

/**
 * 路由表
 * meta.public  : 不需要登录
 * meta.role    : 限定角色（TEACHER / STUDENT）
 * meta.title   : 页面标题
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: BasicLayout,
    redirect: '/courses',
    children: [
      {
        path: 'courses',
        name: 'CourseList',
        component: () => import('@/views/CourseList.vue'),
        meta: { title: '课程广场' }
      },
      {
        path: 'my',
        name: 'MyLearning',
        component: () => import('@/views/MyLearning.vue'),
        meta: { title: '我的学习' }
      },
      {
        path: 'courses/:id',
        name: 'CourseDetail',
        component: () => import('@/views/CourseDetail.vue'),
        meta: { title: '课程详情' }
      },
      {
        path: 'courses/:id/lesson/:lessonId',
        name: 'LessonPlayer',
        component: () => import('@/views/LessonPlayer.vue'),
        meta: { title: '视频学习' }
      },
      {
        path: 'homeworks/:id',
        name: 'HomeworkDetail',
        component: () => import('@/views/HomeworkDetail.vue'),
        meta: { title: '作业详情' }
      },
      {
        path: 'homeworks/:id/submits',
        name: 'HomeworkGrade',
        component: () => import('@/views/HomeworkGrade.vue'),
        meta: { title: '作业批改', role: 'TEACHER' }
      },
      {
        path: 'quizzes/:id/take',
        name: 'QuizTake',
        component: () => import('@/views/QuizTake.vue'),
        meta: { title: '在线测试' }
      },
      {
        path: 'quizzes/:id/result',
        name: 'QuizResult',
        component: () => import('@/views/QuizResult.vue'),
        meta: { title: '测试成绩' }
      },
      {
        path: 'teacher/courses/:id/edit',
        name: 'CourseEdit',
        component: () => import('@/views/CourseEdit.vue'),
        meta: { title: '课程管理', role: 'TEACHER' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/courses'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 在线课程学习系统` : '在线课程学习系统'

  const token = localStorage.getItem('token')
  if (to.meta.public) {
    // 已登录还去登录页，直接回首页
    return token && to.name === 'Login' ? { path: '/courses' } : true
  }
  if (!token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 角色校验
  if (to.meta.role) {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (user?.role !== to.meta.role) {
      ElMessage.warning('没有权限访问该页面')
      return { path: '/courses' }
    }
  }
  return true
})

export default router
