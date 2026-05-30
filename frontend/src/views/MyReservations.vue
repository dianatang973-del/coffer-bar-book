<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchMyReservations,
  cancelReservation,
  checkInReservation,
  rateReservation
} from '../api/reservation'

const list = ref([])
const loading = ref(false)
const filterStatus = ref('ALL')

const rateDialogVisible = ref(false)
const rateSubmitting = ref(false)
const rateTarget = ref(null)
const rateForm = reactive({ rating: 5, comment: '' })

const statusMap = {
  BOOKED: { label: '已预约', type: 'warning' },
  CHECKED_IN: { label: '已签到', type: 'success' },
  COMPLETED: { label: '已完成', type: 'info' },
  CANCELLED: { label: '已取消', type: 'danger' }
}

const filteredList = computed(() => {
  if (filterStatus.value === 'ALL') return list.value
  return list.value.filter((r) => r.status === filterStatus.value)
})

const load = async () => {
  loading.value = true
  try {
    list.value = await fetchMyReservations(1)
  } finally {
    loading.value = false
  }
}

const onCancel = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定取消座位 ${row.seatNo} 的预约吗？`,
      '取消预约',
      { type: 'warning' }
    )
  } catch {
    return
  }
  try {
    await cancelReservation(row.id)
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

const onCheckIn = async (row) => {
  try {
    await checkInReservation(row.id)
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  }
}

const openRate = (row) => {
  rateTarget.value = row
  rateForm.rating = row.rating || 5
  rateForm.comment = row.comment || ''
  rateDialogVisible.value = true
}

const submitRate = async () => {
  if (!rateTarget.value) return
  rateSubmitting.value = true
  try {
    await rateReservation(rateTarget.value.id, {
      rating: rateForm.rating,
      comment: rateForm.comment
    })
    rateDialogVisible.value = false
    await load()
  } catch (e) {
    /* 拦截器已提示 */
  } finally {
    rateSubmitting.value = false
  }
}

const canCancel = (row) => row.status === 'BOOKED'
const canCheckIn = (row) => row.status === 'BOOKED'
const canRate = (row) => row.status === 'CHECKED_IN' || row.status === 'COMPLETED'

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <el-card>
      <template #header>
        <div class="header">
          <span>📋 我的预约</span>
          <div class="actions">
            <el-radio-group v-model="filterStatus" size="small">
              <el-radio-button label="ALL">全部</el-radio-button>
              <el-radio-button label="BOOKED">已预约</el-radio-button>
              <el-radio-button label="CHECKED_IN">已签到</el-radio-button>
              <el-radio-button label="COMPLETED">已完成</el-radio-button>
              <el-radio-button label="CANCELLED">已取消</el-radio-button>
            </el-radio-group>
            <el-button :icon="'Refresh'" @click="load">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="filteredList" stripe empty-text="暂无预约">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="seatNo" label="座位号" width="90" />
        <el-table-column prop="userName" label="预约人" width="110" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type || 'info'">
              {{ statusMap[row.status]?.label || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="160">
          <template #default="{ row }">
            <el-rate v-if="row.rating" :model-value="row.rating" disabled show-score />
            <span v-else class="muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              :disabled="!canCheckIn(row)"
              @click="onCheckIn(row)"
            >签到</el-button>
            <el-button
              type="success"
              size="small"
              :disabled="!canRate(row)"
              @click="openRate(row)"
            >评价</el-button>
            <el-button
              type="danger"
              size="small"
              :disabled="!canCancel(row)"
              @click="onCancel(row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="rateDialogVisible" title="本次预约评价" width="420px">
      <el-form label-width="70px">
        <el-form-item label="座位">
          <span>{{ rateTarget?.seatNo }}（{{ rateTarget?.startTime }}）</span>
        </el-form-item>
        <el-form-item label="评分">
          <el-rate v-model="rateForm.rating" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评论">
          <el-input
            v-model="rateForm.comment"
            type="textarea"
            :rows="3"
            placeholder="说说本次的体验吧～"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rateSubmitting" @click="submitRate">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.actions {
  display: flex;
  gap: 12px;
  align-items: center;
}
.muted { color: #c0c4cc; }
</style>
