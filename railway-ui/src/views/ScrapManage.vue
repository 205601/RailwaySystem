<template>
  <div class="page-header">
    <div class="page-title">报废审批</div>
    <el-space>
      <el-tag type="info">报废单：{{ scrapList.length }}</el-tag>
      <el-tag type="warning">待审批：{{ pendingCount }}</el-tag>
      <el-tag type="success">已通过：{{ approvedCount }}</el-tag>
      <el-tag type="danger">已驳回：{{ rejectedCount }}</el-tag>
    </el-space>
  </div>
  <el-card class="page-card page-section">
    <div class="action-row">
      <el-space>
        <el-button type="success" @click="openApplyDialog">提交报废</el-button>
        <el-button @click="loadList">刷新</el-button>
      </el-space>
    </div>
  </el-card>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="24">
      <el-card class="page-card">
        <template #header><strong>报废申请列表</strong></template>
        <el-table :data="scrapList" border stripe class="table-wrap" height="420">
          <el-table-column prop="equipNo" label="设备编号" min-width="150" />
          <el-table-column prop="equipName" label="设备名称" show-overflow-tooltip />
          <el-table-column prop="applyUserName" label="申请人" width="120" />
          <el-table-column prop="applyTime" label="申请时间" width="170" />
          <el-table-column prop="reason" label="原因" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="approveUserName" label="审批人" width="120" />
          <el-table-column prop="approveTime" label="审批时间" width="170" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button link type="primary" :disabled="Number(row.status) !== 1" @click="openApproveDialog(row)">审批</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="applyDialogVisible" title="提交报废" width="520px">
    <el-form :model="applyForm" label-width="92px">
      <el-form-item label="设备">
        <el-select v-model="applyForm.equipId" style="width: 100%" placeholder="请选择设备">
          <el-option v-for="equip in equipmentList" :key="equip.equipId" :value="equip.equipId" :label="`${equip.equipNo}｜${equip.name}`" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请人">
        <el-select v-model="applyForm.applyUserId" style="width: 100%" placeholder="请选择人员">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请时间">
        <el-date-picker v-model="applyForm.applyTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
      <el-form-item label="报废原因">
        <el-input v-model="applyForm.reason" type="textarea" rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="applyDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitApply">提交</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="approveDialogVisible" title="报废审批" width="480px">
    <el-form :model="approveForm" label-width="92px">
      <el-form-item label="审批结果">
        <el-select v-model="approveForm.status" style="width: 100%">
          <el-option :value="2" label="通过" />
          <el-option :value="3" label="驳回" />
        </el-select>
      </el-form-item>
      <el-form-item label="审批人">
        <el-select v-model="approveForm.approveUserId" style="width: 100%">
          <el-option v-for="user in userList" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="审批时间">
        <el-date-picker v-model="approveForm.approveTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="approveDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitApprove">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { equipmentListApi, scrapApplyApi, scrapApproveApi, scrapListApi, userListApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const scrapList = ref([])
const equipmentList = ref([])
const userList = ref([])
const applyDialogVisible = ref(false)
const approveDialogVisible = ref(false)
const applyForm = ref({ equipId: null, applyUserId: null, applyTime: '', reason: '' })
const approveForm = ref({ scrapId: null, status: 2, approveUserId: null, approveTime: '' })

const pendingCount = computed(() => scrapList.value.filter((item) => Number(item.status) === 1).length)
const approvedCount = computed(() => scrapList.value.filter((item) => Number(item.status) === 2).length)
const rejectedCount = computed(() => scrapList.value.filter((item) => Number(item.status) === 3).length)

const operatorName = computed(() => userStore.userInfo?.username || userStore.userInfo?.nickname || 'admin')

const loadOptions = async () => {
  const [equipRes, userRes] = await Promise.all([equipmentListApi(), userListApi()])
  equipmentList.value = equipRes.data || []
  userList.value = userRes.data || []
}

const loadList = async () => {
  const res = await scrapListApi()
  scrapList.value = res.data || []
}

const openApplyDialog = () => {
  applyForm.value = { equipId: null, applyUserId: null, applyTime: '', reason: '' }
  applyDialogVisible.value = true
}

const openApproveDialog = (row) => {
  approveForm.value = { scrapId: row.scrapId, status: 2, approveUserId: null, approveTime: '' }
  approveDialogVisible.value = true
}

const submitApply = async () => {
  if (!applyForm.value.equipId || !applyForm.value.applyUserId || !applyForm.value.reason?.trim()) {
    ElMessage.error('设备、申请人、报废原因不能为空')
    return
  }
  const payload = {
    equipId: Number(applyForm.value.equipId),
    applyUserId: Number(applyForm.value.applyUserId),
    applyTime: applyForm.value.applyTime || null,
    reason: applyForm.value.reason.trim(),
    operatorName: operatorName.value
  }
  const res = await scrapApplyApi(payload)
  if (res.code === 200) {
    ElMessage.success('报废申请已提交')
    applyDialogVisible.value = false
    await loadList()
  }
}

const submitApprove = async () => {
  if (!approveForm.value.scrapId || !approveForm.value.approveUserId) {
    ElMessage.error('审批人不能为空')
    return
  }
  const payload = {
    scrapId: Number(approveForm.value.scrapId),
    status: Number(approveForm.value.status),
    approveUserId: Number(approveForm.value.approveUserId),
    approveTime: approveForm.value.approveTime || null,
    operatorName: operatorName.value
  }
  const res = await scrapApproveApi(payload)
  if (res.code === 200) {
    ElMessage.success('审批完成')
    approveDialogVisible.value = false
    await loadList()
  }
}

const statusLabel = (status) => {
  if (Number(status) === 1) return '待审批'
  if (Number(status) === 2) return '已通过'
  if (Number(status) === 3) return '已驳回'
  return '未知'
}

const statusTag = (status) => {
  if (Number(status) === 1) return 'warning'
  if (Number(status) === 2) return 'success'
  if (Number(status) === 3) return 'danger'
  return 'info'
}

onMounted(async () => {
  try {
    await loadOptions()
  } catch (error) {
    ElMessage.error('基础数据加载失败')
  }
  try {
    await loadList()
  } catch (error) {
    ElMessage.error('报废数据加载失败')
  }
})
</script>

<style scoped>
.action-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
