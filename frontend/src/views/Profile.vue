<template>
  <div>
    <h2 class="page-title">个人中心</h2>
    <a-row :gutter="24">
      <a-col :span="8">
        <a-card style="text-align:center;border-radius:12px">
          <a-avatar :size="80" style="background:var(--primary);font-size:32px;margin-bottom:16px">
            {{ userStore.userInfo?.nickname?.charAt(0) || 'U' }}
          </a-avatar>
          <h3>{{ userStore.userInfo?.nickname }}</h3>
          <p style="color:var(--text-muted);font-size:13px">@{{ userStore.userInfo?.username }}</p>
          <a-descriptions :column="1" style="margin-top:16px" size="small">
            <a-descriptions-item label="信用评分">{{ userStore.userInfo?.creditScore || 100 }}</a-descriptions-item>
            <a-descriptions-item label="学号">{{ userStore.userInfo?.studentId || '-' }}</a-descriptions-item>
            <a-descriptions-item label="学校">{{ userStore.userInfo?.school || '-' }}</a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-col>
      <a-col :span="16">
        <a-card title="修改资料" style="border-radius:12px">
          <a-form :model="form" @submit="handleUpdate" layout="vertical">
            <a-form-item field="nickname" label="昵称">
              <a-input v-model="form.nickname" />
            </a-form-item>
            <a-form-item field="phone" label="手机号">
              <a-input v-model="form.phone" />
            </a-form-item>
            <a-form-item field="email" label="邮箱">
              <a-input v-model="form.email" />
            </a-form-item>
            <a-button type="primary" html-type="submit" :loading="loading">保存修改</a-button>
          </a-form>
        </a-card>

        <a-card title="我的评价" style="border-radius:12px;margin-top:16px">
          <a-list :bordered="false">
            <a-list-item v-for="r in reviews" :key="r.id">
              <a-list-item-meta>
                <template #title>
                  <a-rate :model-value="r.rating" disabled size="small" />
                </template>
                <template #description>{{ r.content }} <span style="color:var(--text-muted);margin-left:8px">{{ r.createdAt }}</span></template>
              </a-list-item-meta>
            </a-list-item>
          </a-list>
          <a-empty v-if="reviews.length === 0" description="暂无评价" />
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import api from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const loading = ref(false)
const reviews = ref<any[]>([])
const form = ref({
  nickname: userStore.userInfo?.nickname || '',
  phone: userStore.userInfo?.phone || '',
  email: userStore.userInfo?.email || '',
})

const handleUpdate = async () => {
  loading.value = true
  try {
    await api.put('/user/profile', form.value)
    Message.success('修改成功')
    await userStore.fetchProfile()
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}

onMounted(async () => {
  try {
    const { data } = await api.get('/reviews/my')
    reviews.value = data || []
  } catch (e) { /* ignore */ }
})
</script>
