<template>
  <div class="violation-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>违规记录列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待处理" :value="0" />
            <el-option label="已处理" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="violationNo" label="违规编号" width="180" />
        <el-table-column prop="userName" label="违规人" />
        <el-table-column prop="laboratoryName" label="违规实验室" />
        <el-table-column prop="violationType" label="违规类型" />
        <el-table-column prop="violationTime" label="违规时间" width="180" />
        <el-table-column prop="description" label="违规描述" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'warning' : 'success'">
              {{ scope.row.status === 0 ? '待处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button
              size="small"
              type="primary"
              @click="handleView(scope.row)"
            >
              查看
            </el-button>
            <el-button
              v-if="scope.row.status === 0"
              size="small"
              type="success"
              @click="handleProcess(scope.row)"
            >
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="违规人" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择违规人" style="width: 100%" filterable>
            <el-option v-for="user in userList" :key="user.id" :label="user.realName || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="实验室">
          <el-select v-model="form.laboratoryId" placeholder="请选择实验室" style="width: 100%" filterable clearable>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规类型" prop="violationType">
          <el-select v-model="form.violationType" placeholder="请选择违规类型" style="width: 100%">
            <el-option label="超时使用" value="超时使用" />
            <el-option label="违规操作设备" value="违规操作设备" />
            <el-option label="损坏设备" value="损坏设备" />
            <el-option label="未按时清理" value="未按时清理" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="违规时间" prop="violationTime">
          <el-date-picker
            v-model="form.violationTime"
            type="datetime"
            placeholder="选择违规时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="违规描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入违规描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="processDialogVisible" title="处理违规" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="违规编号">{{ currentViolation.violationNo }}</el-descriptions-item>
        <el-descriptions-item label="违规人">{{ currentViolation.userName }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentViolation.violationType }}</el-descriptions-item>
        <el-descriptions-item label="违规描述">{{ currentViolation.description }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px" style="margin-top: 20px">
        <el-form-item label="处理意见">
          <el-input v-model="handleRemark" type="textarea" :rows="3" placeholder="请输入处理意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doProcess">确认处理</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="违规详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="违规编号">{{ currentDetail.violationNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentDetail.status === 0 ? 'warning' : 'success'">
            {{ currentDetail.status === 0 ? '待处理' : '已处理' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="违规人">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="违规实验室">{{ currentDetail.laboratoryName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="违规类型">{{ currentDetail.violationType }}</el-descriptions-item>
        <el-descriptions-item label="违规时间">{{ currentDetail.violationTime }}</el-descriptions-item>
        <el-descriptions-item label="违规描述" :span="2">{{ currentDetail.description }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentDetail.handlerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentDetail.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理意见" :span="2">{{ currentDetail.handleRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getViolationPage, addViolation, handleViolation } from '@/api/statistics'
import { getLaboratoryList } from '@/api/laboratory'
import { getUserList } from '@/api/user'

const userStore = useUserStore()

const loading = ref(false)
const tableData = ref([])
const laboratoryList = ref([])
const userList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const processDialogVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)
const currentViolation = ref({})
const currentDetail = ref({})
const handleRemark = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  userId: null,
  laboratoryId: null,
  status: null
})

const form = reactive({
  id: null,
  userId: null,
  laboratoryId: null,
  violationType: '',
  violationTime: null,
  description: ''
})

const rules = {
  userId: [{ required: true, message: '请选择违规人', trigger: 'change' }],
  violationType: [{ required: true, message: '请选择违规类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入违规描述', trigger: 'blur' }]
}

const dialogTitle = computed(() => '新增违规记录')

const loadViolationList = async () => {
  loading.value = true
  try {
    const res = await getViolationPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取违规记录列表失败', error)
  } finally {
    loading.value = false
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

const loadUserList = async () => {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 1000 })
    userList.value = res.data.records
  } catch (error) {
    console.error('获取用户列表失败', error)
  }
}

const resetForm = () => {
  form.id = null
  form.userId = null
  form.laboratoryId = null
  form.violationType = ''
  form.violationTime = null
  form.description = ''
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadViolationList()
}

const handleReset = () => {
  queryParams.status = null
  queryParams.pageNum = 1
  loadViolationList()
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadViolationList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadViolationList()
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleView = (row) => {
  currentDetail.value = row
  detailVisible.value = true
}

const handleProcess = (row) => {
  currentViolation.value = row
  handleRemark.value = ''
  processDialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await addViolation(form)
        ElMessage.success('添加成功')
        dialogVisible.value = false
        loadViolationList()
      } catch (error) {
        console.error('提交失败', error)
      }
    }
  })
}

const doProcess = async () => {
  try {
    await handleViolation(currentViolation.value.id, {
      handlerId: userStore.userInfo?.id,
      handleRemark: handleRemark.value
    })
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    loadViolationList()
  } catch (error) {
    console.error('处理失败', error)
  }
}

onMounted(() => {
  loadViolationList()
  loadLaboratoryList()
  loadUserList()
})
</script>

<style scoped>
.violation-management {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
