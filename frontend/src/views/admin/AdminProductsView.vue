<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Document, Refresh, SwitchButton } from '@element-plus/icons-vue'
import { approveProduct, getAdminProductDetail, listPendingReviewProducts, rejectProduct } from '@/api/admin'
import type { AdminPendingProduct, AdminProductDetail, PageResponse } from '@/types/api'
import { formatCurrency, productStatusLabel } from '@/utils/formatters'

const loading = ref(false)
const detailVisible = ref(false)
const detail = ref<AdminProductDetail | null>(null)
const pageData = ref<PageResponse<AdminPendingProduct>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})

async function loadProducts(page = 1): Promise<void> {
  loading.value = true
  try {
    pageData.value = await listPendingReviewProducts({ page, size: pageData.value.size })
  } finally {
    loading.value = false
  }
}

async function openDetail(productId: number): Promise<void> {
  detail.value = await getAdminProductDetail(productId)
  detailVisible.value = true
}

async function approve(productId: number): Promise<void> {
  await approveProduct(productId)
  ElMessage.success('已通过审核')
  await loadProducts(pageData.value.page)
}

async function reject(productId: number): Promise<void> {
  const result = await ElMessageBox.prompt('驳回原因', '驳回商品', {
    confirmButtonText: '驳回',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputValidator: (value: string) => value.trim().length > 0 || '请填写驳回原因',
  })
  await rejectProduct(productId, result.value)
  ElMessage.success('已驳回')
  await loadProducts(pageData.value.page)
}

onMounted(() => {
  void loadProducts()
})
</script>

<template>
  <section class="toolbar-section">
    <el-button type="primary" :icon="Refresh" @click="loadProducts(pageData.page)">刷新</el-button>
  </section>

  <section class="table-section">
    <el-table v-loading="loading" :data="pageData.records" row-key="id">
      <el-table-column prop="title" label="商品" min-width="240" />
      <el-table-column prop="sellerNickname" label="卖家" width="140" />
      <el-table-column label="价格" width="140">
        <template #default="{ row }: { row: AdminPendingProduct }">{{ formatCurrency(row.price) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }: { row: AdminPendingProduct }">
          <el-tag>{{ productStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="提交时间" width="180" />
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }: { row: AdminPendingProduct }">
          <el-button text :icon="Document" @click="openDetail(row.id)">详情</el-button>
          <el-button text type="primary" :icon="Check" @click="approve(row.id)">通过</el-button>
          <el-button text type="danger" :icon="SwitchButton" @click="reject(row.id)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <div v-if="pageData.total > pageData.size" class="pagination-row">
    <el-pagination
      background
      layout="prev, pager, next"
      :current-page="pageData.page"
      :page-size="pageData.size"
      :total="pageData.total"
      @current-change="loadProducts"
    />
  </div>

  <el-drawer v-model="detailVisible" title="商品详情" size="520px">
    <div v-if="detail" class="drawer-content">
      <h2>{{ detail.title }}</h2>
      <p>{{ detail.categoryName }} · {{ detail.sellerNickname }}</p>
      <strong>{{ formatCurrency(detail.price) }}</strong>
      <p>{{ detail.description }}</p>
      <div class="image-strip">
        <img v-for="imageUrl in detail.imageUrls" :key="imageUrl" :src="imageUrl" :alt="detail.title" />
      </div>
    </div>
  </el-drawer>
</template>
