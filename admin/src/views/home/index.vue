<template>
  <div class="home-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-left">
        <h2>👋 欢迎回来，{{ userName }}</h2>
        <p>{{ todayStr }} · 闲置物品循环交易管理系统</p>
      </div>
      <div class="welcome-right">
        <el-button type="primary" @click="$router.push('/item/audit')">
          <el-icon><Checked /></el-icon> 审核物品
        </el-button>
        <el-button @click="$router.push('/announcement/list')">
          <el-icon><Bell /></el-icon> 发布公告
        </el-button>
      </div>
    </div>

    <!-- 核心统计 -->
    <div class="card-row">
      <el-row :gutter="16">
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

    <el-row :gutter="16" style="margin-top: 16px">
      <!-- 待处理事项 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <!-- prettier-ignore -->
              <span><el-icon><Warning /></el-icon> 待处理事项</span>
            </div>
          </template>
          <el-row :gutter="16">
            <el-col :span="12">
              <div class="todo-card warning" @click="$router.push('/item/audit')">
                <div class="todo-num">{{ stats.pendingAuditItems || 0 }}</div>
                <div class="todo-label">待审核物品</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="todo-card primary" @click="$router.push('/order/list')">
                <div class="todo-num">{{ stats.pendingOrders || 0 }}</div>
                <div class="todo-label">进行中订单</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <!-- 快速访问 -->
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <!-- prettier-ignore -->
              <span><el-icon><Grid /></el-icon> 快速访问</span>
            </div>
          </template>
          <el-row :gutter="12">
            <el-col :span="8" v-for="item in quickLinks" :key="item.path">
              <div class="quick-link" @click="$router.push(item.path)">
                <el-icon :size="22"><component :is="item.icon" /></el-icon>
                <span>{{ item.title }}</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近订单 + 最新公告 -->
    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="14">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <!-- prettier-ignore -->
              <span><el-icon><List /></el-icon> 最近订单</span>
              <el-button type="primary" link @click="$router.push('/order/list')">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentOrders" style="width: 100%" size="small" max-height="280">
            <el-table-column prop="orderNo" label="订单号" width="160" />
            <el-table-column prop="itemTitle" label="物品" show-overflow-tooltip />
            <el-table-column prop="price" label="金额" width="80">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="100">
              <template #default="{ row }">{{ row.createdAt?.slice(5, 16) }}</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <!-- prettier-ignore -->
              <span><el-icon><Bell /></el-icon> 最新公告</span>
              <el-button type="primary" link @click="$router.push('/announcement/list')">管理</el-button>
            </div>
          </template>
          <div class="announcement-list">
            <div v-for="ann in recentAnnouncements" :key="ann.id" class="ann-item">
              <div class="ann-title">
                <el-tag v-if="ann.isTop" type="danger" size="small" style="margin-right: 6px">置顶</el-tag>
                {{ ann.title }}
              </div>
              <div class="ann-date">{{ ann.createdAt?.slice(0, 10) }}</div>
            </div>
            <el-empty v-if="!recentAnnouncements.length" description="暂无公告" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts" name="home">
import { ref, onMounted, computed } from "vue";
import { User, ShoppingBag, List, Checked, Grid, Bell, Warning } from "@element-plus/icons-vue";
import http from "@/api";
import { useUserStore } from "@/stores/modules/user";

const userStore = useUserStore();
const stats = ref<any>({});
const recentOrders = ref<any[]>([]);
const recentAnnouncements = ref<any[]>([]);

