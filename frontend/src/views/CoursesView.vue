<template>
  <div class="page-stack">
    <SectionCard title="课程管理" eyebrow="授课安排">
      <el-table :data="courses" stripe>
        <el-table-column prop="courseCode" label="课程编码" width="120" />
        <el-table-column prop="courseName" label="课程名称" min-width="180" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="teacherName" label="任课教师" width="120" />
        <el-table-column prop="credit" label="学分" width="100" />
      </el-table>
    </SectionCard>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import SectionCard from '../components/SectionCard.vue';
import { academicApi } from '../api/modules';

const courses = ref([]);

onMounted(async () => {
  const result = await academicApi.courses();
  courses.value = result.data;
});
</script>
