<template>
  <div class="table-box">
    <el-card shadow="never">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>分类列表</span>
          <el-button type="primary" @click="openDialog()">新增分类</el-button>
        </div>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="分类名称" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该分类？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="如 book / phone" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts" name="categoryList">
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const dialogVisible = ref(false);
const editingId = ref<number | null>(null);
const form = ref({ name: "", icon: "", sortOrder: 0 });

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/categories");
    tableData.value = data;
  } finally {
    loading.value = false;
  }
};

const openDialog = (row?: any) => {
  if (row) {
    editingId.value = row.id;
    form.value = { name: row.name, icon: row.icon, sortOrder: row.sortOrder };
  } else {
    editingId.value = null;
    form.value = { name: "", icon: "", sortOrder: 0 };
  }
  dialogVisible.value = true;
};

const handleSubmit = async () => {
  if (editingId.value) {
    await http.put(`/admin/categories/${editingId.value}`, form.value);
    ElMessage.success("更新成功");
  } else {
    await http.post("/admin/categories", form.value);
    ElMessage.success("创建成功");
  }
  dialogVisible.value = false;
  fetchData();
};

const handleDelete = async (id: number) => {
  await http.delete(`/admin/categories/${id}`);
  ElMessage.success("删除成功");
  fetchData();
};

onMounted(fetchData);
</script>
