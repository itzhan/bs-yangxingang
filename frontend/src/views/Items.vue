<template>
  <div>
    <h2 class="page-title">全部物品</h2>
    <a-row :gutter="16" style="margin-bottom: 20px">
      <a-col :span="6">
        <a-select v-model="filters.categoryId" placeholder="全部分类" allow-clear @change="fetchData">
          <a-option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</a-option>
        </a-select>
      </a-col>
      <a-col :span="6">
        <a-select v-model="filters.sort" placeholder="默认排序" allow-clear @change="fetchData">
          <a-option value="price_asc">价格从低到高</a-option>
          <a-option value="price_desc">价格从高到低</a-option>
        </a-select>
      </a-col>
      <a-col :span="8">
        <a-input-search v-model="filters.keyword" placeholder="搜索物品..." @search="fetchData" allow-clear />
      </a-col>
    </a-row>
    <a-spin :loading="loading" style="width:100%">
      <a-row :gutter="16">
        <a-col :span="6" v-for="item in items" :key="item.item.id" style="margin-bottom: 16px">
          <div class="item-card" @click="$router.push('/items/' + item.item.id)">
            <img :src="item.coverImage || DEFAULT_IMG" class="card-img" @error="onImgError" />
            <div class="card-body">
              <div class="card-title">{{ item.item.title }}</div>
              <div class="card-meta">
                <span class="price">{{ item.item.price }}</span>
                <span>{{ item.sellerName }}</span>
              </div>
              <div style="margin-top:4px">
                <a-tag size="small" color="arcoblue">{{ item.categoryName }}</a-tag>
                <a-tag v-if="item.item.quality" size="small">{{ item.item.quality }}成新</a-tag>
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
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import api from '../api'

const route = useRoute()
const DEFAULT_IMG = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop'
const onImgError = (e: Event) => { (e.target as HTMLImageElement).src = DEFAULT_IMG }
const loading = ref(false)
const items = ref<any[]>([])
const categories = ref<any[]>([])
const page = ref(1)
const total = ref(0)
const filters = ref({
  keyword: (route.query.keyword as string) || '',
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : undefined,
  sort: undefined as string | undefined,
})

const fetchData = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/items', {
      params: { page: page.value, size: 12, status: 1, ...filters.value }
    })
    items.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

onMounted(async () => {
  const { data } = await api.get('/categories')
  categories.value = data
  fetchData()
})

watch(() => route.query, () => {
  if (route.query.keyword) filters.value.keyword = route.query.keyword as string
  if (route.query.categoryId) filters.value.categoryId = Number(route.query.categoryId)
  fetchData()
})
</script>
