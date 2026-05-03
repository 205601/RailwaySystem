<template>
  <div class="page-header">
    <div class="page-title">排班与交接</div>
    <el-space>
      <el-tag type="info">排班记录：{{ scheduleList.length }}</el-tag>
      <el-tag type="success">交接日志：{{ logList.length }}</el-tag>
    </el-space>
  </div>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="action-row">
            <strong>人员排班</strong>
            <el-space>
              <el-select v-model="scheduleQuery.deptId" clearable placeholder="部门" style="width: 120px" size="small">
                <el-option v-for="dept in deptOptions" :key="dept.deptId" :value="dept.deptId" :label="dept.deptName" />
              </el-select>
              <el-date-picker v-model="scheduleQuery.shiftDate" type="date" value-format="YYYY-MM-DD" placeholder="日期" style="width: 130px" size="small" />
              <el-button type="primary" size="small" @click="loadScheduleList">查询</el-button>
              <el-button type="success" size="small" @click="openScheduleDialog">新增排班</el-button>
            </el-space>
          </div>
        </template>
        <el-table :data="scheduleList" border stripe class="table-wrap" height="420">
          <el-table-column prop="shiftDate" label="排班日期" width="120" />
          <el-table-column prop="deptName" label="部门" show-overflow-tooltip />
          <el-table-column prop="nickname" label="员工姓名">
            <template #default="{ row }">
              {{ row.nickname || row.username }}
            </template>
          </el-table-column>
          <el-table-column prop="shiftType" label="班次" width="90">
            <template #default="{ row }">
              <el-tag :type="shiftTypeTag(row.shiftType)">{{ shiftTypeLabel(row.shiftType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'info'">
                {{ row.status === 1 ? '正常' : row.status === 2 ? '请假' : '换班' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="action-row">
            <strong>交接日志</strong>
            <el-space>
              <el-select v-model="logQuery.userId" clearable placeholder="交班人" style="width: 120px" size="small">
                <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
              </el-select>
              <el-button type="primary" size="small" @click="loadLogList">查询</el-button>
              <el-button type="success" size="small" @click="openLogDialog">记录交接</el-button>
            </el-space>
          </div>
        </template>
        <el-table :data="logList" border stripe class="table-wrap" height="420">
          <el-table-column prop="shiftDate" label="班次日期" width="110" />
          <el-table-column prop="userNickname" label="交班人">
            <template #default="{ row }">{{ row.userNickname || row.userName }}</template>
          </el-table-column>
          <el-table-column prop="handoverUserNickname" label="接班人">
            <template #default="{ row }">{{ row.handoverUserNickname || row.handoverUserName }}</template>
          </el-table-column>
          <el-table-column prop="shiftContent" label="交接内容" show-overflow-tooltip />
          <el-table-column prop="abnormalStatus" label="异常状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.abnormalStatus === 1 ? 'success' : 'danger'">{{ row.abnormalStatus === 1 ? '无异常' : '有异常' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="logTime" label="记录时间" width="160" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="scheduleDialogVisible" title="新增排班" width="460px">
    <el-form :model="scheduleForm" label-width="90px">
      <el-form-item label="部门">
        <el-select v-model="scheduleForm.deptId" style="width: 100%">
          <el-option v-for="dept in deptOptions" :key="dept.deptId" :value="dept.deptId" :label="dept.deptName" />
        </el-select>
      </el-form-item>
      <el-form-item label="员工">
        <el-select v-model="scheduleForm.userId" style="width: 100%">
          <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="排班日期">
        <el-date-picker v-model="scheduleForm.shiftDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="班次">
        <el-select v-model="scheduleForm.shiftType" style="width: 100%">
          <el-option :value="1" label="早班" />
          <el-option :value="2" label="中班" />
          <el-option :value="3" label="晚班" />
          <el-option :value="4" label="休息" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="scheduleDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitSchedule">提交</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="logDialogVisible" title="记录交接班" width="520px">
    <el-form :model="logForm" label-width="90px">
      <el-form-item label="关联排班">
        <el-select v-model="logForm.scheduleId" style="width: 100%">
          <el-option v-for="s in myScheduleOptions" :key="s.scheduleId" :value="s.scheduleId" :label="`${s.shiftDate} ${shiftTypeLabel(s.shiftType)}`" />
        </el-select>
      </el-form-item>
      <el-form-item label="接班人">
        <el-select v-model="logForm.handoverUserId" style="width: 100%">
          <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="user.nickname || user.username" />
        </el-select>
      </el-form-item>
      <el-form-item label="交接内容">
        <el-input v-model="logForm.shiftContent" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="异常状态">
        <el-radio-group v-model="logForm.abnormalStatus">
          <el-radio :label="1">无异常</el-radio>
          <el-radio :label="2">有异常</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="logDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitLog">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { scheduleListApi, scheduleAddApi, shiftLogListApi, shiftLogSubmitApi, userListApi, deptTreeApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const scheduleList = ref([])
const logList = ref([])
const deptOptions = ref([])
const userOptions = ref([])

const scheduleQuery = ref({ deptId: '', shiftDate: '' })
const logQuery = ref({ userId: '' })

const scheduleDialogVisible = ref(false)
const scheduleForm = ref({ userId: null, deptId: null, shiftDate: '', shiftType: 1 })

const logDialogVisible = ref(false)
const logForm = ref({ scheduleId: null, handoverUserId: null, shiftContent: '', abnormalStatus: 1 })

const getOperatorId = () => {
  const currentUserId = Number(userStore.userInfo?.userId)
  return Number.isFinite(currentUserId) && currentUserId > 0 ? currentUserId : 1
}

const getOperatorName = () => {
  return userStore.userInfo?.username || 'admin'
}

const shiftTypeLabel = (type) => {
  const map = { 1: '早班', 2: '中班', 3: '晚班', 4: '休息' }
  return map[type] || '未知'
}

const shiftTypeTag = (type) => {
  const map = { 1: 'primary', 2: 'success', 3: 'warning', 4: 'info' }
  return map[type] || 'info'
}

const myScheduleOptions = computed(() => {
  return scheduleList.value.filter(s => Number(s.userId) === getOperatorId())
})

const loadOptions = async () => {
  try {
    const dRes = await deptTreeApi()
    deptOptions.value = dRes.data || []
    const uRes = await userListApi()
    userOptions.value = uRes.data || []
  } catch (error) {
    ElMessage.error('基础数据加载失败')
  }
}

const loadScheduleList = async () => {
  try {
    const params = {}
    if (scheduleQuery.value.deptId) params.deptId = scheduleQuery.value.deptId
    if (scheduleQuery.value.shiftDate) params.shiftDate = scheduleQuery.value.shiftDate
    const res = await scheduleListApi(params)
    scheduleList.value = res.data || []
  } catch (error) {
    ElMessage.error('排班数据加载失败')
  }
}

const loadLogList = async () => {
  try {
    const params = {}
    if (logQuery.value.userId) params.userId = logQuery.value.userId
    const res = await shiftLogListApi(params)
    logList.value = res.data || []
  } catch (error) {
    ElMessage.error('日志数据加载失败')
  }
}

const openScheduleDialog = () => {
  scheduleForm.value = { userId: null, deptId: null, shiftDate: '', shiftType: 1 }
  scheduleDialogVisible.value = true
}

const submitSchedule = async () => {
  if (!scheduleForm.value.userId || !scheduleForm.value.deptId || !scheduleForm.value.shiftDate) {
    ElMessage.error('请填写完整的排班信息')
    return
  }
  try {
    const payload = {
      ...scheduleForm.value,
      operatorName: getOperatorName()
    }
    const res = await scheduleAddApi(payload)
    if (res.code === 200) {
      ElMessage.success('排班成功')
      scheduleDialogVisible.value = false
      await loadScheduleList()
    } else {
      ElMessage.error(res.message || '排班失败')
    }
  } catch (error) {
    ElMessage.error('排班失败')
  }
}

const openLogDialog = () => {
  logForm.value = { scheduleId: null, handoverUserId: null, shiftContent: '', abnormalStatus: 1 }
  logDialogVisible.value = true
}

const submitLog = async () => {
  if (!logForm.value.scheduleId || !logForm.value.handoverUserId || !logForm.value.shiftContent?.trim()) {
    ElMessage.error('请填写完整的交接班信息')
    return
  }
  try {
    const payload = {
      ...logForm.value,
      userId: getOperatorId(),
      operatorName: getOperatorName()
    }
    const res = await shiftLogSubmitApi(payload)
    if (res.code === 200) {
      ElMessage.success('交接班记录成功')
      logDialogVisible.value = false
      await loadLogList()
    } else {
      ElMessage.error(res.message || '交接班记录失败')
    }
  } catch (error) {
    ElMessage.error('交接班记录失败')
  }
}

onMounted(async () => {
  await loadOptions()
  await loadScheduleList()
  await loadLogList()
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
