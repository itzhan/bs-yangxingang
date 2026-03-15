<template>
  <div class="announcements-page">
    <h2 class="page-title">平台公告</h2>
    <div class="ann-cards" v-if="announcements.length">
      <div
        v-for="ann in announcements"
        :key="ann.id"
        class="ann-card"
        @click="selectedAnn = ann"
      >
        <div class="ann-card-header">
          <div class="ann-tags">
            <span v-if="ann.isTop" class="ann-tag ann-tag-top">置顶</span>
            <span class="ann-tag" :class="'ann-tag-' + ann.type">
              {{ ['系统公告', '活动通知', '规则说明'][ann.type] }}
            </span>
          </div>
          <span class="ann-date">{{ ann.createdAt?.substring(0, 10) }}</span>
        </div>
        <h3 class="ann-card-title">{{ ann.title }}</h3>
        <p class="ann-card-content">{{ ann.content?.substring(0, 80) }}{{ ann.content?.length > 80 ? '...' : '' }}</p>
        <div class="ann-card-footer">
          <span class="ann-read-more">查看详情 →</span>
        </div>
      </div>
    </div>
    <a-empty v-else description="暂无公告" />

    <!-- 公告详情弹窗 -->
    <a-modal v-model:visible="modalVisible" :title="selectedAnn?.title" @cancel="selectedAnn = null"
      :footer="false" width="600px">
      <div v-if="selectedAnn">
        <div style="color:var(--text-muted);font-size:13px;margin-bottom:16px">
          {{ selectedAnn.createdAt }} |
          {{ ['系统公告', '活动通知', '规则说明'][selectedAnn.type] }}
        </div>
        <div style="white-space:pre-wrap;line-height:1.8;color:var(--text-secondary)">
          {{ selectedAnn.content }}
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import api from '../api'

const announcements = ref<any[]>([])
const selectedAnn = ref<any>(null)
const modalVisible = computed({
  get: () => !!selectedAnn.value,
  set: (val: boolean) => { if (!val) selectedAnn.value = null }
})

onMounted(async () => {
  try {
    const { data } = await api.get('/announcements')
    announcements.value = data || []
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.announcements-page {
  max-width: 900px;
  margin: 0 auto;
  padding: 16px 0;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 20px;
  color: var(--text-primary);
}

.ann-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 16px;
}

.ann-card {
  background: var(--bg-secondary, #fff);
  border-radius: 12px;
  padding: 20px;
  cursor: pointer;
  border: 1px solid var(--border-color, #e5e7eb);
  transition: all 0.25s ease;
  display: flex;
  flex-direction: column;
}

.ann-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  border-color: #10b981;
}

.ann-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.ann-tags {
  display: flex;
  gap: 6px;
}

.ann-tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.ann-tag-top {
  background: #fef2f2;
  color: #ef4444;
}

.ann-tag-0 {
  background: #eff6ff;
  color: #3b82f6;
}

.ann-tag-1 {
  background: #ecfdf5;
  color: #10b981;
}

.ann-tag-2 {
  background: #f5f3ff;
  color: #8b5cf6;
}

.ann-date {
  font-size: 13px;
  color: var(--text-muted, #9ca3af);
}

.ann-card-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: var(--text-primary, #111827);
  line-height: 1.4;
}

.ann-card-content {
  font-size: 14px;
  color: var(--text-secondary, #6b7280);
  line-height: 1.6;
  margin: 0 0 12px 0;
  flex: 1;
}

.ann-card-footer {
  display: flex;
  justify-content: flex-end;
}

.ann-read-more {
  font-size: 13px;
  color: #10b981;
  font-weight: 500;
}

.ann-card:hover .ann-read-more {
  text-decoration: underline;
}
</style>
