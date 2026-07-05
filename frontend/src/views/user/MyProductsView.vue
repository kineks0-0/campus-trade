<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, SoldOut } from '@element-plus/icons-vue'
import { listMyProducts, offShelfMyProduct } from '@/api/products'
import type { MyProductListItem, PageResponse, ProductStatus } from '@/types/api'
import { formatCurrency, productStatusLabel } from '@/utils/formatters'

const loading = ref(false)
const filters = reactive({
  status: undefined as ProductStatus | undefined,
  page: 1,
  size: 10,
})
const pageData = ref<PageResponse<MyProductListItem>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})

const statuses: ProductStatus[] = ['PENDING_REVIEW', 'ON_SHELF', 'REJECTED', 'OFF_SHELF', 'SOLD']

async function loadProducts(): Promise<void> {
  loading.value = true
  try {
    pageData.value = await listMyProducts(filters)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number): void {
  filters.page = page
  void loadProducts()
}

async function offShelf(productId: number): Promise<void> {
  await offShelfMyProduct(productId)
  ElMessage.success('已下架')
  await loadProducts()
}

onMounted(() => {
  void loadProducts()
})
</script>

<template>
  <section class="toolbar-section">
    <el-form inline>
      <el-form-item label="状态">
        <el-select v-model="filters.status" placeholder="全部状态" clearable>
          <el-option v-for="status in statuses" :key="status" :label="productStatusLabel(status)" :value="status" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Refresh" @click="loadProducts">刷新</el-button>
        <RouterLink to="/user/products/new">
          <el-button>发布商品</el-button>
        </RouterLink>
      </el-form-item>
    </el-form>
  </section>

  <section class="table-section">
    <el-table v-loading="loading" :data="pageData.records" row-key="id">
      <el-table-column label="商品" min-width="260">
        <template #default="{ row }: { row: MyProductListItem }">
          <div class="table-product">
            <img v-if="row.coverImageUrl" :src="row.coverImageUrl" :alt="row.title" />
            <div v-else class="table-cover-empty">无图</div>
            <div>
              <RouterLink :to="`/products/${row.id}`">{{ row.title }}</RouterLink>
              <p>{{ row.createdAt }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="价格" width="140">
        <template #default="{ row }: { row: MyProductListItem }">{{ formatCurrency(row.price) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }: { row: MyProductListItem }">
          <el-tag>{{ productStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }: { row: MyProductListItem }">
          <el-button v-if="row.status === 'ON_SHELF'" text type="danger" :icon="SoldOut" @click="offShelf(row.id)">下架</el-button>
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
      @current-change="handlePageChange"
    />
  </div>
</template>
