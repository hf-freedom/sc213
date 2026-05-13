<template>
  <div>
    <div style="display: flex; justify-content: space-between; margin-bottom: 20px">
      <h2>巡检计划</h2>
      <el-button type="primary" @click="openDialog">添加计划</el-button>
    </div>

    <el-card>
      <el-table :data="plans" border>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="cycleType" label="周期类型" />
        <el-table-column prop="cycleValue" label="周期值" />
        <el-table-column prop="scheduledTime" label="计划时间" />
        <el-table-column prop="inspector" label="巡检员" />
        <el-table-column prop="enabled" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="巡检计划" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="设备">
          <el-select v-model="form.deviceId" style="width: 100%" @change="onDeviceChange">
            <el-option v-for="device in devices" :key="device.id" :label="device.name" :value="device.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="周期类型">
          <el-select v-model="form.cycleType" style="width: 100%">
            <el-option label="每天" value="DAILY" />
            <el-option label="每周" value="WEEKLY" />
            <el-option label="每月" value="MONTHLY" />
          </el-select>
        </el-form-item>
        <el-form-item label="周期值">
          <el-input-number v-model="form.cycleValue" :min="1" />
        </el-form-item>
        <el-form-item label="计划时间">
          <el-time-picker v-model="form.scheduledTime" value-format="HH:mm" />
        </el-form-item>
        <el-form-item label="巡检员">
          <el-input v-model="form.inspector" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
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

const plans = ref([])
const devices = ref([])
const dialogVisible = ref(false)
const form = ref({ enabled: true })

const loadPlans = async () => {
  plans.value = await request.get('/plans')
}

const loadDevices = async () => {
  devices.value = await request.get('/devices')
}

const openDialog = (row = null) => {
  form.value = row ? { ...row } : { enabled: true, cycleType: 'DAILY', cycleValue: 1 }
  dialogVisible.value = true
}

const onDeviceChange = (deviceId) => {
  const device = devices.value.find(d => d.id === deviceId)
  if (device) {
    form.value.inspector = device.inspector
  }
}

const handleSave = async () => {
  if (form.value.id) {
    await request.put(`/plans/${form.value.id}`, form.value)
  } else {
    await request.post('/plans', form.value)
  }
  dialogVisible.value = false
  loadPlans()
  ElMessage.success('保存成功')
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除此计划?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await request.delete(`/plans/${id}`)
    loadPlans()
    ElMessage.success('删除成功')
  })
}

onMounted(() => {
  loadPlans()
  loadDevices()
})
</script>