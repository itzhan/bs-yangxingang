<template>
  <div class="table-box">
    <div class="card table-search" style="margin-bottom: 16px">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange" style="margin-bottom: 0">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待审核" name="0" />
        <el-tab-pane label="在售" name="1" />
        <el-tab-pane label="已售出" name="2" />
        <el-tab-pane label="已下架" name="3" />
        <el-tab-pane label="审核不通过" name="4" />
      </el-tabs>
      <el-form :inline="true" :model="searchForm" style="margin-top: 12px">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="物品标题" clearable @keyup.enter="fetchData" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部" clearable>
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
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
        <el-table-column prop="item.id" label="ID" width="70" />
        <el-table-column prop="item.title" label="标题" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column prop="sellerName" label="卖家" width="100" />
        <el-table-column prop="item.price" label="价格(元)" width="100" />
        <el-table-column prop="item.quality" label="成色" width="70" />
        <el-table-column prop="item.viewCount" label="浏览" width="70" />
        <el-table-column prop="item.tradeCount" label="交易次数" width="90" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.item.status)">{{ statusText(row.item.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.item.status === 0" type="success" link @click="handleAudit(row.item.id, 1)">通过</el-button>
            <el-button v-if="row.item.status === 0" type="warning" link @click="handleReject(row.item.id)">拒绝</el-button>
            <el-popconfirm title="确定删除？" @confirm="handleDelete(row.item.id)">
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

<script setup lang="ts" name="itemList">
import { ref, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const categories = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const activeTab = ref("all");
const searchForm = ref({ keyword: "", categoryId: undefined as number | undefined, status: undefined as number | undefined });

const statusText = (s: number) => ["待审核", "在售", "已售出", "已下架", "审核不通过"][s] || "未知";
const statusType = (s: number) => (["warning", "success", "info", "danger", "danger"][s] as any) || "info";

const handleTabChange = () => {
  searchForm.value.status = activeTab.value === "all" ? undefined : Number(activeTab.value);
  page.value = 1;
  fetchData();
};

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/items", {
      page: page.value,
      size: size.value,
      keyword: searchForm.value.keyword || undefined,
      categoryId: searchForm.value.categoryId,
      status: searchForm.value.status
    });
    tableData.value = data.records;
    total.value = data.total;
  } finally {
    loading.value = false;
  }
};

const fetchCategories = async () => {
  const { data } = await http.get<any>("/categories");
  categories.value = data;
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

const handleDelete = async (id: number) => {
  await http.delete(`/admin/items/${id}`);
  ElMessage.success("删除成功");
  fetchData();
};

const resetSearch = () => {
  activeTab.value = "all";
  searchForm.value = { keyword: "", categoryId: undefined, status: undefined };
  fetchData();
};

onMounted(() => {
  fetchData();
  fetchCategories();
});
</script>
