<template>
  <div>
    <h2 class="page-title">发布物品</h2>
    <a-card style="max-width:700px">
      <a-form :model="form" @submit="handleSubmit" layout="vertical">
        <a-form-item field="title" label="物品标题" :rules="[{required:true,message:'请输入标题'}]">
          <a-input v-model="form.title" placeholder="如：高等数学教材第七版" />
        </a-form-item>
        <a-form-item field="categoryId" label="分类" :rules="[{required:true,message:'请选择分类'}]">
          <a-select v-model="form.categoryId" placeholder="选择分类">
            <a-option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</a-option>
          </a-select>
        </a-form-item>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item field="price" label="售价(元)" :rules="[{required:true,message:'请输入价格'}]">
              <a-input-number v-model="form.price" :min="0" :precision="2" placeholder="0.00" style="width:100%" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item field="originalPrice" label="原价(元)">
              <a-input-number v-model="form.originalPrice" :min="0" :precision="2" placeholder="0.00" style="width:100%" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item field="quality" label="成色 (1-10)">
          <a-slider v-model="form.quality" :min="1" :max="10" :marks="{1:'1成新',5:'5成新',10:'全新'}" />
        </a-form-item>
        <a-form-item field="campusArea" label="取货地点">
          <a-input v-model="form.campusArea" placeholder="如：新郑校区" />
        </a-form-item>
        <a-form-item field="description" label="描述">
          <a-textarea v-model="form.description" placeholder="详细描述物品信息..." :max-length="500" show-word-limit />
        </a-form-item>
        <a-form-item label="图片">
          <a-upload :action="'/api/upload'" :headers="{ Authorization: 'Bearer ' + userStore.token }"
            list-type="picture-card" :limit="5" @success="onUploadSuccess" accept="image/*" />
        </a-form-item>
        <a-button type="primary" html-type="submit" :loading="loading" size="large" style="border-radius:8px">
          发布物品
        </a-button>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import api from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const categories = ref<any[]>([])
const imageUrls = ref<string[]>([])
const form = ref({
  title: '', categoryId: undefined, price: undefined,
  originalPrice: undefined, quality: 7, campusArea: '',
  description: '', imageUrls: [] as string[],
})

const onUploadSuccess = (file: any) => {
  if (file.response?.data) {
    imageUrls.value.push(file.response.data)
  }
}

const handleSubmit = async () => {
  if (!form.value.title || !form.value.categoryId || !form.value.price) return
  loading.value = true
  try {
    form.value.imageUrls = imageUrls.value
    await api.post('/items', form.value)
    Message.success('发布成功，等待审核')
    router.push('/my/items')
  } catch (e) { /* handled */ }
  finally { loading.value = false }
}

onMounted(async () => {
  const { data } = await api.get('/categories')
  categories.value = data
})
</script>
