<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Edit, Plus, Refresh } from '@element-plus/icons-vue'
import {
  createCategory,
  listAdminCategories,
  updateCategory,
  updateCategoryEnabled,
  type CategorySaveRequest,
} from '@/api/categories'
import type { Category } from '@/types/api'

const loading = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const categories = ref<Category[]>([])
const form = reactive<CategorySaveRequest>({
  name: '',
  sortOrder: 0,
})

async function loadCategories(): Promise<void> {
  loading.value = true
  try {
    categories.value = await listAdminCategories()
  } finally {
    loading.value = false
  }
}

function startEdit(category: Category): void {
  editingId.value = category.id
  form.name = category.name
  form.sortOrder = category.sortOrder
}

function resetForm(): void {
  editingId.value = null
  form.name = ''
  form.sortOrder = 0
}

async function submitCategory(): Promise<void> {
  submitting.value = true
  try {
    if (editingId.value === null) {
      await createCategory(form)
      ElMessage.success('分类已新增')
    } else {
      await updateCategory(editingId.value, form)
      ElMessage.success('分类已更新')
    }
    resetForm()
    await loadCategories()
  } finally {
    submitting.value = false
  }
}

async function toggleEnabled(category: Category): Promise<void> {
  const response = await updateCategoryEnabled(category.id, category.enabled)
  category.enabled = response.enabled
}

onMounted(() => {
  void loadCategories()
})
</script>

<template>
  <section class="two-column category-layout">
    <el-card class="panel-card" shadow="never">
      <template #header>
        <div class="panel-title">
          <el-icon><Plus /></el-icon>
          <span>{{ editingId === null ? '新增分类' : '编辑分类' }}</span>
        </div>
      </template>
      <el-form class="stack-form" :model="form" label-position="top" @submit.prevent="submitCategory">
        <el-form-item label="名称">
          <el-input v-model="form.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sortOrder" :min="0" controls-position="right" />
        </el-form-item>
        <div class="action-row">
          <el-button type="primary" :loading="submitting" @click="submitCategory">保存</el-button>
          <el-button @click="resetForm">清空</el-button>
        </div>
      </el-form>
    </el-card>

    <section class="table-section">
      <div class="toolbar-section compact-toolbar">
        <el-button type="primary" :icon="Refresh" @click="loadCategories">刷新</el-button>
      </div>
      <el-table v-loading="loading" :data="categories" row-key="id">
        <el-table-column prop="name" label="名称" min-width="160" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="启用" width="120">
          <template #default="{ row }: { row: Category }">
            <el-switch v-model="row.enabled" @change="toggleEnabled(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }: { row: Category }">
            <el-button text :icon="Edit" @click="startEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </section>
</template>
