<template>
  <div class="page-stack">
    <SectionCard title="班级管理" eyebrow="结构维护">
      <div class="snapshot-grid">
        <article v-for="item in classes" :key="item.id" class="snapshot-card">
          <p>{{ item.grade }} 级</p>
          <strong>{{ item.className }}</strong>
          <span>{{ item.major }}</span>
          <small>班主任：{{ item.teacherName }} · 人数：{{ item.studentCount }}</small>
        </article>
      </div>
    </SectionCard>

    <SectionCard title="班级明细" eyebrow="班级台账">
      <el-table :data="classes" stripe>
        <el-table-column prop="className" label="班级名称" min-width="180" />
        <el-table-column prop="grade" label="年级" width="120" />
        <el-table-column prop="major" label="专业" min-width="160" />
        <el-table-column prop="teacherName" label="班主任" width="140" />
        <el-table-column prop="studentCount" label="学生人数" width="120" />
      </el-table>
    </SectionCard>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import SectionCard from '../components/SectionCard.vue';
import { academicApi } from '../api/modules';

const classes = ref([]);

onMounted(async () => {
  const result = await academicApi.classes();
  classes.value = result.data;
});
</script>
