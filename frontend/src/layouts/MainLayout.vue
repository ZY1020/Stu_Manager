<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand-block">
        <p>Student Hub</p>
        <h1>学生信息管理系统</h1>
        <span>前后端联调演示版</span>
      </div>

      <nav class="menu-list">
        <RouterLink
          v-for="item in visibleMenus"
          :key="item.path"
          :to="item.path"
          class="menu-item"
          active-class="is-active"
        >
          <div>
            <strong>{{ item.title }}</strong>
            <small>{{ item.caption }}</small>
          </div>
        </RouterLink>
      </nav>

      <div class="sidebar-footer">
        <span>{{ roleLabel }}</span>
        <small>{{ authStore.user?.displayName }}</small>
      </div>
    </aside>

    <main class="main-panel">
      <header class="topbar">
        <div>
          <p class="eyebrow">当前账号</p>
          <h2>{{ authStore.user?.displayName }}</h2>
        </div>
        <div class="topbar-actions">
          <el-tag effect="dark" class="role-tag">{{ roleLabel }}</el-tag>
          <el-button plain @click="handleLogout">退出登录</el-button>
        </div>
      </header>

      <section class="content-area">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import { useRouter, RouterLink, RouterView } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

const menus = [
  { path: '/dashboard', title: '总览看板', caption: '系统状态与关键指标', permission: 'dashboard:view' },
  { path: '/students', title: '学生信息', caption: '学生档案维护与查询', permission: 'student:view' },
  { path: '/classes', title: '班级管理', caption: '班级与归属结构', permission: 'class:view' },
  { path: '/teachers', title: '教师管理', caption: '师资信息与分配', permission: 'teacher:view' },
  { path: '/courses', title: '课程管理', caption: '课程与授课安排', permission: 'course:view' },
  { path: '/scores', title: '成绩管理', caption: '成绩录入与统计', permission: 'score:view' },
];

const visibleMenus = computed(() =>
  menus.filter((item) => authStore.permissions.includes(item.permission)),
);

const roleLabel = computed(() => {
  const roleMap = {
    ADMIN: '系统管理员',
    STAFF: '教务老师',
    TEACHER: '任课教师',
    STUDENT: '学生账号',
  };
  return roleMap[authStore.user?.role] || '访客';
});

async function handleLogout() {
  await authStore.logout();
  router.push('/login');
}
</script>
