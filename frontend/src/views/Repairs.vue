<template>
  <div>
    <div style="display: flex; justify-content: space-between; margin-bottom: 20px">
      <h2>维修工单</h2>
      <el-alert title="提示：巡检任务发现异常时会自动生成维修工单" type="info" :closable="false" size="small" />
    </div>

    <el-card>
      <el-table :data="repairs" border v-loading="loading">
        <el-table-column prop="deviceName" label="设备名称" width="150" />
        <el-table-column prop="abnormalDescription" label="异常描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="repairer" label="维修人员" width="120">
          <template #default="{ row }">
            {{ row.repairer || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="repairContent" label="维修内容" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.repairContent || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" size="small" type="primary" @click="startRepair(row)">
              <el-icon><Tools /></el-icon>
              开始维修
            </el-button>
            <el-button v-if="row.status === 'IN_PROGRESS'" size="small" type="success" @click="openCompleteDialog(row)">
              <el-icon><CircleCheck /></el-icon>
              完成维修
            </el-button>
            <el-button size="small" @click="viewDetail(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="startDialogVisible" title="开始维修" width="500px" @close="resetStartForm">
      <el-form :model="startForm" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentRepair.deviceName" disabled />
        </el-form-item>
        <el-form-item label="异常描述">
          <el-input :value="currentRepair.abnormalDescription" type="textarea" :rows="2" disabled />
        </el-form-item>
        <el-form-item label="维修人员" required>
          <el-input v-model="startForm.repairer" placeholder="请输入维修人员姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="startDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStart" :loading="submitting">开始维修</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="completeDialogVisible" title="完成维修" width="500px" @close="resetCompleteForm">
      <el-form :model="completeForm" label-width="100px">
        <el-form-item label="设备名称">
          <el-input :value="currentRepair.deviceName" disabled />
        </el-form-item>
        <el-form-item label="维修人员">
          <el-input :value="currentRepair.repairer" disabled />
        </el-form-item>
        <el-form-item label="维修内容" required>
          <el-input type="textarea" v-model="completeForm.repairContent" :rows="4" placeholder="请详细描述维修内容和处理方案" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleComplete" :loading="submitting">完成维修</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="工单详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="设备名称">{{ currentRepair.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="异常描述">{{ currentRepair.abnormalDescription }}</el-descriptions-item>
        <el-descriptions-item label="工单状态">{{ getStatusText(currentRepair.status) }}</el-descriptions-item>
        <el-descriptions-item label="维修人员">{{ currentRepair.repairer || '-' }}</el-descriptions-item>
        <el-descriptions-item label="维修内容">{{ currentRepair.repairContent || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatTime(currentRepair.createTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRepair.startTime" label="开始时间">{{ formatTime(currentRepair.startTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentRepair.completeTime" label="完成时间">{{ formatTime(currentRepair.completeTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Tools, CircleCheck, View } from '@element-plus/icons-vue'
import request from '../utils/request'

const repairs = ref([])
const loading = ref(false)
const startDialogVisible = ref(false)
const completeDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const startForm = ref({})
const completeForm = ref({})
const currentRepair = ref({})
const submitting = ref(false)

const loadRepairs = async () => {
  loading.value = true
  try {
    repairs.value = await request.get('/repairs')
  } finally {
    loading.value = false
  }
}

const startRepair = (repair) => {
  currentRepair.value = repair
  startForm.value = { repairer: '' }
  startDialogVisible.value = true
}

const resetStartForm = () => {
  startForm.value = { repairer: '' }
}

const handleStart = async () => {
  if (!startForm.value.repairer) {
    ElMessage.warning('请输入维修人员')
    return
  }
  
  submitting.value = true
  try {
    await request.put(`/repairs/${currentRepair.value.id}/start`, startForm.value)
    startDialogVisible.value = false
    loadRepairs()
    ElMessage.success('已开始维修')
  } finally {
    submitting.value = false
  }
}

const openCompleteDialog = (repair) => {
  currentRepair.value = repair
  completeForm.value = { repairContent: '' }
  completeDialogVisible.value = true
}

const resetCompleteForm = () => {
  completeForm.value = { repairContent: '' }
}

const handleComplete = async () => {
  if (!completeForm.value.repairContent) {
    ElMessage.warning('请输入维修内容')
    return
  }
  
  submitting.value = true
  try {
    await request.put(`/repairs/${currentRepair.value.id}/complete`, completeForm.value)
    completeDialogVisible.value = false
    loadRepairs()
    ElMessage.success('维修完成，设备状态已恢复正常')
  } finally {
    submitting.value = false
  }
}

const viewDetail = (repair) => {
  currentRepair.value = repair
  detailDialogVisible.value = true
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ').substring(0, 19)
}

const getStatusTagType = (status) => {
  const map = { PENDING: 'warning', IN_PROGRESS: 'primary', COMPLETED: 'success', CANCELLED: 'info' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { PENDING: '待处理', IN_PROGRESS: '维修中', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}

onMounted(() => {
  loadRepairs()
})
</script>