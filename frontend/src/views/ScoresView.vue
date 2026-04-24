<template>
  <div class="page-stack">
    <SectionCard title="成绩管理" eyebrow="录入与统计">
      <template #extra>
        <el-button v-if="canEdit" type="primary" @click="openDialog()">录入成绩</el-button>
      </template>

      <el-form inline :model="filters" class="toolbar">
        <el-form-item label="学生姓名">
          <el-input v-model="filters.studentName" placeholder="支持模糊查询" clearable />
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="filters.courseId" placeholder="全部课程" clearable style="width: 220px">
            <el-option
              v-for="item in courseOptions"
              :key="item.id"
              :label="item.courseName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchScores">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="scores" stripe>
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="courseName" label="课程" min-width="160" />
        <el-table-column prop="semester" label="学期" width="140" />
        <el-table-column prop="score" label="成绩" width="100" />
        <el-table-column prop="rating" label="等级" width="100" />
        <el-table-column v-if="canEdit" label="操作" width="120">
          <template #default="{ row }">
            <el-button text @click="openDialog(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </SectionCard>

    <div class="dashboard-grid">
      <SectionCard title="课程统计" eyebrow="分析">
        <el-table :data="statistics.courseStats || []" stripe>
          <el-table-column prop="courseName" label="课程" min-width="160" />
          <el-table-column prop="studentCount" label="人数" width="90" />
          <el-table-column prop="averageScore" label="平均分" width="110" />
          <el-table-column prop="passRate" label="及格率(%)" width="120" />
        </el-table>
      </SectionCard>

      <SectionCard title="等级分布" eyebrow="结果">
        <div class="distribution-grid">
          <article
            v-for="(value, key) in statistics.ratingDistribution || {}"
            :key="key"
            class="distribution-card"
          >
            <p>{{ key }}</p>
            <strong>{{ value }}</strong>
          </article>
        </div>
      </SectionCard>
    </div>

    <el-dialog v-model="dialog.visible" :title="dialog.mode === 'create' ? '录入成绩' : '编辑成绩'" width="520px">
      <el-form label-position="top" :model="dialog.form">
        <el-form-item label="学生">
          <el-select v-model="dialog.form.studentId" filterable>
            <el-option
              v-for="item in studentOptions"
              :key="item.id"
              :label="`${item.name}（${item.studentNo}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="课程">
          <el-select v-model="dialog.form.courseId">
            <el-option
              v-for="item in courseOptions"
              :key="item.id"
              :label="item.courseName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="学期">
          <el-input v-model="dialog.form.semester" />
        </el-form-item>
        <el-form-item label="成绩">
          <el-input-number v-model="dialog.form.score" :min="0" :max="100" :precision="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitScore">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import SectionCard from '../components/SectionCard.vue';
import { academicApi } from '../api/modules';
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();
const canEdit = computed(() => authStore.hasPermission('score:edit'));

const filters = reactive({
  studentName: '',
  courseId: null,
});
const scores = reactive([]);
const statistics = reactive({
  courseStats: [],
  ratingDistribution: {},
});
const courseOptions = reactive([]);
const studentOptions = reactive([]);
const dialog = reactive({
  visible: false,
  mode: 'create',
  id: null,
  form: createEmptyScore(),
});

onMounted(async () => {
  await Promise.all([fetchMetadata(), fetchScores(), fetchStatistics()]);
});

async function fetchMetadata() {
  const [courseResult, studentResult] = await Promise.all([
    academicApi.courses(),
    academicApi.studentOptions(),
  ]);
  courseOptions.splice(0, courseOptions.length, ...courseResult.data);
  studentOptions.splice(0, studentOptions.length, ...studentResult.data);
}

async function fetchScores() {
  const result = await academicApi.scores(filters);
  scores.splice(0, scores.length, ...result.data);
}

async function fetchStatistics() {
  const result = await academicApi.scoreStatistics();
  Object.assign(statistics, result.data);
}

function resetFilters() {
  filters.studentName = '';
  filters.courseId = null;
  fetchScores();
}

function openDialog(row) {
  dialog.visible = true;
  dialog.mode = row ? 'edit' : 'create';
  dialog.id = row?.id || null;
  dialog.form = row
    ? {
        studentId: row.studentId,
        courseId: row.courseId,
        semester: row.semester,
        score: Number(row.score),
      }
    : createEmptyScore();
}

async function submitScore() {
  if (!dialog.form.studentId || !dialog.form.courseId) {
    ElMessage.warning('请补全成绩信息');
    return;
  }
  const payload = {
    ...dialog.form,
    score: Number(dialog.form.score),
  };
  if (dialog.mode === 'create') {
    await academicApi.addScore(payload);
    ElMessage.success('成绩录入成功');
  } else {
    await academicApi.updateScore(dialog.id, payload);
    ElMessage.success('成绩更新成功');
  }
  dialog.visible = false;
  await Promise.all([fetchScores(), fetchStatistics()]);
}

function createEmptyScore() {
  return {
    studentId: null,
    courseId: null,
    semester: '2024-2025-2',
    score: 90,
  };
}
</script>
