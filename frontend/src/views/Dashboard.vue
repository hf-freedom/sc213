<template>
  <div>
    <h2 style="margin-bottom: 20px">数据概览</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 32px; color: #1890ff">{{ overview.totalDevices }}</div>
            <div style="color: #909399; margin-top: 10px">设备总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 32px; color: #67c23a">{{ overview.completionRate }}%</div>
            <div style="color: #909399; margin-top: 10px">完成率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 32px; color: #e6a23c">{{ overview.abnormalRate }}%</div>
            <div style="color: #909399; margin-top: 10px">异常率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div style="text-align: center">
            <div style="font-size: 32px; color: #f56c6c">{{ overview.pendingRepairs }}</div>
            <div style="color: #909399; margin-top: 10px">待维修</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>设备健康趋势</span>
          </template>
          <div ref="healthChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>任务状态统计</span>
          </template>
          <div ref="taskChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'

const overview = ref({})
const healthChartRef = ref(null)
const taskChartRef = ref(null)

const loadData = async () => {
  overview.value = await request.get('/statistics/overview')
  
  const healthData = await request.get('/statistics/health-trend')
  renderHealthChart(healthData)
  
  const taskData = await request.get('/statistics/task-statistics')
  renderTaskChart(taskData)
}

const renderHealthChart = (data) => {
  const chart = echarts.init(healthChartRef.value)
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: data.deviceNames || [] },
    xAxis: { type: 'category', data: ['1', '2', '3', '4', '5', '6', '7', '8', '9', '10'] },
    yAxis: { type: 'value', max: 100, min: 0 },
    series: (data.healthData || []).map((item, index) => ({
      name: data.deviceNames[index],
      type: 'line',
      data: item.slice(-10)
    }))
  }
  chart.setOption(option)
}

const renderTaskChart = (data) => {
  const chart = echarts.init(taskChartRef.value)
  const statusCount = data.statusCount || {}
  const option = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: '60%',
      data: Object.keys(statusCount).map(key => ({
        value: statusCount[key],
        name: key
      }))
    }]
  }
  chart.setOption(option)
}

onMounted(() => {
  loadData()
})
</script>