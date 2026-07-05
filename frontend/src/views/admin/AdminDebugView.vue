<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Setting } from '@element-plus/icons-vue'
import { getDebugStatus, seedDebugData } from '@/api/admin'
import type { DebugSeedResult, DebugStatus } from '@/types/api'

const loading = ref(false)
const seeding = ref(false)
const status = ref<DebugStatus | null>(null)
const seedResult = ref<DebugSeedResult | null>(null)

const debugEnabledLabel = computed<string>(() => (status.value?.enabled ? '已启用' : '未启用'))

async function loadStatus(): Promise<void> {
  loading.value = true
  try {
    status.value = await getDebugStatus()
  } finally {
    loading.value = false
  }
}

async function seedData(): Promise<void> {
  seeding.value = true
  try {
    seedResult.value = await seedDebugData()
    status.value = seedResult.value.status
    ElMessage.success('演示数据已填充')
  } finally {
    seeding.value = false
  }
}

onMounted(() => {
  void loadStatus()
})
</script>

<template>
  <section class="toolbar-section">
    <div class="debug-status-line">
      <el-tag :type="status?.enabled ? 'success' : 'info'">{{ debugEnabledLabel }}</el-tag>
      <span v-if="status?.adminUsername">默认管理员账号：{{ status.adminUsername }}</span>
    </div>
    <div class="action-row">
      <el-button :icon="Refresh" :loading="loading" @click="loadStatus">刷新</el-button>
      <el-button
        type="primary"
        :icon="Setting"
        :disabled="!status?.enabled"
        :loading="seeding"
        @click="seedData"
      >
        填充演示数据
      </el-button>
    </div>
  </section>

  <el-alert
    v-if="status && !status.enabled"
    class="debug-alert"
    title="调试工具未启用"
    type="info"
    :closable="false"
  />

  <section v-loading="loading" class="stat-grid">
    <div class="stat-item">
      <span>演示分类</span>
      <strong>{{ status?.demoCategoryCount ?? 0 }}</strong>
    </div>
    <div class="stat-item">
      <span>演示用户</span>
      <strong>{{ status?.demoUserCount ?? 0 }}</strong>
    </div>
    <div class="stat-item">
      <span>演示商品</span>
      <strong>{{ status?.demoProductCount ?? 0 }}</strong>
    </div>
  </section>

  <el-card v-if="seedResult" class="panel-card debug-result-card" shadow="never">
    <template #header>
      <div class="panel-title">
        <el-icon><Setting /></el-icon>
        <span>最近填充结果</span>
      </div>
    </template>
    <div class="stat-grid">
      <div class="stat-item">
        <span>新增分类</span>
        <strong>{{ seedResult.createdCategoryCount }}</strong>
      </div>
      <div class="stat-item">
        <span>新增用户</span>
        <strong>{{ seedResult.createdUserCount }}</strong>
      </div>
      <div class="stat-item">
        <span>新增商品</span>
        <strong>{{ seedResult.createdProductCount }}</strong>
      </div>
    </div>
  </el-card>
</template>
