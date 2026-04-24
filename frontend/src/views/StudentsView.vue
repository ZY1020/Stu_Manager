<template>
  <div class="page-stack">
    <SectionCard title="学生信息管理" eyebrow="核心模块">
      <template #extra>
        <el-button v-if="canEdit" type="primary" @click="openDialog()">新增学生</el-button>
      </template>

      <el-form inline :model="filters" class="toolbar">
        <el-form-item label="姓名">
          <el-input v-model="filters.name" placeholder="支持姓名模糊查询" clearable />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="filters.classId" placeholder="全部班级" clearable style="width: 220px">
            <el-option
              v-for="item in classOptions"
              :key="item.id"
              :label="item.className"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchStudents">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="table.records" stripe>
        <el-table-column prop="studentNo" label="学号" width="120" />
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="gender" label="性别" width="80" />
        <el-table-column prop="grade" label="年级" width="90" />
        <el-table-column prop="major" label="专业" min-width="140" />
        <el-table-column prop="className" label="班级" min-width="160" />
        <el-table-column prop="phone" label="联系方式" width="140" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="enrollDate" label="入学时间" width="120" />
        <el-table-column v-if="canEdit" label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该学生？" @confirm="removeStudent(row.id)">
              <template #reference>
                <el-button text type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="table.total"
          :page-size="filters.pageSize"
          :current-page="filters.pageNum"
          @current-change="changePage"
        />
      </div>
    </SectionCard>

    <el-dialog v-model="dialog.visible" :title="dialog.mode === 'create' ? '新增学生' : '编辑学生'" width="640px">
      <el-form label-position="top" :model="dialog.form" class="dialog-form">
        <el-form-item label="学号">
          <el-input v-model="dialog.form.studentNo" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="dialog.form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="dialog.form.gender">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="dialog.form.phone" />
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="dialog.form.grade" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="dialog.form.major" />
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="dialog.form.classId">
            <el-option
              v-for="item in classOptions"
              :key="item.id"
              :label="item.className"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="dialog.form.status">
            <el-option label="在读" value="在读" />
            <el-option label="毕业" value="毕业" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学时间">
          <el-input v-model="dialog.form.enrollDate" placeholder="例如 2023-09-01" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitStudent">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import SectionCard from '../components/SectionCard.vue';
import { academicApi, studentApi } from '../api/modules';
import { useAuthStore } from '../stores/auth';

const authStore = useAuthStore();
const canEdit = computed(() => authStore.hasPermission('student:edit'));

const classOptions = reactive([]);
const table = reactive({
  records: [],
  total: 0,
});
const filters = reactive({
  name: '',
  classId: null,
  pageNum: 1,
  pageSize: 10,
});
const dialog = reactive({
  visible: false,
  mode: 'create',
  id: null,
  form: createEmptyStudent(),
});

onMounted(async () => {
  await Promise.all([fetchClasses(), fetchStudents()]);
});

async function fetchClasses() {
  const result = await academicApi.classes();
  classOptions.splice(0, classOptions.length, ...result.data);
}

async function fetchStudents() {
  const result = await studentApi.list(filters);
  table.records = result.data.records;
  table.total = result.data.total;
}

function resetFilters() {
  filters.name = '';
  filters.classId = null;
  filters.pageNum = 1;
  fetchStudents();
}

function changePage(page) {
  filters.pageNum = page;
  fetchStudents();
}

function openDialog(row) {
  dialog.visible = true;
  dialog.mode = row ? 'edit' : 'create';
  dialog.id = row?.id || null;
  dialog.form = row ? { ...row } : createEmptyStudent();
}

async function submitStudent() {
  const payload = { ...dialog.form };
  if (!payload.studentNo || !payload.name || !payload.classId) {
    ElMessage.warning('请补全学生信息后再保存');
    return;
  }
  if (dialog.mode === 'create') {
    await studentApi.add(payload);
    ElMessage.success('学生新增成功');
  } else {
    await studentApi.update(dialog.id, payload);
    ElMessage.success('学生更新成功');
  }
  dialog.visible = false;
  fetchStudents();
}

async function removeStudent(id) {
  await studentApi.remove(id);
  ElMessage.success('学生已删除');
  fetchStudents();
}

function createEmptyStudent() {
  return {
    studentNo: '',
    name: '',
    gender: '男',
    phone: '',
    grade: '2023',
    major: '',
    classId: null,
    status: '在读',
    enrollDate: '2023-09-01',
  };
}
</script>
