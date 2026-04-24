import { createRouter, createWebHistory } from 'vue-router';

const LoginView = () => import('../views/LoginView.vue');
const MainLayout = () => import('../layouts/MainLayout.vue');
const DashboardView = () => import('../views/DashboardView.vue');
const StudentsView = () => import('../views/StudentsView.vue');
const ClassesView = () => import('../views/ClassesView.vue');
const TeachersView = () => import('../views/TeachersView.vue');
const CoursesView = () => import('../views/CoursesView.vue');
const ScoresView = () => import('../views/ScoresView.vue');

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: {
      public: true,
      title: '登录',
    },
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView,
        meta: { title: '总览看板', permission: 'dashboard:view' },
      },
      {
        path: 'students',
        name: 'students',
        component: StudentsView,
        meta: { title: '学生信息', permission: 'student:view' },
      },
      {
        path: 'classes',
        name: 'classes',
        component: ClassesView,
        meta: { title: '班级管理', permission: 'class:view' },
      },
      {
        path: 'teachers',
        name: 'teachers',
        component: TeachersView,
        meta: { title: '教师管理', permission: 'teacher:view' },
      },
      {
        path: 'courses',
        name: 'courses',
        component: CoursesView,
        meta: { title: '课程管理', permission: 'course:view' },
      },
      {
        path: 'scores',
        name: 'scores',
        component: ScoresView,
        meta: { title: '成绩管理', permission: 'score:view' },
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to) => {
  const token = localStorage.getItem('sms-token');
  const userRaw = localStorage.getItem('sms-user');
  const user = userRaw ? JSON.parse(userRaw) : null;
  const permissions = user?.permissions || [];

  document.title = `${to.meta.title || '学生信息管理系统'} - 学生信息管理系统`;

  if (to.meta.public) {
    if (token && to.path === '/login') {
      return '/dashboard';
    }
    return true;
  }

  if (!token) {
    return '/login';
  }

  if (to.meta.permission && !permissions.includes(to.meta.permission)) {
    const fallback = routes[1].children.find((route) => permissions.includes(route.meta.permission));
    return fallback ? `/${fallback.path}` : '/login';
  }

  return true;
});

export default router;
