<template>
  <div>
    <h2 class="page-title">我的订单</h2>
    <a-tabs v-model:active-key="activeTab" @change="fetchData">
      <a-tab-pane key="" title="全部" />
      <a-tab-pane key="0" title="待支付" />
      <a-tab-pane key="1" title="待发货" />
      <a-tab-pane key="2" title="待收货" />
      <a-tab-pane key="3" title="已完成" />
      <a-tab-pane key="4" title="已取消" />
    </a-tabs>
    <a-spin :loading="loading">
      <a-list :bordered="false">
        <a-list-item v-for="order in orders" :key="order.order.id" style="padding:16px 0">
          <div style="display:flex;gap:16px;width:100%;align-items:center">
            <div style="flex:1">
              <div style="font-weight:600;margin-bottom:4px">{{ order.itemTitle || '物品' }}</div>
              <div style="font-size:13px;color:var(--text-muted)">
                订单号：{{ order.order.orderNo }} | {{ order.order.createdAt }}
              </div>
              <div style="font-size:13px;color:var(--text-secondary);margin-top:2px" v-if="order.order.remark">
                备注：{{ order.order.remark }}
              </div>
            </div>
            <div style="text-align:right">
              <div class="price" style="font-size:18px;margin-bottom:4px">{{ order.order.price }}</div>
              <a-tag :color="orderStatusColor(order.order.status)" size="small">
                {{ orderStatusText(order.order.status) }}
              </a-tag>
            </div>
            <div style="min-width:120px;text-align:right">
              <a-space direction="vertical" size="mini">
                <a-button v-if="order.order.status === 0" type="primary" size="small" @click="handlePay(order.order.id)">支付</a-button>
                <a-button v-if="order.order.status === 1 && order.isSeller" type="primary" size="small" @click="handleShip(order.order.id)">发货</a-button>
                <a-button v-if="order.order.status === 2 && order.isBuyer" type="primary" size="small" @click="handleConfirm(order.order.id)">确认收货</a-button>
                <a-button v-if="order.order.status < 3" size="small" status="danger" @click="handleCancel(order.order.id)">取消</a-button>
                <a-button v-if="order.order.status === 3 && !order.hasReviewed" size="small" @click="openReview(order)">评价</a-button>
              </a-space>
            </div>
          </div>
        </a-list-item>
      </a-list>
      <a-empty v-if="!loading && orders.length === 0" description="暂无订单" />
    </a-spin>
    <div style="display:flex;justify-content:center;margin-top:20px">
      <a-pagination v-model:current="page" :total="total" :page-size="10" @change="fetchData" show-total />
    </div>

    <!-- 评价弹窗 -->
    <a-modal v-model:visible="reviewVisible" title="评价" @ok="submitReview" ok-text="提交">
      <a-form :model="reviewForm" layout="vertical">
        <a-form-item label="评分">
          <a-rate v-model="reviewForm.rating" />
        </a-form-item>
        <a-form-item label="评价内容">
          <a-textarea v-model="reviewForm.content" placeholder="写下你的评价..." />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import api from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const loading = ref(false)
const orders = ref<any[]>([])
const page = ref(1)
const total = ref(0)
const activeTab = ref('')
const reviewVisible = ref(false)
const reviewForm = ref({ orderId: 0, rating: 5, content: '' })

const orderStatusText = (s: number) => ['待支付', '待发货', '待收货', '已完成', '已取消'][s] || '未知'
const orderStatusColor = (s: number) => ['orangered', 'blue', 'arcoblue', 'green', 'gray'][s] || 'gray'

const fetchData = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/orders/my', {
      params: { page: page.value, size: 10, status: activeTab.value || undefined, role: 'all' }
    })
    // Add helper flags
    const uid = userStore.userInfo.id
    data.records.forEach((r: any) => {
      r.isBuyer = r.order.buyerId === uid
      r.isSeller = r.order.sellerId === uid
      r.hasReviewed = r.isBuyer ? r.buyerReviewed : r.sellerReviewed
    })
    orders.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

const handlePay = async (id: number) => { await api.put(`/orders/${id}/pay`); Message.success('支付成功'); fetchData() }
const handleShip = async (id: number) => { await api.put(`/orders/${id}/ship`); Message.success('已发货'); fetchData() }
const handleConfirm = async (id: number) => { await api.put(`/orders/${id}/confirm`); Message.success('已确认收货'); fetchData() }
const handleCancel = async (id: number) => { await api.put(`/orders/${id}/cancel`, {}, { params: { reason: '用户取消' } }); Message.success('已取消'); fetchData() }

const openReview = (order: any) => {
  reviewForm.value = { orderId: order.order.id, rating: 5, content: '' }
  reviewVisible.value = true
}
const submitReview = async () => {
  await api.post('/reviews', reviewForm.value)
  Message.success('评价成功')
  reviewVisible.value = false
  fetchData()
}

onMounted(fetchData)
</script>
