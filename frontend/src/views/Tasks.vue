<template>
  <div>
    <div style="display: flex; justify-content: space-between; margin-bottom: 20px">
      <h2>巡检任务</h2>
      <el-button type="primary" @click="generateTasks">
        <el-icon><Refresh /></el-icon>
        生成今日巡检任务
      </el-button>
    </div>

    <el-card>
      <el-table :data="tasks" border>
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="deviceCode" label="设备编号" width="130" />
        <el-table-column prop="deviceLocation" label="位置" width="130" />
        <el-table-column prop="inspector" label="巡检员" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="qrVerified" label="扫码验证" width="100">
          <template #default="{ row }">
            <el-tag :type="row.qrVerified == true ? 'success' : 'info'" size="small">{{ row.qrVerified == true ? '已验证' : '未验证' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="hasAbnormal" label="异常情况" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.hasAbnormal == true" type="danger" size="small">异常</el-tag>
            <el-tag v-else-if="row.status === 'COMPLETED'" type="success" size="small">正常</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320">
          <template #default="{ row }">
            <el-button v-if="row.qrVerified == false || row.qrVerified == null" size="small" type="primary" @click="verifyQR(row)">
              <el-icon><Scan /></el-icon>
              扫码验证
            </el-button>
            <el-button v-if="row.qrVerified == true && row.status != 'COMPLETED'" size="small" type="success" @click="openSubmitDialog(row)">
              <el-icon><DocumentAdd /></el-icon>
              提交巡检结果
            </el-button>
            <el-button size="small" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="submitDialogVisible" title="提交巡检结果" width="600px" @close="resetSubmitForm">
      <el-form :model="submitForm" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentTask.deviceName" disabled />
        </el-form-item>
        <el-form-item label="巡检结果">
          <el-input type="textarea" v-model="submitForm.result" :rows="4" placeholder="请输入详细的巡检结果描述" />
        </el-form-item>
        <el-form-item label="发现异常">
          <el-switch v-model="submitForm.hasAbnormal" active-text="是" inactive-text="否" />
        </el-form-item>
        <el-form-item v-if="submitForm.hasAbnormal" label="异常描述" required>
          <el-input type="textarea" v-model="submitForm.abnormalDescription" :rows="3" placeholder="请详细描述发现的异常情况，将自动生成维修工单" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ submitForm.hasAbnormal ? '提交并生成维修工单' : '提交' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="任务详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="设备名称">{{ currentTask.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="设备编号">{{ currentTask.deviceCode }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ currentTask.deviceLocation }}</el-descriptions-item>
        <el-descriptions-item label="巡检员">{{ currentTask.inspector }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(currentTask.status) }}</el-descriptions-item>
        <el-descriptions-item label="扫码验证">{{ currentTask.qrVerified ? '已验证' : '未验证' }}</el-descriptions-item>
        <el-descriptions-item label="巡检结果">{{ currentTask.inspectionResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="是否异常">{{ currentTask.hasAbnormal ? '是' : '否' }}</el-descriptions-item>
        <el-descriptions-item v-if="currentTask.hasAbnormal" label="异常描述">{{ currentTask.abnormalDescription || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Scan, DocumentAdd, View } from '@element-plus/icons-vue'
import request from '../utils/request'

const tasks = ref([])
const submitDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const submitForm = ref({})
const currentTask = ref({})
const submitting = ref(false)

const loadTasks = async () => {
  tasks.value = await request.get('/tasks')
}

const verifyQR = async (task) => {
  await request.post(`/tasks/${task.id}/verify-qr`, { qrCode: task.qrCode })
  loadTasks()
  ElMessage.success('扫码验证成功！现在可以提交巡检结果')
}

const generateTasks = async () => {
  const count = await request.post('/tasks/generate-daily')
  loadTasks()
  ElMessage.success(`成功生成 ${count} 条巡检任务`)
}

const openSubmitDialog = (task) => {
  currentTask.value = task
  submitForm.value = { result: '', hasAbnormal: false, abnormalDescription: '' }
  submitDialogVisible.value = true
}

const resetSubmitForm = () => {
  submitForm.value = { result: '', hasAbnormal: false, abnormalDescription: '' }
}

const handleSubmit = async () => {
  if (!submitForm.value.result) {
    ElMessage.warning('请输入巡检结果')
    return
  }
  if (submitForm.value.hasAbnormal && !submitForm.value.abnormalDescription) {
    ElMessage.warning('请输入异常描述')
    return
  }
  
  submitting.value = true
  try {
    await request.post(`/tasks/${currentTask.value.id}/submit`, submitForm.value)
    submitDialogVisible.value = false
    loadTasks()
    if (submitForm.value.hasAbnormal) {
      ElMessage.success('提交成功，已自动生成维修工单，请前往维修工单页面查看')
    } else {
      ElMessage.success('提交成功')
    }
  } finally {
    submitting.value = false
  }
}

const viewDetail = (task) => {
  currentTask.value = task
  detailDialogVisible.value = true
}

const getStatusTagType = (status) => {
  const map = { PENDING: 'warning', IN_PROGRESS: 'primary', COMPLETED: 'success', OVERDUE: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待执行', IN_PROGRESS: '进行中', COMPLETED: '已完成', OVERDUE: '已超时' }
  return map[status] || status
}

onMounted(() => {
  loadTasks()
})
</script>