const userName = computed(() => userStore.userInfo?.name || "管理员");
const todayStr = computed(() => {
  const d = new Date();
  const week = ["日", "一", "二", "三", "四", "五", "六"];
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week[d.getDay()]}`;
});

const quickLinks = [
  { path: "/user/list", title: "用户管理", icon: "User" },
  { path: "/item/list", title: "物品管理", icon: "ShoppingBag" },
  { path: "/order/list", title: "订单管理", icon: "List" },
  { path: "/category/list", title: "分类管理", icon: "Grid" },
  { path: "/review/list", title: "评价管理", icon: "ChatDotRound" },
  { path: "/announcement/list", title: "公告管理", icon: "Bell" }
];

const orderStatusText = (s: number) => ["待支付", "待发货", "已发货", "已完成", "已取消", "退款中", "已退款"][s] || "未知";
const orderStatusType = (s: number): any => ["warning", "primary", "primary", "success", "info", "danger", "info"][s] || "info";

const fetchStats = async () => {
  try {
    const { data } = await http.get<any>("/admin/stats");
    stats.value = data;
  } catch (e) {
    console.error("获取统计数据失败", e);
  }
};

const fetchRecentOrders = async () => {
  try {
    const { data } = await http.get<any>("/admin/orders", { page: 1, size: 8 });
    recentOrders.value = (data.records || []).map((r: any) => ({
      orderNo: r.orderNo || r.order?.orderNo,
      itemTitle: r.itemTitle || r.item?.title || "-",
      price: r.price || r.order?.price,
      status: r.status ?? r.order?.status,
      createdAt: r.createdAt || r.order?.createdAt
    }));
  } catch (e) {
    console.error("获取订单失败", e);
  }
};

const fetchAnnouncements = async () => {
  try {
    const { data } = await http.get<any>("/admin/announcements", { page: 1, size: 5 });
    recentAnnouncements.value = data.records || [];
  } catch (e) {
    console.error("获取公告失败", e);
  }
};

onMounted(() => {
  fetchStats();
  fetchRecentOrders();
  fetchAnnouncements();
});
</script>

<style scoped lang="scss">
.home-container {
  padding: 10px;
}
.welcome-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 32px;
  margin-bottom: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 50%, #a8e6cf 100%);
  color: #fff;
  h2 {
    margin: 0 0 4px;
    font-size: 22px;
    font-weight: 700;
  }
  p {
    margin: 0;
    font-size: 14px;
    opacity: 0.85;
  }
  .el-button {
    border-color: rgba(255, 255, 255, 0.3);
    &:first-child {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
      border-color: rgba(255, 255, 255, 0.4);
    }
    &:last-child {
      background: transparent;
      color: #fff;
      border-color: rgba(255, 255, 255, 0.4);
    }
  }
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
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  span {
    display: flex;
    align-items: center;
    gap: 6px;
    font-weight: 600;
  }
}
.todo-card {
  text-align: center;
  padding: 20px 0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  &.warning {
    background: #fdf6ec;
    border: 1px solid #faecd8;
    .todo-num {
      color: #e6a23c;
    }
    &:hover {
      background: #faecd8;
    }
  }
  &.primary {
    background: #ecf5ff;
    border: 1px solid #d9ecff;
    .todo-num {
      color: #409eff;
    }
    &:hover {
      background: #d9ecff;
    }
  }
  .todo-num {
    font-size: 32px;
    font-weight: 700;
  }
  .todo-label {
    font-size: 13px;
    color: var(--el-text-color-secondary);
    margin-top: 4px;
  }
}
.quick-link {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14px 0;
  cursor: pointer;
  border-radius: 8px;
  transition: background 0.3s;
  &:hover {
    background: var(--el-fill-color-light);
  }
  span {
    margin-top: 6px;
    font-size: 13px;
    color: var(--el-text-color-regular);
  }
}
.announcement-list {
  .ann-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 10px 0;
    border-bottom: 1px solid var(--el-border-color-lighter);
    &:last-child {
      border-bottom: none;
    }
    .ann-title {
      font-size: 14px;
      color: var(--el-text-color-primary);
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      flex: 1;
    }
    .ann-date {
      font-size: 12px;
      color: var(--el-text-color-secondary);
      margin-left: 12px;
      flex-shrink: 0;
    }
  }
}
</style>
