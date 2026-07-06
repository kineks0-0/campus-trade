<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Setting } from '@element-plus/icons-vue'
import { getPlatformSettings, updatePlatformSettings } from '@/api/admin'

const loading = ref(false)
const submitting = ref(false)
const form = reactive({
  autoApproveProductReview: false,
})

async function loadSettings(): Promise<void> {
  loading.value = true
  try {
    const settings = await getPlatformSettings()
    form.autoApproveProductReview = settings.autoApproveProductReview
  } finally {
    loading.value = false
  }
}

async function saveSettings(): Promise<void> {
  submitting.value = true
  try {
    const settings = await updatePlatformSettings({
      autoApproveProductReview: form.autoApproveProductReview,
    })
    form.autoApproveProductReview = settings.autoApproveProductReview
    ElMessage.success('平台设置已保存')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  void loadSettings()
})
</script>

<template>
  <section class="toolbar-section">
    <div class="panel-title">
      <el-icon><Setting /></el-icon>
      <span>商品审核设置</span>
    </div>
    <el-button :icon="Refresh" :loading="loading" @click="loadSettings">刷新</el-button>
  </section>

  <el-card v-loading="loading" class="panel-card settings-card" shadow="never">
    <template #header>
      <div class="panel-title">
        <el-icon><Setting /></el-icon>
        <span>自动审批</span>
      </div>
    </template>
    <el-form class="stack-form" :model="form" label-position="top" @submit.prevent="saveSettings">
      <el-form-item label="自动通过所有商品审批">
        <div class="settings-control">
          <el-switch v-model="form.autoApproveProductReview" />
          <span>开启后仅影响新发布商品，不处理已有待审核商品。</span>
        </div>
      </el-form-item>
      <div class="action-row">
        <el-button type="primary" :loading="submitting" @click="saveSettings">保存设置</el-button>
      </div>
    </el-form>
  </el-card>
</template>
