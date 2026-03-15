<template>
  <div>
    <h2 class="page-title">我的收藏</h2>
    <a-spin :loading="loading">
      <a-row :gutter="16">
        <a-col :span="6" v-for="fav in favorites" :key="fav.id" style="margin-bottom:16px">
          <div class="item-card" @click="$router.push('/items/' + fav.itemId)">
            <img :src="fav.coverImage || DEFAULT_IMG" class="card-img" @error="onImgError" />
            <div class="card-body">
              <div class="card-title">{{ fav.itemTitle || '物品' }}</div>
              <div class="card-meta">
                <span class="price">{{ fav.itemPrice || '-' }}</span>
                <a-button size="mini" status="danger" @click.stop="removeFav(fav.itemId)">取消收藏</a-button>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
      <a-empty v-if="!loading && favorites.length === 0" description="暂无收藏" />
    </a-spin>
    <div style="display:flex;justify-content:center;margin-top:20px">
      <a-pagination v-model:current="page" :total="total" :page-size="12" @change="fetchData" show-total />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Message } from '@arco-design/web-vue'
import api from '../api'

const loading = ref(false)
const DEFAULT_IMG = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop'
const onImgError = (e: Event) => { (e.target as HTMLImageElement).src = DEFAULT_IMG }
const favorites = ref<any[]>([])
const page = ref(1)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const { data } = await api.get('/favorites', { params: { page: page.value, size: 12 } })
    favorites.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

const removeFav = async (itemId: number) => {
  await api.delete(`/favorites/${itemId}`)
  Message.success('已取消收藏')
  fetchData()
}

onMounted(fetchData)
</script>
