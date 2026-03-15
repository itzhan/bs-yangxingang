<template>
  <div class="table-box">
    <div class="card table-search" style="margin-bottom: 16px">
      <el-tabs v-model="activeTab" @tab-click="handleTabChange" style="margin-bottom: 0">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待支付" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已取消" name="4" />
      </el-tabs>
      <el-form :inline="true" :model="searchForm" style="margin-top: 12px">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.keyword" placeholder="订单号" clearable @keyup.enter="fetchData" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    <el-card shadow="never">
      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="order.orderNo" label="订单号" width="200" />
        <el-table-column prop="itemTitle" label="物品" show-overflow-tooltip />
        <el-table-column prop="buyerName" label="买家" width="100" />
        <el-table-column prop="sellerName" label="卖家" width="100" />
        <el-table-column prop="order.price" label="价格(元)" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="orderStatusType(row.order.status)">{{ orderStatusText(row.order.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="order.createdAt" label="创建时间" width="170" />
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

<script setup lang="ts" name="orderList">
import { ref, onMounted } from "vue";
import http from "@/api";

const loading = ref(false);
const tableData = ref<any[]>([]);
const page = ref(1);
const size = ref(10);
const total = ref(0);
const activeTab = ref("all");
const searchForm = ref({ keyword: "", status: undefined as number | undefined });

const orderStatusText = (s: number) => ["待支付", "待发货", "待收货", "已完成", "已取消"][s] || "未知";
const orderStatusType = (s: number) => (["warning", "primary", "", "success", "info"][s] as any) || "";

const handleTabChange = () => {
  searchForm.value.status = activeTab.value === "all" ? undefined : Number(activeTab.value);
  page.value = 1;
  fetchData();
};

const fetchData = async () => {
  loading.value = true;
  try {
    const { data } = await http.get<any>("/admin/orders", {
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

const resetSearch = () => {
  activeTab.value = "all";
  searchForm.value = { keyword: "", status: undefined };
  fetchData();
};

onMounted(fetchData);
</script>
