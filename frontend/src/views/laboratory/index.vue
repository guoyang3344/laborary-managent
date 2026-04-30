<template>
  <div class="laboratory-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实验室列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增实验室
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="实验室名称">
          <el-input v-model="queryParams.labName" placeholder="请输入实验室名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="维修中" :value="0" />
            <el-option label="停用" :value="-1" />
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
        <el-table-column prop="labName" label="实验室名称" />
        <el-table-column prop="labCode" label="实验室编号" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column label="开放时间" width="200">
          <template #default="scope">
            {{ scope.row.openTimeStart }} - {{ scope.row.openTimeEnd }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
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
        <el-form-item label="实验室名称" prop="labName">
          <el-input v-model="form.labName" placeholder="请输入实验室名称" />
        </el-form-item>
        <el-form-item label="实验室编号">
          <el-input v-model="form.labCode" placeholder="请输入实验室编号" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="0" style="width: 200px" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTimeStart">
          <el-time-select v-model="form.openTimeStart" placeholder="开始时间" style="width: 150px" />
          <span style="margin: 0 10px">-</span>
          <el-time-select v-model="form.openTimeEnd" placeholder="结束时间" style="width: 150px" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">维修中</el-radio>
            <el-radio :value="-1">停用</el-radio>
          </el-radio-group>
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
import { getLaboratoryPage, addLaboratory, updateLaboratory, deleteLaboratory } from '@/api/laboratory'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  labName: '',
  status: null
})

const form = reactive({
  id: null,
  labName: '',
  labCode: '',
  location: '',
  capacity: 0,
  openTimeStart: '08:00',
  openTimeEnd: '22:00',
  description: '',
  status: 1
})

const rules = {
  labName: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑实验室' : '新增实验室')

const getStatusType = (status) => {
  const map = { 1: 'success', 0: 'warning', '-1': 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 1: '正常', 0: '维修中', '-1': '停用' }
  return map[status] || '未知'
}

const loadLaboratoryList = async () => {
  loading.value = true
  try {
    const res = await getLaboratoryPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取实验室列表失败', error)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  form.id = null
  form.labName = ''
  form.labCode = ''
  form.location = ''
  form.capacity = 0
  form.openTimeStart = '08:00'
  form.openTimeEnd = '22:00'
  form.description = ''
  form.status = 1
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadLaboratoryList()
}

const handleReset = () => {
  queryParams.labName = ''
  queryParams.status = null
  queryParams.pageNum = 1
  loadLaboratoryList()
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadLaboratoryList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadLaboratoryList()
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
          await updateLaboratory(form)
          ElMessage.success('更新成功')
        } else {
          await addLaboratory(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadLaboratoryList()
      } catch (error) {
        console.error('提交失败', error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该实验室吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteLaboratory(row.id)
      ElMessage.success('删除成功')
      loadLaboratoryList()
    } catch (error) {
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadLaboratoryList()
})
</script>

<style scoped>
.laboratory-management {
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
