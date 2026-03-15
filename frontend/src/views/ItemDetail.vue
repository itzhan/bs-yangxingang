<template>
  <div v-if="detail" class="detail-page">
    <a-row :gutter="32">
      <!-- 左侧图片区域 -->
      <a-col :span="12">
        <div class="image-gallery">
          <div class="main-image-wrap">
            <img :src="currentImage" class="main-image" @error="onImgError" />
          </div>
          <div class="thumb-list" v-if="detail.images?.length > 1">
            <div
              v-for="(img, i) in detail.images"
              :key="i"
              class="thumb-item"
              :class="{ active: currentIndex === i }"
              @click="currentIndex = i"
            >
              <img :src="img.imageUrl" @error="onImgError" />
            </div>
          </div>
        </div>
      </a-col>

      <!-- 右侧信息区域 -->
      <a-col :span="12">
        <div class="info-section">
          <div class="status-bar">
            <a-tag size="large" :color="statusColor(detail.item.status)">{{ statusText(detail.item.status) }}</a-tag>
            <span class="post-time">发布于 {{ detail.item.createdAt?.substring(0, 10) }}</span>
          </div>

          <h1 class="item-title">{{ detail.item.title }}</h1>

          <div class="price-row">
            <span class="current-price">¥{{ detail.item.price }}</span>
            <span class="original-price" v-if="detail.item.originalPrice">原价 ¥{{ detail.item.originalPrice }}</span>
          </div>

          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">成色</span>
              <span class="info-value">{{ detail.item.quality }}成新</span>
            </div>
            <div class="info-item">
              <span class="info-label">分类</span>
              <span class="info-value">{{ detail.category?.name || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">校区</span>
              <span class="info-value">{{ detail.item.campusArea || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">浏览量</span>
              <span class="info-value">{{ detail.item.viewCount }}</span>
            </div>
          </div>

          <div class="action-bar">
            <a-button type="primary" size="large" long @click="handleBuy" :disabled="detail.item.status !== 1" class="buy-btn">
              {{ detail.item.status === 1 ? '立即购买' : statusText(detail.item.status) }}
            </a-button>
            <a-button size="large" @click="toggleFavorite" class="fav-btn" :class="{ favorited: detail.isFavorited }">
              <template #icon><Heart :size="16" :fill="detail.isFavorited ? 'currentColor' : 'none'" /></template>
              {{ detail.isFavorited ? '已收藏' : '收藏' }}
            </a-button>
          </div>

          <!-- 卖家信息 -->
          <div class="seller-card">
            <a-avatar :size="44" style="background:var(--primary);flex-shrink:0">{{ detail.seller?.nickname?.charAt(0) || 'U' }}</a-avatar>
            <div class="seller-info">
              <div class="seller-name">{{ detail.seller?.nickname }}</div>
              <div class="seller-meta">
                <span>信用评分 <strong>{{ detail.seller?.creditScore || '-' }}</strong></span>
                <span>·</span>
                <span>{{ detail.seller?.school || '' }}</span>
              </div>
            </div>
          </div>
        </div>
      </a-col>
    </a-row>

    <!-- 物品描述 -->
    <div class="section-card">
      <h3 class="section-title">物品描述</h3>
      <p class="description-text">{{ detail.item.description || '卖家很懒，暂未填写描述~' }}</p>
    </div>

    <!-- 交易流转记录 -->
    <div class="section-card" v-if="tradeChain.length">
      <h3 class="section-title">交易流转记录</h3>
      <a-timeline>
        <a-timeline-item v-for="(h, i) in tradeChain" :key="i">
          <template v-if="h.history.fromUserId">
            第{{ h.history.tradeRound }}手：{{ h.fromUserName }} → {{ h.toUserName }}
            <span v-if="h.history.price" class="price" style="margin-left:8px;font-size:13px">¥{{ h.history.price }}</span>
          </template>
          <template v-else>
            首次发布：由 {{ h.toUserName }} 发布
          </template>
        </a-timeline-item>
      </a-timeline>
    </div>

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
  <div v-else class="loading-wrap">
    <a-spin :loading="true" tip="加载中..." />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import api from '../api'
import { Heart } from 'lucide-vue-next'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const DEFAULT_IMG = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&h=400&fit=crop'
const onImgError = (e: Event) => { (e.target as HTMLImageElement).src = DEFAULT_IMG }
const userStore = useUserStore()
const detail = ref<any>(null)
const tradeChain = ref<any[]>([])
const buyModalVisible = ref(false)
const orderForm = ref({ address: '', remark: '' })
const currentIndex = ref(0)

const currentImage = computed(() => {
  if (detail.value?.images?.length) {
    return detail.value.images[currentIndex.value]?.imageUrl || DEFAULT_IMG
  }
  return DEFAULT_IMG
})

const statusText = (s: number) => ['待审核', '在售', '已售出', '已下架', '审核不通过'][s] || '未知'
const statusColor = (s: number) => ['orangered', 'green', 'blue', 'gray', 'red'][s] || 'gray'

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

<style scoped>
.detail-page {
  padding: 20px 0;
}

/* 图片画廊 */
.image-gallery {
  position: sticky;
  top: 80px;
}

.main-image-wrap {
  border-radius: 16px;
  overflow: hidden;
  background: #f5f5f5;
  aspect-ratio: 4/3;
}

.main-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.3s;
}

.main-image-wrap:hover .main-image {
  transform: scale(1.03);
}

.thumb-list {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.thumb-item {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  flex-shrink: 0;
  transition: all 0.2s;
}

.thumb-item.active {
  border-color: #10b981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.2);
}

.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 信息区域 */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-bar {
  display: flex;
  align-items: center;
  gap: 12px;
}

.post-time {
  font-size: 13px;
  color: var(--text-muted, #9ca3af);
}

.item-title {
  font-size: 24px;
  font-weight: 700;
  line-height: 1.3;
  margin: 0;
  color: var(--text-primary, #111827);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.current-price {
  font-size: 32px;
  font-weight: 700;
  color: #ef4444;
}

.original-price {
  font-size: 14px;
  color: var(--text-muted, #9ca3af);
  text-decoration: line-through;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  padding: 16px;
  background: var(--bg-secondary, #f9fafb);
  border-radius: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-muted, #9ca3af);
}

.info-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary, #111827);
}

/* 操作按钮 */
.action-bar {
  display: flex;
  gap: 12px;
}

.buy-btn {
  flex: 1;
  height: 48px !important;
  font-size: 16px !important;
  font-weight: 600 !important;
  border-radius: 12px !important;
}

.fav-btn {
  height: 48px !important;
  border-radius: 12px !important;
  padding: 0 24px !important;
}

.fav-btn.favorited {
  color: #ef4444 !important;
  border-color: #fecaca !important;
  background: #fef2f2 !important;
}

/* 卖家卡片 */
.seller-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: var(--bg-secondary, #f9fafb);
  border-radius: 12px;
  border: 1px solid var(--border, #e5e7eb);
}

.seller-info {
  flex: 1;
}

.seller-name {
  font-weight: 600;
  font-size: 15px;
  color: var(--text-primary, #111827);
}

.seller-meta {
  font-size: 12px;
  color: var(--text-muted, #9ca3af);
  display: flex;
  gap: 6px;
  margin-top: 2px;
}

/* 通用内容卡片 */
.section-card {
  margin-top: 24px;
  padding: 24px;
  background: #fff;
  border-radius: 16px;
  border: 1px solid var(--border, #e5e7eb);
}

.section-title {
  font-size: 17px;
  font-weight: 600;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border, #e5e7eb);
  color: var(--text-primary, #111827);
}

.description-text {
  white-space: pre-wrap;
  line-height: 1.8;
  color: var(--text-secondary, #6b7280);
  margin: 0;
}

/* 加载中 */
.loading-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 100px 0;
}
</style>
