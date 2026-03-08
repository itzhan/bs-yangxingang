<template>
  <div>
    <h2 class="page-title">平台公告</h2>
    <a-list :bordered="false">
      <a-list-item v-for="ann in announcements" :key="ann.id" @click="selectedAnn = ann">
        <a-list-item-meta>
          <template #title>
            <a-tag v-if="ann.isTop" color="orangered" size="small" style="margin-right:8px">置顶</a-tag>
            <a-tag size="small" :color="['arcoblue','green','purple'][ann.type]">
              {{ ['系统公告','活动通知','规则说明'][ann.type] }}
            </a-tag>
            <span style="margin-left:8px;font-weight:600">{{ ann.title }}</span>
          </template>
          <template #description>
            {{ ann.createdAt?.substring(0, 10) }}
          </template>
        </a-list-item-meta>
      </a-list-item>
    </a-list>
    <a-empty v-if="announcements.length === 0" description="暂无公告" />

    <!-- 公告详情弹窗 -->
    <a-modal v-model:visible="!!selectedAnn" :title="selectedAnn?.title" @cancel="selectedAnn = null"
      :footer="false" width="600px">
      <div v-if="selectedAnn">
        <div style="color:var(--text-muted);font-size:13px;margin-bottom:16px">
          {{ selectedAnn.createdAt }} |
          {{ ['系统公告','活动通知','规则说明'][selectedAnn.type] }}
        </div>
        <div style="white-space:pre-wrap;line-height:1.8;color:var(--text-secondary)">
          {{ selectedAnn.content }}
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../api'

const announcements = ref<any[]>([])
const selectedAnn = ref<any>(null)

onMounted(async () => {
  try {
    const { data } = await api.get('/announcements')
    announcements.value = data || []
  } catch (e) { /* ignore */ }
})
</script>
