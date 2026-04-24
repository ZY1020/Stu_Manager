<template>
  <div class="page-stack">
    <section class="hero-panel">
      <div>
        <p class="eyebrow">总览看板</p>
        <h1>教学管理全景一屏掌握</h1>
        <p class="hero-text">
          当前看板会根据登录角色裁剪数据范围，管理员看到全局，教师聚焦所带班级，学生只查看个人相关信息。
        </p>
      </div>
      <div class="hero-badges">
        <span>角色隔离</span>
        <span>接口联调</span>
        <span>内存数据</span>
      </div>
    </section>

    <div class="metric-grid">
      <article v-for="item in overview.metrics" :key="item.label" class="metric-card">
        <p>{{ item.label }}</p>
        <strong>{{ item.value }}</strong>
        <span>{{ item.hint }}</span>
        <small>{{ item.trend }}</small>
      </article>
    </div>

    <div class="dashboard-grid">
      <SectionCard title="待办事项" eyebrow="推进">
        <div class="list-stack">
          <article v-for="task in overview.tasks" :key="task.title" class="list-item">
            <div>
              <strong>{{ task.title }}</strong>
              <p>{{ task.owner }} · 截止 {{ task.dueDate }}</p>
            </div>
            <el-tag>{{ task.status }}</el-tag>
          </article>
        </div>
      </SectionCard>

      <SectionCard title="系统公告" eyebrow="提醒">
        <div class="list-stack">
          <article v-for="notice in overview.announcements" :key="notice.title" class="notice-item">
            <div>
              <strong>{{ notice.title }}</strong>
              <p>{{ notice.content }}</p>
            </div>
            <span>{{ notice.publishTime }}</span>
          </article>
        </div>
      </SectionCard>
    </div>

    <div class="dashboard-grid">
      <SectionCard title="成绩等级分布" eyebrow="统计">
        <div class="bar-list">
          <div v-for="item in overview.scoreDistribution" :key="item.label" class="bar-row">
            <span>{{ item.label }}</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: `${calcBarWidth(item.value, overview.scoreDistribution)}%` }" />
            </div>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </SectionCard>

      <SectionCard title="专业分布" eyebrow="结构">
        <div class="bar-list alt">
          <div v-for="item in overview.enrollmentFlow" :key="item.label" class="bar-row">
            <span>{{ item.label }}</span>
            <div class="bar-track">
              <div class="bar-fill alt" :style="{ width: `${calcBarWidth(item.value, overview.enrollmentFlow)}%` }" />
            </div>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </SectionCard>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue';
import { dashboardApi } from '../api/modules';
import SectionCard from '../components/SectionCard.vue';

const overview = reactive({
  metrics: [],
  tasks: [],
  announcements: [],
  scoreDistribution: [],
  enrollmentFlow: [],
});

onMounted(async () => {
  const result = await dashboardApi.overview();
  Object.assign(overview, result.data);
});

function calcBarWidth(value, list) {
  const max = Math.max(...list.map((item) => Number(item.value || 0)), 1);
  return (Number(value || 0) / max) * 100;
}
</script>
