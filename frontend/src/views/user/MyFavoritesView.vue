<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Refresh } from '@element-plus/icons-vue'
import { listMyFavorites, removeFavorite } from '@/api/favorites'
import type { FavoriteProduct, PageResponse } from '@/types/api'
import { formatCurrency, productStatusLabel } from '@/utils/formatters'

const loading = ref(false)
const pageData = ref<PageResponse<FavoriteProduct>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})

async function loadFavorites(page = 1): Promise<void> {
  loading.value = true
  try {
    pageData.value = await listMyFavorites({ page, size: pageData.value.size })
  } finally {
    loading.value = false
  }
}

async function remove(productId: number): Promise<void> {
  await removeFavorite(productId)
  ElMessage.success('已取消收藏')
  await loadFavorites(pageData.value.page)
}

onMounted(() => {
  void loadFavorites()
})
</script>

<template>
  <section class="toolbar-section">
    <el-button type="primary" :icon="Refresh" @click="loadFavorites()">刷新</el-button>
  </section>

  <section class="table-section">
    <el-table v-loading="loading" :data="pageData.records" row-key="productId">
      <el-table-column label="商品" min-width="260">
        <template #default="{ row }: { row: FavoriteProduct }">
          <div class="table-product">
            <img v-if="row.coverImageUrl" :src="row.coverImageUrl" :alt="row.title" />
            <div v-else class="table-cover-empty">无图</div>
            <div>
              <RouterLink :to="`/products/${row.productId}`">{{ row.title }}</RouterLink>
              <p>{{ row.createdAt }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="140">
        <template #default="{ row }: { row: FavoriteProduct }">{{ formatCurrency(row.price) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }: { row: FavoriteProduct }">
          <el-tag>{{ productStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }: { row: FavoriteProduct }">
          <el-button text type="danger" :icon="Delete" @click="remove(row.productId)">取消收藏</el-button>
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
      @current-change="loadFavorites"
    />
  </div>
</template>
