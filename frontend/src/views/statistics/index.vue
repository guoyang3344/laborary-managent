<template>
  <div class="statistics-management">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>数据概览</span>
          </template>
          <el-row :gutter="20">
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><OfficeBuilding /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.totalLaboratories || 0 }}</div>
                  <div class="stat-label">实验室数量</div>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><User /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.totalUsers || 0 }}</div>
                  <div class="stat-label">用户总数</div>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><Calendar /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.totalReservations || 0 }}</div>
                  <div class="stat-label">预约总数</div>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><Clock /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.pendingReservations || 0 }}</div>
                  <div class="stat-label">待审批预约</div>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><Check /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.completedReservations || 0 }}</div>
                  <div class="stat-label">已完成预约</div>
                </div>
              </div>
            </el-col>
            <el-col :span="4">
              <div class="stat-card" style="background: linear-gradient(135deg, #fbc2eb 0%, #a6c1ee 100%)">
                <div class="stat-icon">
                  <el-icon :size="30"><Warning /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-number">{{ overview.totalViolations || 0 }}</div>
                  <div class="stat-label">违规记录</div>
                </div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>实验室预约排行</span>
              <el-select v-model="topLimit" size="small" @change="loadTopLaboratories">
                <el-option :value="5" label="Top 5" />
                <el-option :value="10" label="Top 10" />
              </el-select>
            </div>
          </template>
          <el-table :data="topLaboratories" stripe>
            <el-table-column type="index" label="排名" width="80">
              <template #default="scope">
                <el-tag v-if="scope.$index === 0" type="danger">1</el-tag>
                <el-tag v-else-if="scope.$index === 1" type="warning">2</el-tag>
                <el-tag v-else-if="scope.$index === 2" type="success">3</el-tag>
                <span v-else>{{ scope.$index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="laboratoryName" label="实验室名称" />
            <el-table-column prop="reservationCount" label="预约次数">
              <template #default="scope">
                <span style="font-weight: bold; color: #409EFF">{{ scope.row.reservationCount }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>实验室利用率统计</span>
              <el-select v-model="selectedLab" placeholder="选择实验室" size="small" @change="loadUtilization">
                <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
              </el-select>
            </div>
          </template>
          <div v-if="utilizationData.utilizationRate !== undefined" class="utilization-card">
            <el-divider>基本信息</el-divider>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="实验室名称">{{ utilizationData.laboratoryName }}</el-descriptions-item>
              <el-descriptions-item label="统计时间段">{{ utilizationData.startDate }} ~ {{ utilizationData.endDate }}</el-descriptions-item>
              <el-descriptions-item label="总开放时长(分钟)">{{ utilizationData.totalOpenMinutes }}</el-descriptions-item>
              <el-descriptions-item label="实际使用时长(分钟)">{{ utilizationData.usedMinutes }}</el-descriptions-item>
            </el-descriptions>
            <el-divider>利用率</el-divider>
            <div class="utilization-rate">
              <el-progress
                :percentage="Number(utilizationData.utilizationRate)"
                :color="utilizationData.utilizationRate > 80 ? '#67c23a' : utilizationData.utilizationRate > 50 ? '#409eff' : '#e6a23c'"
                :stroke-width="24"
                :text-inside="true"
              />
              <div class="rate-text">
                利用率: <span class="highlight">{{ utilizationData.utilizationRate }}%</span>
              </div>
            </div>
          </div>
          <el-empty v-else description="请选择实验室查看利用率" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>月度统计</span>
              <el-date-picker
                v-model="selectedMonth"
                type="month"
                placeholder="选择月份"
                size="small"
                value-format="YYYY-MM"
                @change="loadMonthlyStatistics"
              />
            </div>
          </template>
          <el-table :data="monthlyStatistics" stripe>
            <el-table-column prop="laboratoryName" label="实验室名称" />
            <el-table-column prop="totalReservations" label="总预约次数">
              <template #default="scope">
                <el-tag>{{ scope.row.totalReservations || 0 }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="completedReservations" label="已完成">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.completedReservations || 0 }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="canceledReservations" label="已取消">
              <template #default="scope">
                <el-tag type="info">{{ scope.row.canceledReservations || 0 }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="totalUsageHours" label="总使用时长(小时)">
              <template #default="scope">
                <span style="font-weight: bold">{{ scope.row.totalUsageHours || 0 }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import dayjs from 'dayjs'
import {
  getOverview,
  getTopLaboratories,
  getUtilizationRate,
  getMonthlyStatistics
} from '@/api/statistics'
import { getLaboratoryList } from '@/api/laboratory'

const overview = ref({})
const topLimit = ref(5)
const topLaboratories = ref([])
const laboratoryList = ref([])
const selectedLab = ref(null)
const utilizationData = ref({})
const selectedMonth = ref(dayjs().format('YYYY-MM'))
const monthlyStatistics = ref([])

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
    const res = await getTopLaboratories(topLimit.value)
    topLaboratories.value = res.data
  } catch (error) {
    console.error('获取排行数据失败', error)
  }
}

const loadLaboratoryList = async () => {
  try {
    const res = await getLaboratoryList()
    laboratoryList.value = res.data
  } catch (error) {
    console.error('获取实验室列表失败', error)
  }
}

const loadUtilization = async () => {
  if (!selectedLab.value) {
    utilizationData.value = {}
    return
  }
  try {
    const res = await getUtilizationRate(selectedLab.value)
    utilizationData.value = res.data
  } catch (error) {
    console.error('获取利用率失败', error)
  }
}

const loadMonthlyStatistics = async () => {
  if (!selectedMonth.value) return
  const [year, month] = selectedMonth.value.split('-').map(Number)
  try {
    const res = await getMonthlyStatistics({ year, month })
    monthlyStatistics.value = res.data
  } catch (error) {
    console.error('获取月度统计失败', error)
  }
}

onMounted(() => {
  loadOverview()
  loadTopLaboratories()
  loadLaboratoryList()
  loadMonthlyStatistics()
})
</script>

<style scoped>
.statistics-management {
  padding: 0;
}

.stat-card {
  padding: 20px;
  border-radius: 10px;
  color: #fff;
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-info {
  margin-left: 15px;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.utilization-card {
  padding: 10px;
}

.utilization-rate {
  text-align: center;
  padding: 20px 0;
}

.rate-text {
  margin-top: 15px;
  font-size: 16px;
}

.highlight {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}
</style>
