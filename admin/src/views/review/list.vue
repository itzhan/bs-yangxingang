<template>
  <div class="table-box">
    <el-card shadow="never">
      <template #header>
        <span>评价管理</span>
      </template>
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="review.id" label="ID" width="70" />
        <el-table-column prop="reviewerName" label="评价人" width="120" />
        <el-table-column prop="targetName" label="被评价人" width="120" />
        <el-table-column prop="review.rating" label="评分" width="80">
          <template #default="{ row }">
            <el-rate v-model="row.review.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="review.content" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="review.createdAt" label="时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-popconfirm title="确定删除该评价？" @confirm="handleDelete(row.review.id)">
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

<script setup lang="ts" name="reviewList">
import { ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/reviews", { page: page.value, size: size.value });
    tableData.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
};

const handleDelete = async (id: number) => {
  await http.delete(`/admin/reviews/${id}`);
  ElMessage.success("删除成功");
  fetchData();
};

onMounted(fetchData);
</script>
