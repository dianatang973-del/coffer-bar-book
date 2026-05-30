<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { fetchSeats, createReservation } from '../api/reservation'

const seats = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const selectedSeat = ref(null)
const formRef = ref(null)

const form = reactive({
  userName: '访客001',
  userId: 1,
  range: []
})

const rules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  range: [
    {
      required: true,
      validator: (_, value, cb) => {
        if (!value || value.length !== 2) return cb(new Error('请选择起止时间'))
        const [s, e] = value
        if (new Date(e) <= new Date(s)) return cb(new Error('结束时间需晚于开始时间'))
        cb()
      },
      trigger: 'change'
    }
  ]
}

// 把扁平座位列表整理成 row -> [seats] 结构，便于网格渲染
const seatGrid = computed(() => {
  const map = new Map()
  for (const s of seats.value) {
    if (!map.has(s.row)) map.set(s.row, [])
    map.get(s.row).push(s)
  }
  return [...map.entries()]
    .sort((a, b) => a[0] - b[0])
    .map(([row, list]) => ({
      row,
      area: list[0]?.area,
      seats: list.sort((a, b) => a.col - b.col)
    }))
})

const statusMeta = {
  FREE: { text: '空闲', color: '#67c23a', clickable: true },
  RESERVED: { text: '已预约', color: '#e6a23c', clickable: false },
  OCCUPIED: { text: '使用中', color: '#f56c6c', clickable: false }
}

const loadSeats = async () => {
  loading.value = true
  try {
    seats.value = await fetchSeats()
  } finally {
    loading.value = false
  }
}

const onSeatClick = (seat) => {
  if (seat.status !== 'FREE') {
    ElMessage.warning(`座位 ${seat.seatNo} 当前${statusMeta[seat.status]?.text}，无法预约`)
    return
  }
  selectedSeat.value = seat
  // 默认时段：现在 ~ 2 小时后
  const now = new Date()
  const later = new Date(now.getTime() + 2 * 60 * 60 * 1000)
  form.range = [now, later]
  dialogVisible.value = true
}

const formatDateTime = (d) => {
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const submit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      await createReservation({
        userId: form.userId,
        userName: form.userName,
        seatId: selectedSeat.value.id,
        startTime: formatDateTime(form.range[0]),
        endTime: formatDateTime(form.range[1])
      })
      dialogVisible.value = false
      await loadSeats()
    } catch (e) {
      // http 拦截器已提示
    } finally {
      submitting.value = false
    }
  })
}

onMounted(loadSeats)
</script>

<template>
  <div v-loading="loading">
    <el-card class="legend-card">
      <div class="legend">
        <div class="legend-item"><span class="dot free" />空闲（点击预约）</div>
        <div class="legend-item"><span class="dot reserved" />已预约</div>
        <div class="legend-item"><span class="dot occupied" />使用中</div>
        <el-button type="primary" plain @click="loadSeats" :icon="'Refresh'">刷新</el-button>
      </div>
    </el-card>

    <el-card class="hall-card">
      <template #header>
        <div class="hall-header">
          <span>🪟 大堂座位布局</span>
          <span class="tip">点击空闲座位发起预约</span>
        </div>
      </template>

      <div class="entrance">— 入 口 —</div>

      <div v-for="row in seatGrid" :key="row.row" class="seat-row">
        <div class="row-label">{{ row.area }} · 第{{ row.row }}排</div>
        <div class="seat-line">
          <div
            v-for="s in row.seats"
            :key="s.id"
            class="seat"
            :class="['seat-' + s.status.toLowerCase(), { hoverable: s.status === 'FREE' }]"
            :title="`${s.seatNo} - ${statusMeta[s.status].text}`"
            @click="onSeatClick(s)"
          >
            <div class="seat-no">{{ s.seatNo }}</div>
            <div class="seat-status">{{ statusMeta[s.status].text }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="`预约座位 - ${selectedSeat?.seatNo} (${selectedSeat?.area})`"
      width="480px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="userName">
          <el-input v-model="form.userName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="时间段" prop="range">
          <el-date-picker
            v-model="form.range"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确认预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.legend-card {
  margin-bottom: 16px;
}
.legend {
  display: flex;
  align-items: center;
  gap: 24px;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #555;
}
.dot {
  width: 14px;
  height: 14px;
  border-radius: 4px;
  display: inline-block;
}
.dot.free { background: #67c23a; }
.dot.reserved { background: #e6a23c; }
.dot.occupied { background: #f56c6c; }

.hall-card {
  background: #fff;
}
.hall-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.tip { color: #999; font-size: 13px; }

.entrance {
  text-align: center;
  color: #a47148;
  font-weight: 600;
  margin: 4px 0 18px;
  letter-spacing: 4px;
}

.seat-row {
  margin-bottom: 18px;
}
.row-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
  padding-left: 4px;
}
.seat-line {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}
.seat {
  width: 80px;
  height: 70px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  user-select: none;
  transition: transform 0.15s, box-shadow 0.15s;
  border: 2px solid transparent;
}
.seat-no {
  font-size: 18px;
  font-weight: 600;
}
.seat-status {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}
.seat-free {
  background: linear-gradient(135deg, #85ce61, #67c23a);
  cursor: pointer;
}
.seat-reserved {
  background: linear-gradient(135deg, #ebb563, #e6a23c);
  cursor: not-allowed;
}
.seat-occupied {
  background: linear-gradient(135deg, #f78989, #f56c6c);
  cursor: not-allowed;
}
.hoverable:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 14px rgba(0, 0, 0, 0.15);
  border-color: #fff;
}
</style>
