<template>
  <div class="equipment-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增设备
          </el-button>
        </div>
      </template>
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="设备名称">
          <el-input v-model="queryParams.equipmentName" placeholder="请输入设备名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="所属实验室">
          <el-select v-model="queryParams.laboratoryId" placeholder="请选择实验室" clearable filterable>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="正常" :value="1" />
            <el-option label="维修中" :value="0" />
            <el-option label="报废" :value="-1" />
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
        <el-table-column prop="equipmentName" label="设备名称" />
        <el-table-column prop="equipmentCode" label="设备编号" />
        <el-table-column prop="laboratoryName" label="所属实验室" />
        <el-table-column prop="quantity" label="数量" width="100" />
        <el-table-column prop="specification" label="规格型号" />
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
        <el-form-item label="设备名称" prop="equipmentName">
          <el-input v-model="form.equipmentName" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="设备编号">
          <el-input v-model="form.equipmentCode" placeholder="请输入设备编号" />
        </el-form-item>
        <el-form-item label="所属实验室" prop="laboratoryId">
          <el-select v-model="form.laboratoryId" placeholder="请选择实验室" style="width: 100%" filterable>
            <el-option v-for="lab in laboratoryList" :key="lab.id" :label="lab.labName" :value="lab.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="1" style="width: 200px" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="form.specification" placeholder="请输入规格型号" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">维修中</el-radio>
            <el-radio :value="-1">报废</el-radio>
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
import { getEquipmentPage, addEquipment, updateEquipment, deleteEquipment, getLaboratoryList } from '@/api/laboratory'

const loading = ref(false)
const tableData = ref([])
const laboratoryList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const isEdit = ref(false)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  equipmentName: '',
  laboratoryId: null,
  status: null
})

const form = reactive({
  id: null,
  equipmentName: '',
  equipmentCode: '',
  laboratoryId: null,
  quantity: 1,
  specification: '',
  description: '',
  status: 1
})

const rules = {
  equipmentName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  laboratoryId: [{ required: true, message: '请选择所属实验室', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑设备' : '新增设备')

const getStatusType = (status) => {
  const map = { 1: 'success', 0: 'warning', '-1': 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 1: '正常', 0: '维修中', '-1': '报废' }
  return map[status] || '未知'
}

const loadEquipmentList = async () => {
  loading.value = true
  try {
    const res = await getEquipmentPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('获取设备列表失败', error)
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

const resetForm = () => {
  form.id = null
  form.equipmentName = ''
  form.equipmentCode = ''
  form.laboratoryId = null
  form.quantity = 1
  form.specification = ''
  form.description = ''
  form.status = 1
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadEquipmentList()
}

const handleReset = () => {
  queryParams.equipmentName = ''
  queryParams.laboratoryId = null
  queryParams.status = null
  queryParams.pageNum = 1
  loadEquipmentList()
}

const handleSizeChange = (val) => {
  queryParams.pageSize = val
  loadEquipmentList()
}

const handleCurrentChange = (val) => {
  queryParams.pageNum = val
  loadEquipmentList()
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
          await updateEquipment(form)
          ElMessage.success('更新成功')
        } else {
          await addEquipment(form)
          ElMessage.success('添加成功')
        }
        dialogVisible.value = false
        loadEquipmentList()
      } catch (error) {
        console.error('提交失败', error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该设备吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteEquipment(row.id)
      ElMessage.success('删除成功')
      loadEquipmentList()
    } catch (error) {
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadEquipmentList()
  loadLaboratoryList()
})
</script>

<style scoped>
.equipment-management {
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
