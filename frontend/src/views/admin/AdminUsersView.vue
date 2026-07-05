<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { listAdminUsers } from '@/api/admin'
import type { AdminUser, PageResponse } from '@/types/api'
import { userRoleLabel } from '@/utils/formatters'

const loading = ref(false)
const filters = reactive({
  keyword: '',
  page: 1,
  size: 10,
})
const pageData = ref<PageResponse<AdminUser>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})

async function loadUsers(page = filters.page): Promise<void> {
  filters.page = page
  loading.value = true
  try {
    pageData.value = await listAdminUsers({
      keyword: filters.keyword || undefined,
      page: filters.page,
      size: filters.size,
    })
  } finally {
    loading.value = false
  }
}

function resetFilters(): void {
  filters.keyword = ''
  void loadUsers(1)
}

onMounted(() => {
  void loadUsers()
})
</script>

<template>
  <section class="toolbar-section">
    <el-form inline>
      <el-form-item label="关键词">
        <el-input v-model="filters.keyword" placeholder="账号或昵称" clearable @keyup.enter="loadUsers(1)" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="loadUsers(1)">搜索</el-button>
        <el-button :icon="Refresh" @click="resetFilters">重置</el-button>
      </el-form-item>
    </el-form>
  </section>

  <section class="table-section">
    <el-table v-loading="loading" :data="pageData.records" row-key="id">
      <el-table-column prop="username" label="账号" min-width="160" />
      <el-table-column prop="nickname" label="昵称" min-width="160" />
      <el-table-column label="角色" width="120">
        <template #default="{ row }: { row: AdminUser }">
          <el-tag>{{ userRoleLabel(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="productCount" label="发布数" width="120" />
      <el-table-column prop="createdAt" label="注册时间" width="180" />
    </el-table>
  </section>

  <div v-if="pageData.total > pageData.size" class="pagination-row">
    <el-pagination
      background
      layout="prev, pager, next"
      :current-page="pageData.page"
      :page-size="pageData.size"
      :total="pageData.total"
      @current-change="loadUsers"
    />
  </div>
</template>
