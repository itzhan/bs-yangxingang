<template>
  <div class="table-box">
    <div class="card table-search" style="margin-bottom: 16px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="用户名/昵称/学号" clearable @keyup.enter="fetchData" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="school" label="学校" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="creditScore" label="信用评分" width="100" />
        <el-table-column prop="role" label="角色" width="80">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'danger' : 'primary'">{{ row.role === 1 ? "管理员" : "用户" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? "正常" : "禁用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" type="warning" link @click="toggleStatus(row, 0)">禁用</el-button>
            <el-button v-else type="success" link @click="toggleStatus(row, 1)">启用</el-button>
            <el-popconfirm title="确定删除该用户？" @confirm="handleDelete(row.id)">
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
  </div>
</template>

<script setup lang="ts" name="userList">
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const searchForm = ref({ keyword: "", status: undefined as number | undefined });

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/users", {
      page: page.value,
      size: size.value,
      keyword: searchForm.value.keyword || undefined,
      status: searchForm.value.status
    });
    tableData.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
};

const toggleStatus = async (row: any, status: number) => {
  await http.put(`/admin/users/${row.id}/status`, {}, { params: { status } });
  ElMessage.success(status ? "已启用" : "已禁用");
  fetchData();
};

const handleDelete = async (id: number) => {
  await http.delete(`/admin/users/${id}`);
  ElMessage.success("删除成功");
  fetchData();
};

const resetSearch = () => {
  searchForm.value = { keyword: "", status: undefined };
  fetchData();
};

onMounted(fetchData);
</script>
