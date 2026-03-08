<template>
  <div>
    <!-- Hero Banner -->
    <section class="hero">
      <div class="hero-content">
        <h1>毕业生闲置物品<br/><span class="highlight">循环交易平台</span></h1>
        <p>让闲置焕发新生，物尽其用、绿色循环</p>
        <div class="hero-search">
          <a-input-search v-model="keyword" placeholder="搜索你想要的物品..." size="large"
            @search="goSearch" style="max-width: 500px; width: 100%" />
        </div>
      </div>
    </section>

    <!-- 分类 -->
    <section style="margin: 32px 0">
      <h2 class="page-title">热门分类</h2>
      <a-row :gutter="16">
        <a-col :span="3" v-for="cat in categories" :key="cat.id">
          <div class="cat-card" @click="$router.push({ path: '/items', query: { categoryId: cat.id } })">
            <div class="cat-icon">{{ cat.icon || '📦' }}</div>
            <span>{{ cat.name }}</span>
          </div>
        </a-col>
      </a-row>
    </section>

    <!-- 最新物品 -->
    <section style="margin: 32px 0">
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
        <h2 class="page-title" style="margin:0">最新上架</h2>
        <router-link to="/items"><a-button type="text">查看更多 →</a-button></router-link>
      </div>
      <a-row :gutter="16">
        <a-col :span="6" v-for="item in latestItems" :key="item.item.id">
          <div class="item-card" @click="$router.push('/items/' + item.item.id)">
            <img :src="item.coverImage || '/placeholder.svg'" class="card-img" />
            <div class="card-body">
              <div class="card-title">{{ item.item.title }}</div>
              <div class="card-meta">
                <span class="price">{{ item.item.price }}</span>
                <span>{{ item.sellerName }}</span>
              </div>
            </div>
          </div>
        </a-col>
      </a-row>
    </section>

    <!-- 公告 -->
    <section v-if="announcements.length" style="margin: 32px 0">
      <h2 class="page-title">平台公告</h2>
      <a-list :bordered="false">
        <a-list-item v-for="ann in announcements" :key="ann.id" @click="$router.push('/announcements')">
          <a-list-item-meta :title="ann.title" :description="ann.createdAt?.substring(0,10)" />
          <template #extra>
            <a-tag v-if="ann.isTop" color="orangered">置顶</a-tag>
          </template>
        </a-list-item>
      </a-list>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const keyword = ref('')
const categories = ref<any[]>([])
const latestItems = ref<any[]>([])
const announcements = ref<any[]>([])

const goSearch = () => {
  router.push({ path: '/items', query: { keyword: keyword.value } })
}

onMounted(async () => {
  try {
    const [catRes, itemRes, annRes] = await Promise.all([
      api.get('/categories'),
      api.get('/items', { params: { page: 1, size: 8, status: 1 } }),
      api.get('/announcements'),
    ])
    categories.value = catRes.data
    latestItems.value = itemRes.data.records
    announcements.value = (annRes.data || []).slice(0, 3)
  } catch (e) { console.error(e) }
})
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, #E8F5E9 0%, #F3E5F5 60%, #FFF8E1 100%);
  border-radius: 16px;
  padding: 60px 40px;
  text-align: center;
  margin-bottom: 16px;
}
.hero h1 { font-size: 36px; font-weight: 800; color: var(--text-primary); line-height: 1.3; }
.hero .highlight { color: var(--primary); }
.hero p { color: var(--text-secondary); margin: 12px 0 24px; font-size: 16px; }
.hero-search { display: flex; justify-content: center; }
.cat-card {
  display: flex; flex-direction: column; align-items: center;
  padding: 20px 8px; border-radius: 12px;
  background: var(--card-bg); border: 1px solid var(--border);
  cursor: pointer; transition: all 0.2s;
}
.cat-card:hover { border-color: var(--primary); transform: translateY(-2px); }
.cat-icon { font-size: 28px; margin-bottom: 8px; }
.cat-card span { font-size: 13px; color: var(--text-secondary); }
</style>
