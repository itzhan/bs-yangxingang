<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2>登录</h2>
      <a-form :model="form" @submit="handleLogin" layout="vertical">
        <a-form-item field="username" label="用户名" :rules="[{required:true,message:'请输入用户名'}]">
          <a-input v-model="form.username" placeholder="请输入用户名" size="large" />
        </a-form-item>
        <a-form-item field="password" label="密码" :rules="[{required:true,message:'请输入密码'}]">
          <a-input-password v-model="form.password" placeholder="请输入密码" size="large" />
        </a-form-item>
        <a-button type="primary" html-type="submit" long size="large" :loading="loading" style="border-radius:8px;margin-top:8px">
          登录
        </a-button>
      </a-form>
      <div style="text-align:center;margin-top:16px;color:var(--text-muted)">
        还没有账号？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const form = ref({ username: '', password: '' })

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) return
  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    Message.success('登录成功')
    router.push((route.query.redirect as string) || '/')
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
</script>
