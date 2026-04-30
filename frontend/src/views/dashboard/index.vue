<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
              <el-icon :size="30"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.totalLaboratories || 0 }}</div>
              <div class="stat-label">实验室数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
              <el-icon :size="30"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.totalUsers || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
              <el-icon :size="30"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.totalReservations || 0 }}</div>
              <div class="stat-label">预约总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
              <el-icon :size="30"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.pendingReservations || 0 }}</div>
              <div class="stat-label">待审批预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
            <span>预约统计</span>
            <el-button-group>
              <el-button type="primary" size="small" @click="loadTopLaboratories">查看排行</el-button>
            </el-button-group>
            </div>
          </template>
          <el-table :data="topLaboratories" style="width: 100%">
            <el-table-column prop="laboratoryName" label="实验室名称" />
            <el-table-column prop="reservationCount" label="预约次数" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" size="large" @click="goToReservation">
            <el-icon><Calendar /></el-icon>
            <span>新建预约</span>
            </el-button>
            <el-button type="success" size="large" @click="goToLaboratory">
            <el-icon><OfficeBuilding /></el-icon>
            <span>查看实验室</span>
            </el-button>
            <el-button type="warning" size="large" @click="goToApproval">
            <el-icon><Check /></el-icon>
            <span>预约审批</span>
            </el-button>
            <el-button type="info" size="large" @click="goToStatistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>统计分析</span>
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOverview, getTopLaboratories } from '@/api/statistics'

const router = useRouter()

const overview = ref({})
const topLaboratories = ref([])

const loadOverview = async () => {
  try {
    const res = await getOverview()
    overview.value = res.data
  } catch (error) {
    console.error('获取概览数据失败', error)
  }
}

const loadTopLaboratories = async () => {
  try {
    const res = await getTopLaboratories(5)
    topLaboratories.value = res.data
  } catch (error) {
    console.error('获取排行数据失败', error)
  }
}

const goToReservation = () => router.push('/reservation')
const goToLaboratory = () => router.push('/laboratory')
const goToApproval = () => router.push('/approval')
const goToStatistics = () => router.push('/statistics')

onMounted(() => {
  loadOverview()
  loadTopLaboratories()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  margin-left: 20px;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.quick-actions .el-button {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 30px;
  font-size: 16px;
  width: 120px;
  height: 100px;
}
</style>
