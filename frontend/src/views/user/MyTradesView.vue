<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Close, Finished, Refresh } from '@element-plus/icons-vue'
import {
  cancelTradeAppointment,
  completeTradeAppointment,
  confirmTradeAppointment,
  listMyTradeAppointments,
} from '@/api/trades'
import { useAuthStore } from '@/stores/auth'
import type { PageResponse, TradeAppointment, TradeAppointmentRole, TradeAppointmentStatus } from '@/types/api'
import { tradeRoleLabel, tradeStatusLabel } from '@/utils/formatters'

const authStore = useAuthStore()
const loading = ref(false)
const roles: TradeAppointmentRole[] = ['BUYER', 'SELLER']
const statuses: TradeAppointmentStatus[] = ['PENDING_SELLER_CONFIRMATION', 'CONFIRMED', 'CANCELLED', 'COMPLETED']
const filters = reactive({
  role: undefined as TradeAppointmentRole | undefined,
  status: undefined as TradeAppointmentStatus | undefined,
  page: 1,
  size: 10,
})
const pageData = ref<PageResponse<TradeAppointment>>({
  records: [],
  total: 0,
  page: 1,
  size: 10,
  pages: 0,
})

async function loadTrades(): Promise<void> {
  loading.value = true
  try {
    pageData.value = await listMyTradeAppointments(filters)
  } finally {
    loading.value = false
  }
}

function handlePageChange(page: number): void {
  filters.page = page
  void loadTrades()
}

function isSeller(row: TradeAppointment): boolean {
  return authStore.user?.id === row.sellerId
}

function canCancel(row: TradeAppointment): boolean {
  return row.status === 'PENDING_SELLER_CONFIRMATION' || row.status === 'CONFIRMED'
}

async function confirmAppointment(row: TradeAppointment): Promise<void> {
  await confirmTradeAppointment(row.id)
  ElMessage.success('已确认预约')
  await loadTrades()
}

async function cancelAppointment(row: TradeAppointment): Promise<void> {
  await cancelTradeAppointment(row.id)
  ElMessage.success('已取消预约')
  await loadTrades()
}

async function completeAppointment(row: TradeAppointment): Promise<void> {
  await completeTradeAppointment(row.id)
  ElMessage.success('交易已完成')
  await loadTrades()
}

onMounted(() => {
  void loadTrades()
})
</script>

<template>
  <section class="toolbar-section">
    <el-form inline>
      <el-form-item label="身份">
        <el-select v-model="filters.role" placeholder="全部身份" clearable>
          <el-option v-for="role in roles" :key="role" :label="tradeRoleLabel(role)" :value="role" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="filters.status" placeholder="全部状态" clearable>
          <el-option v-for="status in statuses" :key="status" :label="tradeStatusLabel(status)" :value="status" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Refresh" @click="loadTrades">刷新</el-button>
      </el-form-item>
    </el-form>
  </section>

  <section class="table-section">
    <el-table v-loading="loading" :data="pageData.records" row-key="id">
      <el-table-column prop="productTitle" label="商品" min-width="220" />
      <el-table-column label="买家 / 卖家" min-width="180">
        <template #default="{ row }: { row: TradeAppointment }">
          <span>{{ row.buyerNickname }} / {{ row.sellerNickname }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="appointmentTime" label="时间" width="180" />
      <el-table-column prop="appointmentPlace" label="地点" min-width="180" />
      <el-table-column label="状态" width="140">
        <template #default="{ row }: { row: TradeAppointment }">
          <el-tag>{{ tradeStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }: { row: TradeAppointment }">
          <el-button
            v-if="isSeller(row) && row.status === 'PENDING_SELLER_CONFIRMATION'"
            text
            type="primary"
            :icon="Check"
            @click="confirmAppointment(row)"
          >
            确认
          </el-button>
          <el-button
            v-if="isSeller(row) && row.status === 'CONFIRMED'"
            text
            type="success"
            :icon="Finished"
            @click="completeAppointment(row)"
          >
            完成
          </el-button>
          <el-button v-if="canCancel(row)" text type="danger" :icon="Close" @click="cancelAppointment(row)">取消</el-button>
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
