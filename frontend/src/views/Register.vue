<template>
  <div class="auth-page">
    <div class="auth-box">
      <h2>注册</h2>
      <a-form :model="form" @submit="handleRegister" layout="vertical">
        <a-form-item field="username" label="用户名" :rules="[{required:true,message:'请输入用户名'}]">
          <a-input v-model="form.username" placeholder="请输入用户名" size="large" />
        </a-form-item>
        <a-form-item field="password" label="密码" :rules="[{required:true,message:'请输入密码'}]">
          <a-input-password v-model="form.password" placeholder="请输入密码" size="large" />
        </a-form-item>
        <a-form-item field="nickname" label="昵称" :rules="[{required:true,message:'请输入昵称'}]">
          <a-input v-model="form.nickname" placeholder="请输入昵称" size="large" />
        </a-form-item>
        <a-form-item field="phone" label="手机号">
          <a-input v-model="form.phone" placeholder="请输入手机号" size="large" />
        </a-form-item>
        <a-form-item field="studentId" label="学号">
          <a-input v-model="form.studentId" placeholder="请输入学号" size="large" />
        </a-form-item>
        <a-form-item field="school" label="学校">
          <a-input v-model="form.school" placeholder="请输入学校" size="large" />
        </a-form-item>
        <a-button type="primary" html-type="submit" long size="large" :loading="loading" style="border-radius:8px;margin-top:8px">
          注册
        </a-button>
      </a-form>
      <div style="text-align:center;margin-top:16px;color:var(--text-muted)">
        已有账号？<router-link to="/login">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = ref({ username: '', password: '', nickname: '', phone: '', studentId: '', school: '' })

const handleRegister = async () => {
  if (!form.value.username || !form.value.password || !form.value.nickname) return
  loading.value = true
  try {
    await userStore.register(form.value)
    Message.success('注册成功，请登录')
    router.push('/login')
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}
</script>
