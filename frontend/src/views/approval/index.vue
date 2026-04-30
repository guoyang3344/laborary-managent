<template>
  <div class="approval-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>待审批列表</span>
        </div>
      </template>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="待审批" name="pending">
          <el-table :data="pendingList" v-loading="loading" stripe>
            <el-table-column prop="reservationNo" label="预约编号" width="180" />
            <el-table-column prop="laboratoryName" label="实验室" />
            <el-table-column prop="reservationDate" label="预约日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="scope">
                {{ scope.row.timeSlotStart }} - {{ scope.row.timeSlotEnd }}
              </template>
            </el-table-column>
            <el-table-column prop="purpose" label="使用目的" />
            <el-table-column prop="participants" label="参与人数" width="100" />
            <el-table-column prop="userName" label="申请人" width="100" />
            <el-table-column prop="createTime" label="申请时间" width="180" />
            <el-table-column label="操作" width="200">
              <template #default="scope">
                <el-button size="small" type="success" @click="handleApprove(scope.row)">通过</el-button>
                <el-button size="small" type="danger" @click="handleReject(scope.row)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="已处理" name="processed">
          <el-table :data="processedList" v-loading="loading" stripe>
            <el-table-column prop="reservationNo" label="预约编号" width="180" />
            <el-table-column prop="laboratoryName" label="实验室" />
            <el-table-column prop="reservationDate" label="预约日期" width="120" />
            <el-table-column label="时间段" width="150">
              <template #default="scope">
                {{ scope.row.timeSlotStart }} - {{ scope.row.timeSlotEnd }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="approverName" label="审批人" width="100" />
            <el-table-column prop="approveTime" label="审批时间" width="180" />
            <el-table-column prop="approveRemark" label="审批备注" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="approveDialogVisible" title="审批预约" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="预约编号">{{ currentReservation.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="实验室">{{ currentReservation.laboratoryName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentReservation.reservationDate }}</el-descriptions-item>
        <el-descriptions-item label="时间段">{{ currentReservation.timeSlotStart }} - {{ currentReservation.timeSlotEnd }}</el-descriptions-item>
        <el-descriptions-item label="使用目的">{{ currentReservation.purpose }}</el-descriptions-item>
        <el-descriptions-item label="参与人数">{{ currentReservation.participants }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 20px">
        <el-form-item label="审批备注">
          <el-input v-model="approveRemark" type="textarea" :rows="3" placeholder="请输入审批备注（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="doReject">拒绝</el-button>
        <el-button type="primary" @click="doApprove">通过</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingApprovations, approve, reject } from '@/api/reservation'

const userStore = useUserStore()

const activeTab = ref('pending')
const loading = ref(false)
const approveDialogVisible = ref(false)
const currentReservation = ref({})
const approveRemark = ref('')
const approveAction = ref('')

const reservationList = ref([])

const pendingList = computed(() => {
  return reservationList.value.filter(r => r.status === 0)
})

const processedList = computed(() => {
  return reservationList.value.filter(r => r.status === 1 || r.status === 2)
})

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info', 4: 'primary' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待审批', 1: '已通过', 2: '已拒绝', 3: '已取消', 4: '已完成' }
  return map[status] || '未知'
}

const loadPendingApprovals = async () => {
  loading.value = true
  try {
    const res = await getPendingApprovations({ pageNum: 1, pageSize: 1000 })
    reservationList.value = res.data.records
  } catch (error) {
    console.error('获取待审批列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleApprove = (row) => {
  currentReservation.value = row
  approveAction.value = 'approve'
  approveRemark.value = ''
  approveDialogVisible.value = true
}

const handleReject = (row) => {
  currentReservation.value = row
  approveAction.value = 'reject'
  approveRemark.value = ''
  approveDialogVisible.value = true
}

const doApprove = async () => {
  try {
    await approve({
      reservationId: currentReservation.value.id,
      approverId: userStore.userInfo?.id,
      approveRemark: approveRemark.value
    })
    ElMessage.success('审批通过')
    approveDialogVisible.value = false
    loadPendingApprovals()
  } catch (error) {
    console.error('审批失败', error)
  }
}

const doReject = async () => {
  try {
    await reject({
      reservationId: currentReservation.value.id,
      approverId: userStore.userInfo?.id,
      approveRemark: approveRemark.value
    })
    ElMessage.success('已拒绝')
    approveDialogVisible.value = false
    loadPendingApprovals()
  } catch (error) {
    console.error('拒绝失败', error)
  }
}

onMounted(() => {
  loadPendingApprovals()
})
</script>

<style scoped>
.approval-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
