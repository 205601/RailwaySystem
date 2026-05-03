<template>
  <div class="page-header">
    <div class="page-title">调度与行车日志</div>
    <el-space>
      <el-tag type="primary">命令数：{{ orders.length }}</el-tag>
      <el-tag type="success">日志数：{{ logs.length }}</el-tag>
      <el-button type="primary" @click="openOrderDialog">新增命令</el-button>
      <el-button @click="openTrainLogDialog">新增行车日志</el-button>
    </el-space>
  </div>
  <el-row :gutter="16" class="grid-gap">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header><strong>调度命令</strong></template>
        <el-table :data="orders" border stripe class="table-wrap" height="340">
          <el-table-column prop="orderNo" label="命令编号" />
          <el-table-column prop="title" label="标题" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'warning' : row.status === 2 ? 'success' : 'info'">
                {{ row.status === 1 ? '待下发' : row.status === 2 ? '已下发' : '已归档' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-space>
                <el-button link type="primary" :disabled="Number(row.status) !== 0" @click="auditOrder(row)">下达</el-button>
                <el-button link type="success" :disabled="Number(row.status) !== 1" @click="feedbackOrder(row)">反馈</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header><strong>行车日志</strong></template>
        <el-table :data="logs" border stripe class="table-wrap" height="340">
          <el-table-column prop="trainNo" label="车次" width="110" />
          <el-table-column prop="stationName" label="车站" show-overflow-tooltip />
          <el-table-column prop="runDate" label="日期" width="120" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-dialog v-model="orderDialogVisible" title="新增调度命令" width="560px">
    <el-form :model="orderForm" label-width="92px">
      <el-form-item label="命令标题">
        <el-input v-model="orderForm.title" placeholder="请输入命令标题" />
      </el-form-item>
      <el-form-item label="命令类型">
        <el-select v-model="orderForm.type" style="width: 100%">
          <el-option :value="1" label="限速命令" />
          <el-option :value="2" label="行车变更" />
          <el-option :value="3" label="施工命令" />
        </el-select>
      </el-form-item>
      <el-form-item label="命令内容">
        <el-input v-model="orderForm.content" type="textarea" :rows="4" placeholder="请输入命令内容" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="orderDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitOrder">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="logDialogVisible" title="新增行车日志" width="560px">
    <el-form :model="logForm" label-width="92px">
      <el-form-item label="车次">
        <el-input v-model="logForm.trainNo" placeholder="例如 G101" />
      </el-form-item>
      <el-form-item label="车站">
        <el-input v-model="logForm.stationName" placeholder="例如 北京南站" />
      </el-form-item>
      <el-form-item label="股道">
        <el-input v-model="logForm.trackNo" placeholder="例如 6" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="logDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitTrainLog">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { dispatchAuditApi, dispatchCreateApi, dispatchFeedbackApi, dispatchListApi, trainLogCreateApi, trainLogListApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const orders = ref([])
const logs = ref([])
const orderDialogVisible = ref(false)
const logDialogVisible = ref(false)
const orderForm = ref({ title: '', type: 1, content: '' })
const logForm = ref({ trainNo: '', stationName: '', trackNo: '' })

const getOperatorId = () => {
  const userId = Number(userStore.userInfo?.userId)
  return Number.isFinite(userId) && userId > 0 ? userId : 1
}

const loadData = async () => {
  const orderRes = await dispatchListApi()
  const logRes = await trainLogListApi()
  orders.value = orderRes.data || []
  logs.value = logRes.data || []
}

const openOrderDialog = () => {
  orderForm.value = { title: '', type: 1, content: '' }
  orderDialogVisible.value = true
}

const openTrainLogDialog = () => {
  logForm.value = { trainNo: '', stationName: '', trackNo: '' }
  logDialogVisible.value = true
}

const submitOrder = async () => {
  if (!orderForm.value.title || !orderForm.value.content) {
    ElMessage.error('请填写命令标题和内容')
    return
  }
  const res = await dispatchCreateApi({
    title: orderForm.value.title.trim(),
    type: Number(orderForm.value.type),
    content: orderForm.value.content.trim(),
    draftUserId: getOperatorId(),
    status: 0
  })
  if (res.code === 200) {
    ElMessage.success('调度命令已创建')
    orderDialogVisible.value = false
    await loadData()
    return
  }
  ElMessage.error(res.message || '创建命令失败')
}

const submitTrainLog = async () => {
  if (!logForm.value.trainNo || !logForm.value.stationName) {
    ElMessage.error('请填写车次和车站')
    return
  }
  const res = await trainLogCreateApi({
    trainNo: logForm.value.trainNo.trim(),
    stationName: logForm.value.stationName.trim(),
    trackNo: logForm.value.trackNo?.trim() || null,
    operatorId: getOperatorId()
  })
  if (res.code === 200) {
    ElMessage.success('行车日志已新增')
    logDialogVisible.value = false
    await loadData()
    return
  }
  ElMessage.error(res.message || '新增行车日志失败')
}

const auditOrder = async (row) => {
  const res = await dispatchAuditApi(row.orderId, { auditUserId: getOperatorId() })
  if (res.code === 200) {
    ElMessage.success('命令已下达')
    await loadData()
    return
  }
  ElMessage.error(res.message || '下达失败')
}

const feedbackOrder = async (row) => {
  const res = await dispatchFeedbackApi(row.orderId, { remark: '执行反馈已提交' })
  if (res.code === 200) {
    ElMessage.success('执行反馈已提交')
    await loadData()
    return
  }
  ElMessage.error(res.message || '反馈失败')
}

onMounted(loadData)
</script>

<style scoped>
.panel-col {
  display: flex;
}
.panel-card {
  width: 100%;
}
.panel-card :deep(.el-card__body) {
  padding: 0 12px 12px;
}
</style>
