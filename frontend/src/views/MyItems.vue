<template>
  <div>
    <h2 class="page-title">我的物品</h2>
    <a-tabs v-model:active-key="activeTab" @change="fetchData">
      <a-tab-pane key="" title="全部" />
      <a-tab-pane key="0" title="待审核" />
      <a-tab-pane key="1" title="在售" />
      <a-tab-pane key="2" title="已售出" />
      <a-tab-pane key="3" title="已下架" />
    </a-tabs>
    <a-spin :loading="loading">
      <a-row :gutter="16">
        <a-col :span="6" v-for="item in items" :key="item.item.id" style="margin-bottom:16px">
          <div class="item-card" @click="$router.push('/items/' + item.item.id)">
            <img :src="item.coverImage || DEFAULT_IMG" class="card-img" @error="onImgError" />
            <div class="card-body">
              <div class="card-title">{{ item.item.title }}</div>
              <div class="card-meta">
                <span class="price">{{ item.item.price }}</span>
                <a-tag size="small" :color="statusColor(item.item.status)">{{ statusText(item.item.status) }}</a-tag>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
      <a-empty v-if="!loading && items.length === 0" description="暂无物品" />
    </a-spin>
    <div style="display:flex;justify-content:center;margin-top:20px">
      <a-pagination v-model:current="page" :total="total" :page-size="12" @change="fetchData" show-total />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../api'

const loading = ref(false)
const DEFAULT_IMG = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop'
const onImgError = (e: Event) => { (e.target as HTMLImageElement).src = DEFAULT_IMG }
const items = ref<any[]>([])
const page = ref(1)
const total = ref(0)
const activeTab = ref('')

const statusText = (s: number) => ['待审核', '在售', '已售出', '已下架', '审核不通过'][s] || '未知'
const statusColor = (s: number) => ['orangered', 'green', 'blue', 'gray', 'red'][s] || 'gray'

const fetchData = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/items/my', {
      params: { page: page.value, size: 12, status: activeTab.value || undefined }
    })
    items.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

onMounted(fetchData)
</script>
