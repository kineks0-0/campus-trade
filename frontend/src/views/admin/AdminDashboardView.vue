<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAdminStatisticsOverview } from '@/api/admin'
import type { AdminStatisticsOverview } from '@/types/api'

const loading = ref(false)
const overview = ref<AdminStatisticsOverview>({
  productTotal: 0,
  onShelfProductTotal: 0,
  soldProductTotal: 0,
  userTotal: 0,
})

async function loadOverview(): Promise<void> {
  loading.value = true
  try {
    overview.value = await getAdminStatisticsOverview()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  void loadOverview()
})
</script>

<template>
  <section class="toolbar-section">
    <el-button type="primary" :icon="Refresh" :loading="loading" @click="loadOverview">刷新</el-button>
  </section>

  <section v-loading="loading" class="stat-grid">
    <div class="stat-item">
      <span>商品总数</span>
      <strong>{{ overview.productTotal }}</strong>
    </div>
    <div class="stat-item">
      <span>已上架商品</span>
      <strong>{{ overview.onShelfProductTotal }}</strong>
    </div>
    <div class="stat-item">
      <span>已交易商品</span>
      <strong>{{ overview.soldProductTotal }}</strong>
    </div>
    <div class="stat-item">
      <span>用户总数</span>
      <strong>{{ overview.userTotal }}</strong>
    </div>
  </section>
</template>
