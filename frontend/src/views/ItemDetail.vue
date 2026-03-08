<template>
  <div v-if="detail">
    <a-row :gutter="32">
      <!-- 左侧图片 -->
      <a-col :span="12">
        <a-carousel :style="{ borderRadius: '12px', overflow: 'hidden' }" indicator-type="dot">
          <a-carousel-item v-for="(img, i) in detail.images" :key="i">
            <img :src="img.imageUrl" style="width:100%;height:400px;object-fit:cover" />
          </a-carousel-item>
          <a-carousel-item v-if="!detail.images?.length">
            <div style="width:100%;height:400px;display:flex;align-items:center;justify-content:center;background:#f0f0f0;color:#999">暂无图片</div>
          </a-carousel-item>
        </a-carousel>
      </a-col>
      <!-- 右侧信息 -->
      <a-col :span="12">
        <h1 style="font-size:24px;font-weight:700;margin-bottom:12px">{{ detail.item.title }}</h1>
        <div style="font-size:32px;margin-bottom:16px" class="price">{{ detail.item.price }}</div>
        <a-descriptions :column="2" bordered size="small" style="margin-bottom:20px">
          <a-descriptions-item label="原价">¥{{ detail.item.originalPrice || '-' }}</a-descriptions-item>
          <a-descriptions-item label="成色">{{ detail.item.quality }}成新</a-descriptions-item>
          <a-descriptions-item label="分类">{{ detail.category?.name }}</a-descriptions-item>
          <a-descriptions-item label="校区">{{ detail.item.campusArea || '-' }}</a-descriptions-item>
          <a-descriptions-item label="浏览量">{{ detail.item.viewCount }}</a-descriptions-item>
          <a-descriptions-item label="交易次数">{{ detail.item.tradeCount }}</a-descriptions-item>
        </a-descriptions>
        <div style="margin-bottom: 20px">
          <a-space>
            <a-button type="primary" size="large" @click="handleBuy" :disabled="detail.item.status !== 1">
              {{ detail.item.status === 1 ? '立即购买' : statusText(detail.item.status) }}
            </a-button>
            <a-button size="large" @click="toggleFavorite">
              {{ detail.isFavorited ? '♥ 已收藏' : '♡ 收藏' }}
            </a-button>
          </a-space>
        </div>
        <!-- 卖家信息 -->
        <a-card :bordered="false" style="background:var(--bg);border-radius:12px">
          <div style="display:flex;align-items:center;gap:12px">
            <a-avatar :size="40" style="background:var(--primary)">{{ detail.seller?.nickname?.charAt(0) || 'U' }}</a-avatar>
            <div>
              <div style="font-weight:600">{{ detail.seller?.nickname }}</div>
              <div style="font-size:12px;color:var(--text-muted)">信用评分：{{ detail.seller?.creditScore || '-' }}</div>
            </div>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 物品描述 -->
    <a-card style="margin-top:24px" title="物品描述">
      <p style="white-space:pre-wrap;color:var(--text-secondary)">{{ detail.item.description || '暂无描述' }}</p>
    </a-card>

    <!-- 交易链 -->
    <a-card style="margin-top:16px" title="交易流转记录" v-if="tradeChain.length">
      <a-timeline>
        <a-timeline-item v-for="(h, i) in tradeChain" :key="i">
          <template v-if="h.history.fromUserId">
            第{{ h.history.tradeRound }}手：{{ h.fromUserName }} → {{ h.toUserName }}
            <span v-if="h.history.price" class="price" style="margin-left:8px;font-size:13px">{{ h.history.price }}</span>
          </template>
          <template v-else>
            首次发布：由 {{ h.toUserName }} 发布
          </template>
        </a-timeline-item>
      </a-timeline>
    </a-card>

    <!-- 购买弹窗 -->
    <a-modal v-model:visible="buyModalVisible" title="确认购买" @ok="submitOrder" ok-text="确认下单">
      <a-form :model="orderForm" layout="vertical">
        <a-form-item label="收货地址">
          <a-input v-model="orderForm.address" placeholder="请输入收货地址或面交地点" />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model="orderForm.remark" placeholder="备注信息（可选）" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
  <a-spin v-else :loading="true" style="width:100%;padding:100px 0;text-align:center" />
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import api from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const detail = ref<any>(null)
const tradeChain = ref<any[]>([])
const buyModalVisible = ref(false)
const orderForm = ref({ address: '', remark: '' })

const statusText = (s: number) => ['待审核', '在售', '已售出', '已下架', '审核不通过'][s] || '未知'

onMounted(async () => {
  const { data } = await api.get(`/items/${route.params.id}`)
  detail.value = data
  try {
    const chain = await api.get(`/trade-history/item/${route.params.id}`)
    tradeChain.value = chain.data
  } catch (e) { /* ignore */ }
})

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn()) return router.push('/login')
  try {
    if (detail.value.isFavorited) {
      await api.delete(`/favorites/${route.params.id}`)
      detail.value.isFavorited = false
      Message.success('已取消收藏')
    } else {
      await api.post(`/favorites/${route.params.id}`)
      detail.value.isFavorited = true
      Message.success('已收藏')
    }
  } catch (e) { /* handled by interceptor */ }
}

const handleBuy = () => {
  if (!userStore.isLoggedIn()) return router.push('/login')
  buyModalVisible.value = true
}

const submitOrder = async () => {
  try {
    await api.post('/orders', { itemId: Number(route.params.id), ...orderForm.value })
    Message.success('下单成功！')
    buyModalVisible.value = false
    router.push('/my/orders')
  } catch (e) { /* handled */ }
}
</script>
