<template>
  <div class="usage-record-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>使用记录列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增记录
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="实验室">
          <el-select v-model="queryParams.laboratoryId" placeholder="请选择实验室" clearable filterable>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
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
        <el-table-column prop="laboratoryName" label="实验室" />
        <el-table-column prop="userName" label="使用人" />
        <el-table-column label="使用时间" width="350">
          <template #default="scope">
            <div v-if="scope.row.actualStartTime && scope.row.actualEndTime">
              <div>开始: {{ scope.row.actualStartTime }}</div>
              <div>结束: {{ scope.row.actualEndTime }}</div>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="usageHours" label="使用时长(小时)" width="120">
          <template #default="scope">
            {{ scope.row.usageHours || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="equipmentUsed" label="使用设备" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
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
        <el-form-item label="实验室" prop="laboratoryId">
          <el-select v-model="form.laboratoryId" placeholder="请选择实验室" style="width: 100%" filterable>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用人" prop="userId">
          <el-select v-model="form.userId" placeholder="请选择使用人" style="width: 100%" filterable>
            <el-option v-for="user in userList" :key="user.id" :label="user.realName || user.username" :value="user.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="实际开始时间" prop="actualStartTime">
          <el-date-picker
            v-model="form.actualStartTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="实际结束时间" prop="actualEndTime">
          <el-date-picker
            v-model="form.actualEndTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="使用设备">
          <el-input v-model="form.equipmentUsed" placeholder="请输入使用的设备" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUsageRecordPage, addUsageRecord, updateUsageRecord, deleteUsageRecord } from '@/api/statistics'
import { getLaboratoryList } from '@/api/laboratory'
import { getUserList } from '@/api/user'

const loading = ref(false)
const tableData = ref([])
const laboratoryList = ref([])
const userList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  laboratoryId: null,
  userId: null
})

const form = reactive({
  id: null,
  laboratoryId: null,
  userId: null,
  actualStartTime: null,
  actualEndTime: null,
  usageHours: null,
  equipmentUsed: '',
  remark: ''
})

const rules = {
  laboratoryId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  userId: [{ required: true, message: '请选择使用人', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑记录' : '新增记录')

const loadUsageRecordList = async () => {
  loading.value = true
  try {
    const res = await getUsageRecordPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取使用记录列表失败', error)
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
  form.laboratoryId = null
  form.userId = null
  form.actualStartTime = null
  form.actualEndTime = null
  form.usageHours = null
  form.equipmentUsed = ''
  form.remark = ''
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadUsageRecordList()
}

const handleReset = () => {
  queryParams.laboratoryId = null
  queryParams.userId = null
  queryParams.pageNum = 1
  loadUsageRecordList()
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadUsageRecordList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadUsageRecordList()
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await updateUsageRecord(form)
          ElMessage.success('更新成功')
        } else {
          await addUsageRecord(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadUsageRecordList()
      } catch (error) {
        console.error('提交失败', error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUsageRecord(row.id)
      ElMessage.success('删除成功')
      loadUsageRecordList()
    } catch (error) {
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadUsageRecordList()
  loadLaboratoryList()
  loadUserList()
})
</script>

<style scoped>
.usage-record-management {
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
