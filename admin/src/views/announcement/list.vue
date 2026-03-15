<template>
  <div class="table-box">
    <div class="card table-search" style="margin-bottom: 16px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="公告标题" clearable @keyup.enter="fetchData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <!-- prettier-ignore -->
          <el-button @click="searchForm.keyword = ''; fetchData();">重置</el-button>
          <el-button type="success" @click="openDialog()">新增公告</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            {{ ["系统公告", "活动通知", "规则说明"][row.type] || "未知" }}
          </template>
        </el-table-column>
        <el-table-column label="置顶" width="70">
          <template #default="{ row }">
            <el-tag v-if="row.isTop" type="warning" size="small">置顶</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? "已发布" : "草稿" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该公告？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '新增公告'" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="系统公告" :value="0" />
            <el-option label="活动通知" :value="1" />
            <el-option label="规则说明" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">发布</el-radio>
            <el-radio :value="0">草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts" name="announcementList">
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const searchForm = ref({ keyword: "" });
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = ref({ title: "", content: "", type: 0, isTop: 0, status: 1 });

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/announcements", {
      page: page.value,
      size: size.value,
      keyword: searchForm.value.keyword || undefined
    });
    tableData.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
};

const openDialog = (row?: any) => {
  if (row) {
    editingId.value = row.id;
    form.value = { title: row.title, content: row.content, type: row.type, isTop: row.isTop, status: row.status };
  } else {
    editingId.value = null;
    form.value = { title: "", content: "", type: 0, isTop: 0, status: 1 };
  }
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  if (editingId.value) {
    await http.put(`/admin/announcements/${editingId.value}`, form.value);
    ElMessage.success("更新成功");
  } else {
    await http.post("/admin/announcements", form.value);
    ElMessage.success("创建成功");
  }
  dialogVisible.value = false;
  fetchData();
};

const handleDelete = async (id: number) => {
  await http.delete(`/admin/announcements/${id}`);
  ElMessage.success("删除成功");
  fetchData();
};

onMounted(fetchData);
</script>
