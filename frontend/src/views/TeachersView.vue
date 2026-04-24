<template>
  <div class="page-stack">
    <SectionCard title="教师信息管理" eyebrow="师资概览">
      <el-table :data="teachers" stripe>
        <el-table-column prop="teacherNo" label="教师编号" width="130" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="title" label="职称" width="110" />
        <el-table-column prop="phone" label="联系方式" width="150" />
        <el-table-column label="负责班级" min-width="180">
          <template #default="{ row }">
            {{ resolveClassNames(row.classIds).join(' / ') }}
          </template>
        </el-table-column>
        <el-table-column label="任教课程" min-width="180">
          <template #default="{ row }">
            {{ resolveCourseNames(row.courseIds).join(' / ') }}
          </template>
        </el-table-column>
      </el-table>
    </SectionCard>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import SectionCard from '../components/SectionCard.vue';
import { academicApi } from '../api/modules';

const teachers = ref([]);
const classes = ref([]);
const courses = ref([]);

onMounted(async () => {
  const [teacherResult, classResult, courseResult] = await Promise.all([
    academicApi.teachers(),
    academicApi.classes(),
    academicApi.courses(),
  ]);
  teachers.value = teacherResult.data;
  classes.value = classResult.data;
  courses.value = courseResult.data;
});

function resolveClassNames(ids) {
  return classes.value.filter((item) => ids.includes(item.id)).map((item) => item.className);
}

function resolveCourseNames(ids) {
  return courses.value.filter((item) => ids.includes(item.id)).map((item) => item.courseName);
}
</script>
