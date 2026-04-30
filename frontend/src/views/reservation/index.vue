<template>
  <div class="reservation-management">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>实验室列表</span>
          </template>
          <el-input
            v-model="searchLab"
            placeholder="搜索实验室"
            prefix-icon="Search"
            clearable
            style="margin-bottom: 15px"
          />
          <el-menu
            :default-active="selectedLabId?.toString()"
            @select="handleLabSelect"
            active-text-color="#409EFF"
          >
            <el-menu-item
              v-for="lab in filteredLaboratories"
              :key="lab.id"
              :index="lab.id.toString()"
            >
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ lab.labName }}</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :span="18">
        <el-card>
          <template #header>
            <div class="card-header">
              <div class="calendar-header">
                <el-button-group>
                  <el-button @click="prevMonth">
                    <el-icon><ArrowLeft /></el-icon>
                  </el-button>
                  <el-button @click="nextMonth">
                    <el-icon><ArrowRight /></el-icon>
                  </el-button>
                  <el-button @click="today">今天</el-button>
                </el-button-group>
                <span class="calendar-title">{{ currentMonth }}</span>
              </div>
              <el-button type="primary" @click="handleAdd" :disabled="!selectedLabId">
                <el-icon><Plus /></el-icon>
                新增预约
              </el-button>
            </div>
          </template>
          <div class="calendar-container">
            <div class="calendar-week-header">
              <div v-for="day in weekDays" :key="day" class="week-day" :class="{ weekend: day === '六' || day === '日' }">
                {{ day }}
              </div>
            </div>
            <div class="calendar-days">
              <div
                v-for="(day, index) in calendarDays"
                :key="index"
                class="calendar-day"
                :class="{
                  'other-month': day.otherMonth,
                  'today': day.isToday,
                  'selected': day.date === selectedDate
                }"
                @click="selectDate(day)"
              >
                <div class="day-number">{{ day.day }}</div>
                <div class="day-events">
                  <div
                    v-for="(event, eventIndex) in day.events.slice(0, 3)"
                    :key="eventIndex"
                    class="event-item"
                    :class="'event-status-' + event.status"
                    @click.stop="viewEvent(event)"
                  >
                    {{ event.timeSlotStart }} - {{ event.timeSlotEnd }}
                  </div>
                  <div v-if="day.events.length > 3" class="event-more">
                    +{{ day.events.length - 3 }} 更多
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px" v-if="selectedDateReservations.length > 0">
          <template #header>
            <span>{{ selectedDate }} 预约详情</span>
          </template>
          <el-table :data="selectedDateReservations" stripe>
            <el-table-column prop="reservationNo" label="预约编号" width="180" />
            <el-table-column prop="timeSlotStart" label="开始时间" width="100">
              <template #default="scope">
                {{ scope.row.timeSlotStart }}
              </template>
            </el-table-column>
            <el-table-column prop="timeSlotEnd" label="结束时间" width="100">
              <template #default="scope">
                {{ scope.row.timeSlotEnd }}
              </template>
            </el-table-column>
            <el-table-column prop="purpose" label="使用目的" />
            <el-table-column prop="participants" label="参与人数" width="100" />
            <el-table-column prop="status" label="状态" width="120">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" type="primary" @click="handleView(scope.row)">查看</el-button>
                <el-button
                  size="small"
                  type="warning"
                  @click="handleCancel(scope.row)"
                  :disabled="scope.row.status === 3 || scope.row.status === 4"
                >
                  取消
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="实验室">
          <el-select v-model="form.laboratoryId" placeholder="请选择实验室" style="width: 100%" filterable disabled>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期" prop="reservationDate">
          <el-date-picker
            v-model="form.reservationDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="timeSlotStart">
          <el-time-select v-model="form.timeSlotStart" placeholder="开始时间" style="width: 150px" />
          <span style="margin: 0 10px">-</span>
          <el-time-select v-model="form.timeSlotEnd" placeholder="结束时间" style="width: 150px" />
          <el-button type="primary" size="small" @click="handleCheckConflict">检查冲突</el-button>
        </el-form-item>
        <el-form-item v-if="conflictResult">
          <el-alert
            :title="conflictResult.hasConflict ? '存在时间冲突' : '时间段可用'"
            :type="conflictResult.hasConflict ? 'error' : 'success'"
            :closable="false"
            show-icon
          >
            <template #default v-if="conflictResult.hasConflict">
              <div v-for="(conflict, index) in conflictResult.conflicts" :key="index" class="conflict-item">
                {{ conflict.timeSlotStart }} - {{ conflict.timeSlotEnd }}
              </div>
            </template>
          </el-alert>
        </el-form-item>
        <el-form-item label="使用目的" prop="purpose">
          <el-input v-model="form.purpose" placeholder="请输入使用目的" />
        </el-form-item>
        <el-form-item label="参与人数">
          <el-input-number v-model="form.participants" :min="1" style="width: 200px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预约编号">{{ currentDetail.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.status)">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="实验室">{{ currentDetail.laboratoryName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentDetail.reservationDate }}</el-descriptions-item>
        <el-descriptions-item label="时间段">{{ currentDetail.timeSlotStart }} - {{ currentDetail.timeSlotEnd }}</el-descriptions-item>
        <el-descriptions-item label="参与人数">{{ currentDetail.participants }}</el-descriptions-item>
        <el-descriptions-item label="使用目的" :span="2">{{ currentDetail.purpose }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审批时间">{{ currentDetail.approveTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审批备注" :span="2">{{ currentDetail.approveRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getLaboratoryList } from '@/api/laboratory'
import {
  getReservationsByLabAndDate,
  getAvailableTimeSlots,
  checkConflict,
  addReservation,
  cancelReservation
} from '@/api/reservation'

const userStore = useUserStore()

const searchLab = ref('')
const selectedLabId = ref(null)
const laboratoryList = ref([])
const reservations = ref([])
const conflictResult = ref(null)
const submitLoading = ref(false)

const currentDate = ref(dayjs())
const selectedDate = ref(null)
const selectedDateReservations = ref([])

const dialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const currentDetail = ref({})

const weekDays = ['日', '一', '二', '三', '四', '五', '六']

const form = reactive({
  laboratoryId: null,
  reservationDate: null,
  timeSlotStart: '08:00',
  timeSlotEnd: '09:00',
  purpose: '',
  participants: 1,
  userId: null
})

const rules = {
  laboratoryId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  reservationDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  timeSlotStart: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  purpose: [{ required: true, message: '请输入使用目的', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑预约' : '新增预约')

const currentMonth = computed(() => {
  return currentDate.value.format('YYYY年 MM月')
})

const filteredLaboratories = computed(() => {
  if (!searchLab.value) return laboratoryList.value
  return laboratoryList.value.filter(lab =>
    lab.labName.includes(searchLab.value) ||
    (lab.labCode && lab.labCode.includes(searchLab.value))
  )
})

const calendarDays = computed(() => {
  const days = []
  const year = currentDate.value.year()
  const month = currentDate.value.month()

  const firstDay = dayjs(`${year}-${month + 1}-01`)
  const startDay = firstDay.day()
  const daysInMonth = firstDay.daysInMonth()

  const prevMonth = firstDay.subtract(1, 'month')
  const prevMonthDays = prevMonth.daysInMonth()

  for (let i = startDay - 1; i >= 0; i--) {
    const day = prevMonthDays - i
    days.push({
      day,
      date: prevMonth.date(day).format('YYYY-MM-DD'),
      otherMonth: true,
      isToday: false,
      events: []
    })
  }

  const today = dayjs().format('YYYY-MM-DD')
  for (let i = 1; i <= daysInMonth; i++) {
    const date = dayjs(`${year}-${month + 1}-${i}`).format('YYYY-MM-DD')
    days.push({
      day: i,
      date,
      otherMonth: false,
      isToday: date === today,
      events: getEventsByDate(date)
    })
  }

  const remainingDays = 42 - days.length
  const nextMonth = firstDay.add(1, 'month')
  for (let i = 1; i <= remainingDays; i++) {
    days.push({
      day: i,
      date: nextMonth.date(i).format('YYYY-MM-DD'),
      otherMonth: true,
      isToday: false,
      events: []
    })
  }

  return days
})

const getEventsByDate = (date) => {
  if (!selectedLabId.value) return []
  return reservations.value.filter(r => r.reservationDate === date)
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'primary' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审批', 1: '已通过', 2: '已拒绝', 3: '已取消', 4: '已完成' }
  return map[status] || '未知'
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 86400000
}

const loadLaboratoryList = async () => {
  try {
    const res = await getLaboratoryList()
    laboratoryList.value = res.data
    if (res.data.length > 0) {
      selectedLabId.value = res.data[0].id
      form.laboratoryId = res.data[0].id
    }
  } catch (error) {
    console.error('获取实验室列表失败', error)
  }
}

const loadReservations = async () => {
  if (!selectedLabId.value) return
  try {
    const startDate = currentDate.value.startOf('month').format('YYYY-MM-DD')
    const endDate = currentDate.value.endOf('month').format('YYYY-MM-DD')

    const allReservations = []
    let current = dayjs(startDate)
    while (current.isBefore(endDate) || current.isSame(endDate, 'day')) {
      try {
        const res = await getReservationsByLabAndDate(selectedLabId.value, current.format('YYYY-MM-DD'))
        allReservations.push(...res.data)
      } catch (e) {
        console.error('获取预约失败', e)
      }
      current = current.add(1, 'day')
    }
    reservations.value = allReservations
  } catch (error) {
    console.error('加载预约失败', error)
  }
}

const handleLabSelect = (index) => {
  selectedLabId.value = parseInt(index)
  form.laboratoryId = parseInt(index)
  loadReservations()
}

const prevMonth = () => {
  currentDate.value = currentDate.value.subtract(1, 'month')
  loadReservations()
}

const nextMonth = () => {
  currentDate.value = currentDate.value.add(1, 'month')
  loadReservations()
}

const today = () => {
  currentDate.value = dayjs()
  loadReservations()
}

const selectDate = (day) => {
  if (day.otherMonth) return
  selectedDate.value = day.date
  form.reservationDate = day.date
  selectedDateReservations.value = day.events
}

const viewEvent = (event) => {
  currentDetail.value = event
  detailVisible.value = true
}

const handleAdd = () => {
  isEdit.value = false
  form.userId = userStore.userInfo?.id
  form.timeSlotStart = '08:00'
  form.timeSlotEnd = '09:00'
  form.purpose = ''
  form.participants = 1
  conflictResult.value = null
  dialogVisible.value = true
}

const handleView = (row) => {
  currentDetail.value = row
  detailVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await cancelReservation(row.id, userStore.userInfo?.id)
      ElMessage.success('取消成功')
      loadReservations()
    } catch (error) {
      console.error('取消失败', error)
    }
  }).catch(() => {})
}

const handleCheckConflict = async () => {
  if (!form.laboratoryId || !form.reservationDate || !form.timeSlotStart || !form.timeSlotEnd) {
    ElMessage.warning('请先选择实验室、日期和时间段')
    return
  }
  try {
    const res = await checkConflict({
      laboratoryId: form.laboratoryId,
      reservationDate: form.reservationDate,
      timeSlotStart: form.timeSlotStart,
      timeSlotEnd: form.timeSlotEnd
    })
    conflictResult.value = res.data
  } catch (error) {
    console.error('检查冲突失败', error)
  }
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await addReservation(form)
        ElMessage.success('预约成功')
        dialogVisible.value = false
        loadReservations()
      } catch (error) {
        console.error('提交失败', error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

watch(selectedLabId, () => {
  loadReservations()
})

onMounted(() => {
  loadLaboratoryList()
})
</script>

<style scoped>
.reservation-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.calendar-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.calendar-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.calendar-container {
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.calendar-week-header {
  display: flex;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.week-day {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-weight: 500;
  color: #606266;
}

.week-day.weekend {
  color: #f56c6c;
}

.calendar-days {
  display: flex;
  flex-wrap: wrap;
}

.calendar-day {
  width: 14.285%;
  min-height: 100px;
  padding: 8px;
  border-right: 1px solid #ebeef5;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background 0.2s;
}

.calendar-day:nth-child(7n) {
  border-right: none;
}

.calendar-day:hover {
  background: #f5f7fa;
}

.calendar-day.other-month {
  background: #fafafa;
  color: #c0c4cc;
  cursor: default;
}

.calendar-day.today {
  background: #ecf5ff;
}

.calendar-day.selected {
  background: #e6f7ff;
  border: 2px solid #409EFF;
}

.day-number {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 5px;
}

.day-events {
  overflow: hidden;
}

.event-item {
  font-size: 11px;
  padding: 2px 4px;
  margin-bottom: 3px;
  border-radius: 3px;
  color: #fff;
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.event-status-0 { background: #e6a23c; }
.event-status-1 { background: #67c23a; }
.event-status-2 { background: #f56c6c; }
.event-status-3 { background: #909399; }
.event-status-4 { background: #409eff; }

.event-more {
  font-size: 11px;
  color: #409eff;
  cursor: pointer;
}

.conflict-item {
  margin-top: 5px;
  font-size: 12px;
  color: #f56c6c;
}
</style>
