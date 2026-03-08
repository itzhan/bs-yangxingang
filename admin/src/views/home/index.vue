<template>
  <div class="home-container">
    <!-- 统计卡片 -->
    <div class="card-row">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="28"><User /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-num">{{ stats.totalUsers || 0 }}</span>
              <span class="stat-label">注册用户</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="28"><ShoppingBag /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-num">{{ stats.totalItems || 0 }}</span>
              <span class="stat-label">物品总数</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="28"><List /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-num">{{ stats.totalOrders || 0 }}</span>
              <span class="stat-label">订单总数</span>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
              <el-icon :size="28"><Checked /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-num">{{ stats.completedOrders || 0 }}</span>
              <span class="stat-label">已完成订单</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>待处理事项</span>
          </template>
          <el-row :gutter="16">
            <el-col :span="12">
              <div class="todo-item" @click="$router.push('/item/audit')">
                <el-badge :value="stats.pendingAuditItems || 0" :max="99" type="warning">
                  <el-button type="warning" plain>待审核物品</el-button>
                </el-badge>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="todo-item" @click="$router.push('/order/list')">
                <el-badge :value="stats.pendingOrders || 0" :max="99" type="primary">
                  <el-button type="primary" plain>进行中订单</el-button>
                </el-badge>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>快速访问</span>
          </template>
          <el-row :gutter="16">
            <el-col :span="8" v-for="item in quickLinks" :key="item.path">
              <div class="quick-link" @click="$router.push(item.path)">
                <el-icon :size="24"><component :is="item.icon" /></el-icon>
                <span>{{ item.title }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts" name="home">
import { ref, onMounted } from "vue";
import { User, ShoppingBag, List, Checked, Grid, Bell } from "@element-plus/icons-vue";
import http from "@/api";

const stats = ref<any>({});

const quickLinks = [
  { path: "/user/list", title: "用户管理", icon: "User" },
  { path: "/item/list", title: "物品管理", icon: "ShoppingBag" },
  { path: "/order/list", title: "订单管理", icon: "List" },
  { path: "/category/list", title: "分类管理", icon: "Grid" },
  { path: "/review/list", title: "评价管理", icon: "ChatDotRound" },
  { path: "/announcement/list", title: "公告管理", icon: "Bell" }
];

const fetchStats = async () => {
  try {
    const { data } = await http.get<any>("/admin/stats");
    stats.value = data;
  } catch (e) {
    console.error("获取统计数据失败", e);
  }
};

onMounted(() => {
  fetchStats();
});
</script>

<style scoped lang="scss">
.home-container {
  padding: 10px;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 0;
  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    width: 100%;
    padding: 16px 20px;
  }
}
.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 12px;
  color: #fff;
  flex-shrink: 0;
}
.stat-info {
  display: flex;
  flex-direction: column;
  margin-left: 16px;
  .stat-num {
    font-size: 28px;
    font-weight: 700;
    color: var(--el-text-color-primary);
  }
  .stat-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }
}
.todo-item {
  text-align: center;
  padding: 16px 0;
  cursor: pointer;
}
.quick-link {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.3s;
  &:hover {
    background: var(--el-fill-color-light);
  }
  span {
    margin-top: 8px;
    font-size: 13px;
    color: var(--el-text-color-regular);
  }
}
</style>
