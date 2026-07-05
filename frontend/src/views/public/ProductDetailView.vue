<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Star, Tickets } from '@element-plus/icons-vue'
import { addFavorite, removeFavorite } from '@/api/favorites'
import { createProductMessage, listProductMessages } from '@/api/messages'
import { getProductDetail } from '@/api/products'
import { createTradeAppointment } from '@/api/trades'
import { useAuthStore } from '@/stores/auth'
import type { PageResponse, ProductDetail, ProductMessage } from '@/types/api'
import { formatCurrency, productStatusLabel } from '@/utils/formatters'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const productId = computed<number>(() => Number(route.params.productId))
const product = ref<ProductDetail | null>(null)
const messages = ref<PageResponse<ProductMessage>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})
const loading = ref(false)
const messageContent = ref('')
const appointmentForm = reactive({
  appointmentTime: '',
  appointmentPlace: '',
  remark: '',
})

async function loadProduct(): Promise<void> {
  loading.value = true
  try {
    product.value = await getProductDetail(productId.value)
  } finally {
    loading.value = false
  }
}

async function loadMessages(page = 1): Promise<void> {
  messages.value = await listProductMessages(productId.value, { page, size: messages.value.size })
}

function ensureUserLogin(): boolean {
  if (authStore.isUser) {
    return true
  }
  void router.push({ path: '/login', query: { redirect: route.fullPath } })
  return false
}

async function favoriteProduct(): Promise<void> {
  if (!ensureUserLogin()) {
    return
  }
  await addFavorite(productId.value)
  ElMessage.success('已收藏')
}

async function cancelFavorite(): Promise<void> {
  if (!ensureUserLogin()) {
    return
  }
  await removeFavorite(productId.value)
  ElMessage.success('已取消收藏')
}

async function submitMessage(): Promise<void> {
  if (!ensureUserLogin()) {
    return
  }
  await createProductMessage(productId.value, messageContent.value)
  messageContent.value = ''
  await loadMessages(1)
  ElMessage.success('留言已发布')
}

async function submitAppointment(): Promise<void> {
  if (!ensureUserLogin()) {
    return
  }
  await createTradeAppointment({
    productId: productId.value,
    appointmentTime: appointmentForm.appointmentTime,
    appointmentPlace: appointmentForm.appointmentPlace,
    remark: appointmentForm.remark || undefined,
  })
  appointmentForm.appointmentTime = ''
  appointmentForm.appointmentPlace = ''
  appointmentForm.remark = ''
  ElMessage.success('预约已发起')
}

onMounted(() => {
  void loadProduct()
  void loadMessages()
})
</script>

<template>
  <section v-loading="loading" class="detail-layout">
    <div class="detail-media">
      <img v-if="product?.imageUrls.length" :src="product.imageUrls[0]" :alt="product.title" />
      <span v-else>无图片</span>
    </div>

    <div v-if="product" class="detail-panel">
      <div class="detail-heading">
        <div>
          <h2>{{ product.title }}</h2>
          <p>{{ product.categoryName }} · {{ product.sellerNickname }}</p>
        </div>
        <el-tag>{{ productStatusLabel(product.status) }}</el-tag>
      </div>
      <strong class="price-line">{{ formatCurrency(product.price) }}</strong>
      <p class="description">{{ product.description }}</p>

      <div class="image-strip" v-if="product.imageUrls.length > 1">
        <img v-for="imageUrl in product.imageUrls.slice(1)" :key="imageUrl" :src="imageUrl" :alt="product.title" />
      </div>

      <div class="action-row">
        <el-button type="primary" :icon="Star" @click="favoriteProduct">收藏</el-button>
        <el-button :icon="Star" @click="cancelFavorite">取消收藏</el-button>
      </div>
    </div>
  </section>

  <section class="two-column">
    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="panel-title">
          <el-icon><ChatDotRound /></el-icon>
          <span>留言</span>
        </div>
      </template>
      <div class="message-list">
        <div v-for="message in messages.records" :key="message.id" class="message-item">
          <strong>{{ message.nickname }}</strong>
          <span>{{ message.createdAt }}</span>
          <p>{{ message.content }}</p>
        </div>
        <el-empty v-if="messages.records.length === 0" description="暂无留言" />
      </div>
      <el-form class="stack-form" @submit.prevent="submitMessage">
        <el-input v-model="messageContent" type="textarea" :rows="3" maxlength="500" show-word-limit />
        <el-button type="primary" :icon="ChatDotRound" @click="submitMessage">发表留言</el-button>
      </el-form>
    </el-card>

    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="panel-title">
          <el-icon><Tickets /></el-icon>
          <span>交易预约</span>
        </div>
      </template>
      <el-form class="stack-form" :model="appointmentForm" label-position="top">
        <el-form-item label="交易时间">
          <el-date-picker
            v-model="appointmentForm.appointmentTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择时间"
          />
        </el-form-item>
        <el-form-item label="交易地点">
          <el-input v-model="appointmentForm.appointmentPlace" maxlength="100" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="appointmentForm.remark" type="textarea" :rows="3" maxlength="255" show-word-limit />
        </el-form-item>
        <el-button type="primary" :icon="Tickets" @click="submitAppointment">发起预约</el-button>
      </el-form>
    </el-card>
  </section>
</template>
