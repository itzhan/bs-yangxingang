<template>
  <div class="login-container flx-center">
    <div class="login-box">
      <SwitchDark class="dark" />
      <div class="login-left">
        <div class="login-left-content">
          <div class="platform-icon">
            <el-icon :size="48"><Refresh /></el-icon>
          </div>
          <h1 class="platform-title">毕业生闲置物品<br />循环交易管理系统</h1>
          <p class="platform-desc">让闲置焕发新生，物尽其用、绿色循环</p>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon :size="20"><User /></el-icon>
              <span>用户管理 · 信用评价体系</span>
            </div>
            <div class="feature-item">
              <el-icon :size="20"><ShoppingBag /></el-icon>
              <span>物品审核 · 智能分类管理</span>
            </div>
            <div class="feature-item">
              <el-icon :size="20"><List /></el-icon>
              <span>订单监控 · 交易流转追踪</span>
            </div>
            <div class="feature-item">
              <el-icon :size="20"><DataAnalysis /></el-icon>
              <span>数据统计 · 运营分析大盘</span>
            </div>
          </div>
        </div>
      </div>
      <div class="login-form">
        <div class="login-logo">
          <el-icon :size="36" color="#27ae60"><Refresh /></el-icon>
          <h2 class="logo-text">管理后台</h2>
        </div>
        <p class="login-subtitle">闲置物品循环交易管理系统</p>
        <LoginForm />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="login">
import LoginForm from "./components/LoginForm.vue";
import SwitchDark from "@/components/SwitchDark/index.vue";
import { Refresh, User, ShoppingBag, List, DataAnalysis } from "@element-plus/icons-vue";
</script>

<style scoped lang="scss">
@import "./index.scss";
</style>
