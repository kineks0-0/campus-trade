<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Delete, Upload } from '@element-plus/icons-vue'
import { listPublicCategories } from '@/api/categories'
import { publishProduct, uploadProductImage } from '@/api/products'
import type { Category } from '@/types/api'
import { formatCurrency } from '@/utils/formatters'

const router = useRouter()
const categories = ref<Category[]>([])
const uploading = ref(false)
const submitting = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const maxUploadSize = 2.5 * 1024 * 1024
const allowedMimeTypes = new Set(['image/jpeg', 'image/png', 'image/webp'])
const form = reactive({
  categoryId: undefined as number | undefined,
  title: '',
  description: '',
  price: undefined as number | undefined,
  imageUrls: [] as string[],
})

async function loadCategories(): Promise<void> {
  categories.value = await listPublicCategories()
}

function openFilePicker(): void {
  fileInput.value?.click()
}

async function handleFileChange(event: Event): Promise<void> {
  const input = event.target
  if (!(input instanceof HTMLInputElement)) {
    return
  }

  const files = Array.from(input.files ?? [])
  input.value = ''
  uploading.value = true
  try {
    for (const file of files) {
      if (!allowedMimeTypes.has(file.type)) {
        ElMessage.error('仅支持 JPG、PNG、WEBP 图片')
        continue
      }
      if (file.size > maxUploadSize) {
        ElMessage.error('单张图片不能超过 2.5MiB')
        continue
      }
      const response = await uploadProductImage(file)
      form.imageUrls.push(response.imageUrl)
    }
  } finally {
    uploading.value = false
  }
}

function removeImage(imageUrl: string): void {
  form.imageUrls = form.imageUrls.filter((item) => item !== imageUrl)
}

async function submitProduct(): Promise<void> {
  if (form.categoryId === undefined || form.price === undefined) {
    ElMessage.error('请填写商品分类和价格')
    return
  }

  submitting.value = true
  try {
    const response = await publishProduct({
      categoryId: form.categoryId,
      title: form.title,
      description: form.description,
      price: form.price,
      imageUrls: form.imageUrls,
    })
    ElMessage.success(`已提交审核，状态：${response.status}`)
    void router.push('/user/products')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  void loadCategories()
})
</script>

<template>
  <section class="form-layout">
    <el-form class="stack-form wide-form" :model="form" label-position="top" @submit.prevent="submitProduct">
      <el-form-item label="商品分类">
        <el-select v-model="form.categoryId" placeholder="选择分类">
          <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="商品标题">
        <el-input v-model="form.title" maxlength="80" show-word-limit />
      </el-form-item>
      <el-form-item label="商品价格">
        <el-input-number v-model="form.price" :min="0.01" :precision="2" controls-position="right" />
        <span v-if="form.price !== undefined" class="inline-hint">{{ formatCurrency(form.price) }}</span>
      </el-form-item>
      <el-form-item label="商品描述">
        <el-input v-model="form.description" type="textarea" :rows="6" />
      </el-form-item>
      <el-form-item label="商品图片">
        <input ref="fileInput" class="hidden-input" type="file" accept="image/jpeg,image/png,image/webp" multiple @change="handleFileChange" />
        <el-button :icon="Upload" :loading="uploading" @click="openFilePicker">上传图片</el-button>
        <div class="image-strip upload-strip">
          <div v-for="imageUrl in form.imageUrls" :key="imageUrl" class="uploaded-image">
            <img :src="imageUrl" alt="商品图片" />
            <el-button circle :icon="Delete" @click="removeImage(imageUrl)" />
          </div>
        </div>
      </el-form-item>
      <el-button type="primary" :loading="submitting" @click="submitProduct">提交审核</el-button>
    </el-form>
  </section>
</template>
