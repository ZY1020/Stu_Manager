<template>
  <div class="login-page">
    <div class="login-copy">
      <p class="eyebrow">Campus Flow</p>
      <h1>从文档到可运行项目的学生管理系统</h1>
      <p class="lead">
        当前版本基于 Vue 3 + Element Plus + Spring Boot，后端使用内存数据模拟真实业务，适合课程设计、演示和继续扩展。
      </p>

      <div class="account-list">
        <article v-for="account in accounts" :key="account.username" class="account-card">
          <p>{{ account.role }}</p>
          <strong>{{ account.username }}</strong>
          <span>{{ account.password }}</span>
          <el-button text @click="fillAccount(account)">填入账号</el-button>
        </article>
      </div>
    </div>

    <el-card shadow="never" class="login-card">
      <div class="card-head">
        <p>系统登录</p>
        <h2>欢迎回来</h2>
      </div>

      <el-form :model="form" label-position="top" @submit.prevent="handleLogin">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" class="full-button" :loading="loading" @click="handleLogin">
          登录系统
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '../stores/auth';

const router = useRouter();
const authStore = useAuthStore();

const loading = ref(false);
const form = reactive({
  username: 'admin',
  password: 'admin123',
});

const accounts = [
  { role: '管理员', username: 'admin', password: 'admin123' },
  { role: '教务', username: 'staff', password: 'staff123' },
  { role: '教师', username: 'teacher', password: 'teacher123' },
  { role: '学生', username: 'student', password: 'student123' },
];

function fillAccount(account) {
  form.username = account.username;
  form.password = account.password;
}

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码');
    return;
  }
  loading.value = true;
  try {
    await authStore.login(form);
    router.push('/dashboard');
  } finally {
    loading.value = false;
  }
}
</script>
