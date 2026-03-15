<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="nav-header">
      <div class="container nav-inner">
        <router-link to="/" class="logo">
          <Recycle :size="26" :stroke-width="2" />
          <span class="logo-text">闲置循环</span>
        </router-link>
        <nav class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/items">全部物品</router-link>
          <router-link to="/announcements">公告</router-link>
        </nav>
        <div class="nav-right" v-if="userStore.isLoggedIn()">
          <router-link to="/publish">
            <a-button type="primary" size="small" style="border-radius: 20px">发布物品</a-button>
          </router-link>
          <a-dropdown>
            <a-avatar :size="32" style="cursor: pointer; background: var(--primary)">
              {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
            </a-avatar>
            <template #content>
              <a-doption @click="$router.push('/profile')">个人中心</a-doption>
              <a-doption @click="$router.push('/my/items')">我的物品</a-doption>
              <a-doption @click="$router.push('/my/orders')">我的订单</a-doption>
              <a-doption @click="$router.push('/my/favorites')">我的收藏</a-doption>
              <a-doption @click="handleLogout">退出登录</a-doption>
            </template>
          </a-dropdown>
        </div>
        <div class="nav-right" v-else>
          <router-link to="/login"><a-button size="small">登录</a-button></router-link>
          <router-link to="/register"><a-button type="primary" size="small">注册</a-button></router-link>
        </div>
      </div>
    </header>

    <!-- 主要内容 -->
    <main class="main-content">
      <div class="container">
        <router-view />
      </div>
    </main>

    <!-- 底部 -->
    <footer class="footer">
      <div class="container" style="text-align:center; padding: 20px 0; color: var(--text-muted); font-size: 13px;">
        毕业生闲置物品循环交易平台 © 2025 杨鑫港
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from '../store/user'
import { useRouter } from 'vue-router'
import { Recycle } from 'lucide-vue-next'

const userStore = useUserStore()
const router = useRouter()

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.nav-header {
  background: #fff;
  border-bottom: 1px solid var(--border);
  position: sticky; top: 0; z-index: 100;
}
.nav-inner {
  display: flex; align-items: center; justify-content: space-between;
  height: 60px;
}
.logo {
  display: flex; align-items: center; gap: 8px;
  font-size: 20px; font-weight: 700; color: var(--primary);
}
.logo-icon { font-size: 26px; }
.nav-links {
  display: flex; gap: 28px;
}
.nav-links a {
  color: var(--text-secondary);
  font-size: 15px; font-weight: 500;
  padding: 6px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.2s;
}
.nav-links a:hover, .nav-links a.router-link-exact-active {
  color: var(--primary);
  border-bottom-color: var(--primary);
}
.nav-right {
  display: flex; align-items: center; gap: 12px;
}
.footer {
  border-top: 1px solid var(--border);
  background: #fff;
}
</style>
