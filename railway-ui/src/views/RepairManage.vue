<template>
  <div class="page-header">
    <div class="page-title">报修管理</div>
    <el-space>
      <el-tag type="info">报修单：{{ requestList.length }}</el-tag>
      <el-tag type="warning">待派工：{{ pendingRequestCount }}</el-tag>
      <el-tag type="primary">派工：{{ dispatchList.length }}</el-tag>
      <el-tag type="success">维修记录：{{ recordList.length }}</el-tag>
    </el-space>
  </div>
  <el-card class="page-card page-section">
    <div class="action-row">
      <el-space>
        <el-select v-model="requestStatusFilter" clearable placeholder="报修状态" style="width: 140px">
          <el-option :value="1" label="待派工" />
          <el-option :value="2" label="维修中" />
          <el-option :value="3" label="已完成" />
        </el-select>
        <el-button type="primary" @click="reloadRequests">筛选</el-button>
        <el-button @click="resetFilter">重置</el-button>
      </el-space>
      <el-space>
        <el-button type="success" @click="openRequestDialog">新增报修</el-button>
        <el-button type="warning" @click="openDispatchDialog()">派工</el-button>
        <el-button type="primary" @click="openRecordDialog()">录入维修</el-button>
        <el-button @click="loadAll">刷新</el-button>
      </el-space>
    </div>
  </el-card>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header><strong>报修单列表</strong></template>
        <el-table :data="requestList" border stripe class="table-wrap" height="360">
          <el-table-column prop="requestNo" label="报修单号" min-width="150" />
          <el-table-column prop="equipName" label="设备" show-overflow-tooltip />
          <el-table-column prop="reportUsername" label="报修人" width="110" />
          <el-table-column prop="urgency" label="紧急度" width="90">
            <template #default="{ row }">
              <el-tag :type="row.urgency === 3 ? 'danger' : row.urgency === 2 ? 'warning' : 'info'">
                {{ urgencyLabel(row.urgency) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="reportTime" label="报修时间" width="170" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="requestStatusTag(row.status)">{{ requestStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-space>
                <el-button link type="warning" :disabled="Number(row.status) !== 1" @click="openDispatchDialog(row)">派工</el-button>
                <el-button link type="primary" :disabled="Number(row.status) !== 2" @click="openRecordDialog(row)">维修</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header><strong>派工记录</strong></template>
        <el-table :data="dispatchList" border stripe class="table-wrap" height="360">
          <el-table-column prop="requestNo" label="报修单号" min-width="150" />
          <el-table-column prop="equipName" label="设备" show-overflow-tooltip />
          <el-table-column prop="dispatcherName" label="调度人" width="110" />
          <el-table-column prop="repairUserName" label="检修人" width="110" />
          <el-table-column prop="expectFinishTime" label="预计完成" width="170" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : 'warning'">{{ dispatchStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="24">
      <el-card class="page-card">
        <template #header><strong>维修记录</strong></template>
        <el-table :data="recordList" border stripe class="table-wrap" height="320">
          <el-table-column prop="requestNo" label="报修单号" min-width="150" />
          <el-table-column prop="equipName" label="设备" show-overflow-tooltip />
          <el-table-column prop="repairUserName" label="检修人" width="110" />
          <el-table-column prop="result" label="处理结果" show-overflow-tooltip />
          <el-table-column prop="repairTime" label="维修时间" width="170" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : 'info'">{{ recordStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="requestDialogVisible" title="新增报修" width="520px">
    <el-form :model="requestForm" label-width="92px">
      <el-form-item label="设备">
        <el-select v-model="requestForm.equipId" style="width: 100%" placeholder="请选择设备">
          <el-option v-for="equip in equipmentList" :key="equip.equipId" :value="equip.equipId" :label="`${equip.equipNo}｜${equip.name}`" />
        </el-select>
      </el-form-item>
      <el-form-item label="报修人">
        <el-select v-model="requestForm.reportUserId" style="width: 100%" placeholder="请选择人员">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="紧急度">
        <el-select v-model="requestForm.urgency" style="width: 100%">
          <el-option :value="1" label="一般" />
          <el-option :value="2" label="紧急" />
          <el-option :value="3" label="重大" />
        </el-select>
      </el-form-item>
      <el-form-item label="报修时间">
        <el-date-picker v-model="requestForm.reportTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="故障描述">
        <el-input v-model="requestForm.faultDesc" type="textarea" rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="requestDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRequest">提交</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="dispatchDialogVisible" title="派工" width="520px">
    <el-form :model="dispatchForm" label-width="92px">
      <el-form-item label="报修单">
        <el-select v-model="dispatchForm.requestId" style="width: 100%">
          <el-option v-for="item in requestList" :key="item.requestId" :value="item.requestId" :label="`${item.requestNo}｜${item.equipName || ''}`" />
        </el-select>
      </el-form-item>
      <el-form-item label="调度人">
        <el-select v-model="dispatchForm.dispatcherId" style="width: 100%">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="检修人">
        <el-select v-model="dispatchForm.repairUserId" style="width: 100%">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="派工时间">
        <el-date-picker v-model="dispatchForm.dispatchTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="预计完成">
        <el-date-picker v-model="dispatchForm.expectFinishTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dispatchDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDispatch">提交</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="recordDialogVisible" title="维修记录" width="520px">
    <el-form :model="recordForm" label-width="92px">
      <el-form-item label="报修单">
        <el-select v-model="recordForm.requestId" style="width: 100%">
          <el-option v-for="item in requestList" :key="item.requestId" :value="item.requestId" :label="`${item.requestNo}｜${item.equipName || ''}`" />
        </el-select>
      </el-form-item>
      <el-form-item label="检修人">
        <el-select v-model="recordForm.repairUserId" style="width: 100%">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="维修时间">
        <el-date-picker v-model="recordForm.repairTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="recordForm.status" style="width: 100%">
          <el-option :value="1" label="处理中" />
          <el-option :value="2" label="已完成" />
        </el-select>
      </el-form-item>
      <el-form-item label="过程描述">
        <el-input v-model="recordForm.processDesc" type="textarea" rows="2" />
      </el-form-item>
      <el-form-item label="更换部件">
        <el-input v-model="recordForm.replaceParts" />
      </el-form-item>
      <el-form-item label="处理结果">
        <el-input v-model="recordForm.result" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="recordDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRecord">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { equipmentListApi, repairDispatchCreateApi, repairDispatchListApi, repairRecordCreateApi, repairRecordListApi, repairRequestCreateApi, repairRequestListApi, userListApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const requestList = ref([])
const dispatchList = ref([])
const recordList = ref([])
const equipmentList = ref([])
const userList = ref([])
const requestStatusFilter = ref(null)
const requestDialogVisible = ref(false)
const dispatchDialogVisible = ref(false)
const recordDialogVisible = ref(false)
const requestForm = ref({ equipId: null, reportUserId: null, urgency: 1, reportTime: '', faultDesc: '' })
const dispatchForm = ref({ requestId: null, dispatcherId: null, repairUserId: null, dispatchTime: '', expectFinishTime: '' })
const recordForm = ref({ requestId: null, repairUserId: null, repairTime: '', status: 2, processDesc: '', replaceParts: '', result: '' })

const pendingRequestCount = computed(() => requestList.value.filter((item) => Number(item.status) === 1).length)

const operatorName = computed(() => userStore.userInfo?.username || userStore.userInfo?.nickname || 'admin')
const pickValue = (item, keys, fallback = null) => {
  for (const key of keys) {
    if (item?.[key] !== undefined && item?.[key] !== null && item?.[key] !== '') {
      return item[key]
    }
  }
  return fallback
}
const hasText = (value) => String(value || '').trim().length > 0
const resolveEquipName = (equipId) => {
  if (!equipId) return ''
  const equip = equipmentList.value.find((item) => Number(item.equipId) === Number(equipId))
  return equip?.name || ''
}
const resolveRequestNo = (requestId) => {
  if (!requestId) return '-'
  const request = requestList.value.find((item) => Number(item.requestId) === Number(requestId))
  return request?.requestNo || '-'
}
const resolveRequestEquipName = (requestId) => {
  if (!requestId) return ''
  const request = requestList.value.find((item) => Number(item.requestId) === Number(requestId))
  if (request?.equipName) return request.equipName
  return resolveEquipName(request?.equipId)
}
const hasEquipName = (item) => hasText(item?.equipName)
const normalizeRequestItem = (item) => {
  const requestId = pickValue(item, ['requestId', 'request_id', 'requestid'], null)
  const equipId = pickValue(item, ['equipId', 'equip_id', 'equipid'], null)
  const requestNo = pickValue(item, ['requestNo', 'request_no', 'requestno'], requestId ? `REP-${requestId}` : '-')
  return {
    ...item,
    requestId,
    requestNo,
    equipId,
    equipName: pickValue(item, ['equipName', 'equip_name', 'equipname'], resolveEquipName(equipId)),
    reportUsername: pickValue(item, ['reportUsername', 'report_username', 'reportusername'], '-'),
    urgency: Number(pickValue(item, ['urgency'], 1)),
    status: Number(pickValue(item, ['status'], 1))
  }
}
const normalizeDispatchItem = (item) => {
  const requestId = pickValue(item, ['requestId', 'request_id', 'requestid'], null)
  const equipId = pickValue(item, ['equipId', 'equip_id', 'equipid'], null)
  return {
    ...item,
    requestId,
    requestNo: pickValue(item, ['requestNo', 'request_no', 'requestno'], resolveRequestNo(requestId)),
    equipName: pickValue(item, ['equipName', 'equip_name', 'equipname'], resolveRequestEquipName(requestId) || resolveEquipName(equipId)),
    dispatcherName: pickValue(item, ['dispatcherName', 'dispatcher_name', 'dispatchername'], '-'),
    repairUserName: pickValue(item, ['repairUserName', 'repair_user_name', 'repairusername'], '-'),
    status: Number(pickValue(item, ['status'], 1))
  }
}
const normalizeRecordItem = (item) => {
  const requestId = pickValue(item, ['requestId', 'request_id', 'requestid'], null)
  const equipId = pickValue(item, ['equipId', 'equip_id', 'equipid'], null)
  return {
    ...item,
    requestId,
    requestNo: pickValue(item, ['requestNo', 'request_no', 'requestno'], resolveRequestNo(requestId)),
    equipName: pickValue(item, ['equipName', 'equip_name', 'equipname'], resolveRequestEquipName(requestId) || resolveEquipName(equipId)),
    repairUserName: pickValue(item, ['repairUserName', 'repair_user_name', 'repairusername'], '-'),
    status: Number(pickValue(item, ['status'], 1))
  }
}

const loadOptions = async () => {
  const [equipRes, userRes] = await Promise.all([equipmentListApi(), userListApi()])
  equipmentList.value = equipRes.data || []
  userList.value = userRes.data || []
}

const loadRequests = async () => {
  const res = await repairRequestListApi({ status: requestStatusFilter.value ?? undefined })
  requestList.value = (res.data || []).map(normalizeRequestItem).filter(hasEquipName)
  dispatchList.value = dispatchList.value.map(normalizeDispatchItem).filter(hasEquipName)
  recordList.value = recordList.value.map(normalizeRecordItem).filter(hasEquipName)
}

const loadDispatches = async () => {
  const res = await repairDispatchListApi()
  dispatchList.value = (res.data || []).map(normalizeDispatchItem).filter(hasEquipName)
}

const loadRecords = async () => {
  const res = await repairRecordListApi()
  recordList.value = (res.data || []).map(normalizeRecordItem).filter(hasEquipName)
}

const loadAll = async () => {
  await Promise.all([loadRequests(), loadDispatches(), loadRecords()])
}

const reloadRequests = async () => {
  await loadRequests()
}

const resetFilter = async () => {
  requestStatusFilter.value = null
  await loadRequests()
}

const openRequestDialog = () => {
  requestForm.value = { equipId: null, reportUserId: null, urgency: 1, reportTime: '', faultDesc: '' }
  requestDialogVisible.value = true
}

const openDispatchDialog = (row) => {
  dispatchForm.value = {
    requestId: row?.requestId || null,
    dispatcherId: row?.dispatcherId || null,
    repairUserId: row?.repairUserId || null,
    dispatchTime: '',
    expectFinishTime: ''
  }
  dispatchDialogVisible.value = true
}

const openRecordDialog = (row) => {
  recordForm.value = {
    requestId: row?.requestId || null,
    repairUserId: row?.repairUserId || null,
    repairTime: '',
    status: 2,
    processDesc: '',
    replaceParts: '',
    result: ''
  }
  recordDialogVisible.value = true
}

const submitRequest = async () => {
  if (!requestForm.value.equipId || !requestForm.value.reportUserId || !requestForm.value.faultDesc?.trim()) {
    ElMessage.error('设备、报修人和故障描述不能为空')
    return
  }
  const payload = {
    equipId: Number(requestForm.value.equipId),
    reportUserId: Number(requestForm.value.reportUserId),
    urgency: Number(requestForm.value.urgency),
    reportTime: requestForm.value.reportTime || null,
    faultDesc: requestForm.value.faultDesc.trim(),
    operatorName: operatorName.value
  }
  const res = await repairRequestCreateApi(payload)
  if (res.code === 200) {
    ElMessage.success('报修单已创建')
    requestDialogVisible.value = false
    await loadAll()
  }
}

const submitDispatch = async () => {
  if (!dispatchForm.value.requestId || !dispatchForm.value.dispatcherId || !dispatchForm.value.repairUserId) {
    ElMessage.error('报修单、调度人、检修人不能为空')
    return
  }
  const payload = {
    requestId: Number(dispatchForm.value.requestId),
    dispatcherId: Number(dispatchForm.value.dispatcherId),
    repairUserId: Number(dispatchForm.value.repairUserId),
    dispatchTime: dispatchForm.value.dispatchTime || null,
    expectFinishTime: dispatchForm.value.expectFinishTime || null,
    operatorName: operatorName.value
  }
  const res = await repairDispatchCreateApi(payload)
  if (res.code === 200) {
    ElMessage.success('派工已完成')
    dispatchDialogVisible.value = false
    await loadAll()
  }
}

const submitRecord = async () => {
  if (!recordForm.value.requestId || !recordForm.value.repairUserId) {
    ElMessage.error('报修单和检修人不能为空')
    return
  }
  const payload = {
    requestId: Number(recordForm.value.requestId),
    repairUserId: Number(recordForm.value.repairUserId),
    repairTime: recordForm.value.repairTime || null,
    status: Number(recordForm.value.status),
    processDesc: recordForm.value.processDesc?.trim() || null,
    replaceParts: recordForm.value.replaceParts?.trim() || null,
    result: recordForm.value.result?.trim() || null,
    operatorName: operatorName.value
  }
  const res = await repairRecordCreateApi(payload)
  if (res.code === 200) {
    ElMessage.success('维修记录已提交')
    recordDialogVisible.value = false
    await loadAll()
  }
}

const urgencyLabel = (value) => {
  if (Number(value) === 3) return '重大'
  if (Number(value) === 2) return '紧急'
  return '一般'
}

const requestStatusLabel = (status) => {
  if (Number(status) === 1) return '待派工'
  if (Number(status) === 2) return '维修中'
  if (Number(status) === 3) return '已完成'
  return '未知'
}

const requestStatusTag = (status) => {
  if (Number(status) === 1) return 'warning'
  if (Number(status) === 2) return 'primary'
  if (Number(status) === 3) return 'success'
  return 'info'
}

const dispatchStatusLabel = (status) => {
  if (Number(status) === 1) return '已派工'
  if (Number(status) === 2) return '已完成'
  return '未知'
}

const recordStatusLabel = (status) => {
  if (Number(status) === 2) return '已完成'
  return '处理中'
}

onMounted(async () => {
  try {
    await loadOptions()
  } catch (error) {
    ElMessage.error('基础数据加载失败')
  }
  try {
    await loadAll()
  } catch (error) {
    ElMessage.error('报修数据加载失败')
  }
})
</script>

<style scoped>
.action-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.panel-col {
  display: flex;
}
.panel-col .page-card {
  width: 100%;
}
</style>
