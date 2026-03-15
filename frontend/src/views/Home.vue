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
            <div class="cat-icon">
              <component :is="getCategoryIcon(cat.icon)" :size="28" :stroke-width="1.5" />
            </div>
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
            <img :src="getItemImage(item)" class="card-img" @error="onImgError" />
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
      <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
        <h2 class="page-title" style="margin:0">平台公告</h2>
        <a-button type="text" @click="$router.push('/announcements')">查看全部 →</a-button>
      </div>
      <div class="ann-scroll">
        <div
          v-for="ann in announcements"
          :key="ann.id"
          class="ann-card"
          @click="$router.push('/announcements')"
        >
          <div class="ann-card-top">
            <span class="ann-type-tag" :class="'ann-type-' + ann.type">
              {{ ['系统', '活动', '规则'][ann.type] || '公告' }}
            </span>
            <span v-if="ann.isTop" class="ann-pin-tag">置顶</span>
          </div>
          <div class="ann-card-title">{{ ann.title }}</div>
          <div class="ann-card-date">{{ ann.createdAt?.substring(0, 10) }}</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import {
  BookOpen, Laptop, Home, Shirt, CircleDot,
  Pencil, Gift, MoreHorizontal, Package
} from 'lucide-vue-next'
const DEFAULT_IMG = 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop'
const onImgError = (e: Event) => { (e.target as HTMLImageElement).src = DEFAULT_IMG }
const router = useRouter()
const keyword = ref('')
const categories = ref<any[]>([])
const latestItems = ref<any[]>([])
const announcements = ref<any[]>([])

// 分类图标映射
const iconMap: Record<string, any> = {
  book: BookOpen,
  laptop: Laptop,
  home: Home,
  shirt: Shirt,
  basketball: CircleDot,
  edit: Pencil,
  gift: Gift,
  more: MoreHorizontal,
}

const getCategoryIcon = (iconName: string) => {
  return iconMap[iconName] || Package
}

// 真实商品占位图 —— 按分类使用 Unsplash 图片
const categoryImages: Record<number, string> = {
  1: 'https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=400&h=300&fit=crop', // 教材
  2: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=400&h=300&fit=crop', // 电子设备
  3: 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400&h=300&fit=crop', // 生活用品
  4: 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=400&h=300&fit=crop', // 服装
  5: 'https://images.unsplash.com/photo-1461896836934-bd45ba3e0284?w=400&h=300&fit=crop', // 运动
  6: 'https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?w=400&h=300&fit=crop', // 文具
  7: 'https://images.unsplash.com/photo-1596462502278-27bfdc403348?w=400&h=300&fit=crop', // 美妆
  8: 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop', // 其他
}

const getItemImage = (item: any) => {
  if (item.coverImage && item.coverImage !== '/placeholder.svg') {
    return item.coverImage
  }
  return categoryImages[item.item?.categoryId] || 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=300&fit=crop'
}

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
.cat-icon { margin-bottom: 8px; color: var(--primary); }
.cat-card span { font-size: 13px; color: var(--text-secondary); }

/* 公告横向卡片 */
.ann-scroll {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}
.ann-card {
  min-width: 260px;
  flex-shrink: 0;
  background: #fff;
  border: 1px solid var(--border, #e5e7eb);
  border-radius: 12px;
  padding: 18px;
  cursor: pointer;
  transition: all 0.25s;
}
.ann-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0,0,0,0.08);
  border-color: #10b981;
}
.ann-card-top {
  display: flex;
  gap: 6px;
  margin-bottom: 10px;
}
.ann-type-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
}
.ann-type-0 { background: #eff6ff; color: #3b82f6; }
.ann-type-1 { background: #ecfdf5; color: #10b981; }
.ann-type-2 { background: #f5f3ff; color: #8b5cf6; }
.ann-pin-tag {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
  background: #fef2f2;
  color: #ef4444;
  font-weight: 500;
}
.ann-card-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary, #111827);
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.ann-card-date {
  font-size: 12px;
  color: var(--text-muted, #9ca3af);
}
</style>
