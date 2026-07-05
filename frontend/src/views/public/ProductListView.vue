<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { listPublicCategories } from '@/api/categories'
import { listProducts, type ProductListParams } from '@/api/products'
import type { Category, PageResponse, ProductListItem } from '@/types/api'
import { formatCurrency } from '@/utils/formatters'

const categories = ref<Category[]>([])
const pageData = ref<PageResponse<ProductListItem>>({
  records: [],
  total: 0,
  page: 1,
  size: 12,
  pages: 0,
})
const loading = ref(false)
const filters = reactive<ProductListParams>({
  keyword: '',
  categoryId: undefined,
  minPrice: undefined,
  maxPrice: undefined,
  page: 1,
  size: 12,
})

async function loadCategories(): Promise<void> {
  categories.value = await listPublicCategories()
}

async function loadProducts(resetPage = false): Promise<void> {
  if (resetPage) {
    filters.page = 1
  }

  loading.value = true
  try {
    pageData.value = await listProducts({
      keyword: filters.keyword || undefined,
      categoryId: filters.categoryId,
      minPrice: filters.minPrice,
      maxPrice: filters.maxPrice,
      page: filters.page,
      size: filters.size,
    })
  } finally {
    loading.value = false
  }
}

function resetFilters(): void {
  filters.keyword = ''
  filters.categoryId = undefined
  filters.minPrice = undefined
  filters.maxPrice = undefined
  void loadProducts(true)
}

function handlePageChange(page: number): void {
  filters.page = page
  void loadProducts()
}

onMounted(() => {
  void loadCategories()
  void loadProducts()
})
</script>

<template>
  <section class="toolbar-section">
    <el-form class="filter-form" :model="filters" inline>
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" placeholder="标题关键词" clearable @keyup.enter="loadProducts(true)" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="filters.categoryId" placeholder="全部分类" clearable>
          <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="最低价">
        <el-input-number v-model="filters.minPrice" :min="0" :precision="2" controls-position="right" />
      </el-form-item>
      <el-form-item label="最高价">
        <el-input-number v-model="filters.maxPrice" :min="0" :precision="2" controls-position="right" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="loadProducts(true)">搜索</el-button>
        <el-button :icon="Refresh" @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
  </section>

  <section v-loading="loading" class="product-grid">
    <RouterLink
      v-for="product in pageData.records"
      :key="product.id"
      class="product-card"
      :to="`/products/${product.id}`"
    >
      <div class="product-cover">
        <img v-if="product.coverImageUrl" :src="product.coverImageUrl" :alt="product.title" />
        <span v-else>无图片</span>
      </div>
      <div class="product-body">
        <h2>{{ product.title }}</h2>
        <div class="product-meta">
          <span>{{ product.categoryName }}</span>
          <span>{{ product.sellerNickname }}</span>
        </div>
        <strong>{{ formatCurrency(product.price) }}</strong>
      </div>
    </RouterLink>
  </section>

  <el-empty v-if="!loading && pageData.records.length === 0" description="暂无商品" />

  <div v-if="pageData.total > pageData.size" class="pagination-row">
    <el-pagination
      background
      layout="prev, pager, next"
      :current-page="pageData.page"
      :page-size="pageData.size"
      :total="pageData.total"
      @current-change="handlePageChange"
    />
  </div>
</template>
