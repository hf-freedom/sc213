<template>
  <div>
    <div style="display: flex; justify-content: space-between; margin-bottom: 20px">
      <h2>设备管理</h2>
      <el-button type="primary" @click="openDialog">添加设备</el-button>
    </div>

    <el-card>
      <el-table :data="devices" border>
        <el-table-column prop="name" label="设备名称" />
        <el-table-column prop="code" label="设备编号" />
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="healthScore" label="健康分">
          <template #default="{ row }">
            <el-tag :type="getHealthTagType(row.healthScore)">{{ row.healthScore }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspector" label="负责人" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="设备信息" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="设备编号">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.inspector" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const devices = ref([])
const dialogVisible = ref(false)
const form = ref({})

const loadDevices = async () => {
  devices.value = await request.get('/devices')
}

const openDialog = (row = null) => {
  form.value = row ? { ...row } : {}
  dialogVisible.value = true
}

const handleSave = async () => {
  if (form.value.id) {
    await request.put(`/devices/${form.value.id}`, form.value)
  } else {
    await request.post('/devices', form.value)
  }
  dialogVisible.value = false
  loadDevices()
  ElMessage.success('保存成功')
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此设备?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/devices/${id}`)
    loadDevices()
    ElMessage.success('删除成功')
  })
}

const getHealthTagType = (score) => {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const getStatusTagType = (status) => {
  const map = { NORMAL: 'success', ABNORMAL: 'warning', REPAIRING: 'info', DISABLED: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { NORMAL: '正常', ABNORMAL: '异常', REPAIRING: '维修中', DISABLED: '停用' }
  return map[status] || status
}

onMounted(() => {
  loadDevices()
})
</script>