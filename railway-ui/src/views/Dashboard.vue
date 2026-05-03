<template>
  <div class="page-header">
    <div class="page-title">综合看板</div>
    <el-space>
      <el-tag type="primary">实时概览</el-tag>
      <el-tag type="danger">风险：{{ riskAlerts.length }}</el-tag>
    </el-space>
  </div>
  <el-row :gutter="16" class="grid-gap">
    <el-col v-for="item in cards" :key="item.label" :span="6" class="panel-col">
      <el-card class="page-card stat-card">
        <div class="stat-label">{{ item.label }}</div>
        <div class="stat-value">{{ item.value }}</div>
      </el-card>
    </el-col>
  </el-row>
  <el-card class="page-card page-section">
    <div ref="chartRef" class="chart-panel"></div>
    <el-table :data="trendRows" border stripe class="table-wrap trend-table" height="220">
      <el-table-column type="index" label="#" width="60" />
      <el-table-column prop="day" label="日期" min-width="160" />
      <el-table-column prop="faultCount" label="故障数" width="120" />
    </el-table>
  </el-card>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col v-for="item in managerCards" :key="item.label" :span="8" class="panel-col">
      <el-card class="page-card mini-card">
        <div class="mini-label">{{ item.label }}</div>
        <div class="mini-value">{{ item.value }}</div>
      </el-card>
    </el-col>
  </el-row>
  <el-card class="page-card page-section">
    <template #header>
      <div class="risk-header">
        <strong>风险预警看板</strong>
        <el-space>
          <el-tag type="danger">隐患 {{ riskSummary.dangerCount || 0 }}</el-tag>
          <el-tag type="warning">备件 {{ riskSummary.partCount || 0 }}</el-tag>
          <el-tag type="primary">报修 {{ riskSummary.repairCount || 0 }}</el-tag>
          <el-tag type="info">调度 {{ riskSummary.dispatchCount || 0 }}</el-tag>
        </el-space>
      </div>
    </template>
    <el-table :data="riskAlerts" border stripe class="table-wrap" height="320">
      <el-table-column prop="source" label="来源" width="80" />
      <el-table-column prop="code" label="预警编号" width="180" />
      <el-table-column prop="title" label="事件描述" min-width="220" show-overflow-tooltip />
      <el-table-column prop="level" label="等级" width="90">
        <template #default="{ row }">
          <el-tag :type="row.level === 1 ? 'danger' : row.level === 2 ? 'warning' : 'info'">{{ row.level === 1 ? '高' : row.level === 2 ? '中' : '低' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'warning' : row.status === 2 ? 'primary' : 'success'">{{ row.status === 1 ? '待处置' : row.status === 2 ? '处理中' : '已完成' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="eventTime" label="发现时间" min-width="180" />
    </el-table>
  </el-card>
</template>

<script setup>
import * as echarts from 'echarts'
import { onMounted, ref } from 'vue'
import { dashboardChartsApi, dashboardSummaryApi, managerOverviewApi, managerRiskAlertsApi } from '../api/modules'

const chartRef = ref()
const cards = ref([])
const managerCards = ref([])
const riskAlerts = ref([])
const riskSummary = ref({})
const trendRows = ref([])
const pickValue = (item, keys, fallback = null) => {
  for (const key of keys) {
    if (item?.[key] !== undefined && item?.[key] !== null && item?.[key] !== '') {
      return item[key]
    }
  }
  return fallback
}

onMounted(async () => {
  const summary = await dashboardSummaryApi()
  cards.value = [
    { label: '设备总数', value: pickValue(summary.data, ['equipmentTotal', 'equipment_total'], 0) },
    { label: '故障设备', value: pickValue(summary.data, ['faultEquipment', 'fault_equipment'], 0) },
    { label: '待整改隐患', value: pickValue(summary.data, ['dangerPending', 'danger_pending'], 0) },
    { label: '在职职工', value: pickValue(summary.data, ['staffOnJob', 'staff_on_job'], 0) }
  ]
  const chartData = await dashboardChartsApi()
  const chartPayload = chartData.data || {}
  const chart = echarts.init(chartRef.value)
  const trendDays = pickValue(chartPayload, ['faultTrendDays', 'fault_trend_days'], [])
  const trendValues = pickValue(chartPayload, ['faultTrend', 'fault_trend'], [])
  const safeTrendDays = Array.isArray(trendDays) && trendDays.length > 0 ? trendDays : ['近7天']
  const safeTrendValues = Array.isArray(trendValues) && trendValues.length > 0 ? trendValues : [0]
  trendRows.value = safeTrendDays.map((day, index) => ({
    day,
    faultCount: Number(safeTrendValues[index] ?? 0)
  }))
  chart.setOption({
    tooltip: {},
    legend: { data: ['设备故障趋势'] },
    xAxis: { data: safeTrendDays },
    yAxis: {},
    series: [{ type: 'line', name: '设备故障趋势', data: safeTrendValues }]
  })
  const managerOverview = await managerOverviewApi()
  managerCards.value = [
    { label: '今日行车日志', value: pickValue(managerOverview.data, ['todayTrainLogs', 'today_train_logs'], 0) },
    { label: '待处理报修', value: pickValue(managerOverview.data, ['pendingRepairs', 'pending_repairs'], 0) },
    { label: '逾期巡检任务', value: pickValue(managerOverview.data, ['overdueInspections', 'overdue_inspections'], 0) },
    { label: '低库存备件', value: pickValue(managerOverview.data, ['lowStockParts', 'low_stock_parts'], 0) },
    { label: '未下达命令', value: pickValue(managerOverview.data, ['draftOrders', 'draft_orders'], 0) },
    { label: '培训完成率', value: `${pickValue(chartPayload, ['trainingRate', 'training_rate'], 0)}%` }
  ]
  const alerts = await managerRiskAlertsApi()
  if (Array.isArray(alerts.data)) {
    riskAlerts.value = alerts.data
    riskSummary.value = {}
  } else {
    riskAlerts.value = alerts.data?.items || []
    riskSummary.value = alerts.data?.summary || {}
  }
  window.addEventListener('resize', () => chart.resize())
})
</script>

<style scoped>
.stat-card {
  min-height: 116px;
}
.stat-label {
  color: #6b7b99;
  font-size: 14px;
}
.stat-value {
  margin-top: 10px;
  font-size: 30px;
  font-weight: 700;
  color: #2457a6;
}
.mini-card {
  min-height: 102px;
}
.mini-label {
  color: #5a6f91;
  font-size: 13px;
}
.mini-value {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 700;
  color: #1b9a5f;
}
.chart-panel {
  height: 360px;
}
.trend-table {
  margin-top: 16px;
}
.panel-col {
  display: flex;
}
.panel-col .page-card {
  width: 100%;
}
.risk-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
