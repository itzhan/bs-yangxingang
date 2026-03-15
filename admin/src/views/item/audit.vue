<template>
  <div class="table-box">
    <el-card shadow="never">
      <template #header>
        <span>待审核物品</span>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="item.id" label="ID" width="70" />
        <el-table-column prop="item.title" label="标题" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="sellerName" label="卖家" width="100" />
        <el-table-column prop="item.price" label="价格(元)" width="100" />
        <el-table-column prop="item.quality" label="成色" width="70" />
        <el-table-column prop="item.campusArea" label="校区" width="100" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="success" @click="handleAudit(row.item.id, 1)">通过</el-button>
            <el-button type="danger" @click="handleReject(row.item.id)">拒绝</el-button>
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

<script setup lang="ts" name="itemAudit">
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/items", { page: page.value, size: size.value, status: 0 });
    tableData.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
};

const handleAudit = async (id: number, status: number) => {
  await http.put(`/admin/items/${id}/audit`, {}, { params: { status } });
  ElMessage.success("审核通过");
  fetchData();
};

const handleReject = async (id: number) => {
  const { value } = await ElMessageBox.prompt("请输入拒绝原因", "审核不通过", {
    confirmButtonText: "确定",
    cancelButtonText: "取消"
  });
  await http.put(`/admin/items/${id}/audit`, {}, { params: { status: 4, rejectReason: value } });
  ElMessage.success("已拒绝");
  fetchData();
};

onMounted(fetchData);
</script>
