<template>
  <div class="page-header">
    <div class="page-title">系统管理</div>
    <el-space>
      <el-tag type="info">用户：{{ userList.length }}</el-tag>
      <el-tag type="success">角色：{{ roleList.length }}</el-tag>
      <el-tag type="primary">部门：{{ deptList.length }}</el-tag>
      <el-tag type="warning">参数：{{ paramList.length }}</el-tag>
      <el-tag type="danger">数据表：{{ databaseStats.length }}</el-tag>
    </el-space>
  </div>
  <el-row :gutter="16" class="grid-gap">
    <el-col :span="6">
      <el-card class="page-card metric-card">
        <div class="metric-label">CPU 使用率</div>
        <h2 class="metric-value">{{ metric.cpuUsage || 0 }}%</h2>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="page-card metric-card">
        <div class="metric-label">内存使用率</div>
        <h2 class="metric-value">{{ metric.memoryUsage || 0 }}%</h2>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="page-card metric-card">
        <div class="metric-label">磁盘使用率</div>
        <h2 class="metric-value">{{ metric.diskUsage || 0 }}%</h2>
      </el-card>
    </el-col>
    <el-col :span="6">
      <el-card class="page-card metric-card">
        <div class="metric-label">在线用户</div>
        <h2 class="metric-value">{{ onlineUsers.length }}</h2>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>用户管理</strong>
            <el-tag type="info">默认重置密码：123456</el-tag>
          </div>
        </template>
        <el-table :data="userList" border stripe class="table-wrap" height="320">
          <el-table-column prop="userId" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
          <el-table-column prop="phone" label="手机" width="120" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-space>
                <el-button link type="primary" @click="toggleUserStatus(row)">{{ Number(row.status) === 1 ? '停用' : '启用' }}</el-button>
                <el-button link type="warning" @click="resetPassword(row)">重置密码</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>角色管理</strong>
            <el-button size="small" type="primary" @click="openRoleCreateDialog">新增角色</el-button>
          </div>
        </template>
        <el-table :data="roleList" border stripe class="table-wrap" height="320">
          <el-table-column prop="roleId" label="ID" width="80" />
          <el-table-column prop="roleName" label="角色名" />
          <el-table-column prop="roleCode" label="角色编码" />
          <el-table-column prop="dataScope" label="数据范围" width="90" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="210">
            <template #default="{ row }">
              <el-space>
                <el-button link type="primary" @click="openRoleEditDialog(row)">编辑</el-button>
                <el-button link type="warning" @click="toggleRoleStatus(row)">{{ Number(row.status) === 1 ? '停用' : '启用' }}</el-button>
                <el-button link type="danger" @click="deleteRole(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>部门管理</strong>
            <el-button size="small" type="primary" @click="openDeptCreateDialog">新增部门</el-button>
          </div>
        </template>
        <el-table :data="deptList" border stripe class="table-wrap" height="320">
          <el-table-column prop="deptId" label="ID" width="80" />
          <el-table-column prop="deptName" label="部门名称" show-overflow-tooltip />
          <el-table-column prop="parentId" label="上级ID" width="90" />
          <el-table-column prop="leader" label="负责人" width="110" />
          <el-table-column prop="phone" label="电话" width="120" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="210">
            <template #default="{ row }">
              <el-space>
                <el-button link type="primary" @click="openDeptEditDialog(row)">编辑</el-button>
                <el-button link type="warning" @click="toggleDeptStatus(row)">{{ Number(row.status) === 1 ? '停用' : '启用' }}</el-button>
                <el-button link type="danger" @click="deleteDept(row)">删除</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <strong>系统参数</strong>
        </template>
        <el-table :data="paramList" border stripe class="table-wrap" height="320">
          <el-table-column prop="paramId" label="ID" width="80" />
          <el-table-column prop="paramName" label="参数名" show-overflow-tooltip />
          <el-table-column prop="paramKey" label="参数键" show-overflow-tooltip />
          <el-table-column prop="paramValue" label="参数值" show-overflow-tooltip />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="24">
      <el-card class="page-card">
        <template #header>
          <strong>数据库表数据统计</strong>
        </template>
        <el-table :data="databaseStats" border stripe class="table-wrap" height="280">
          <el-table-column prop="tableName" label="表名" show-overflow-tooltip />
          <el-table-column prop="rowCount" label="记录数" width="120" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>登录日志</strong>
            <el-button size="small" @click="cleanLoginLogs">清空日志</el-button>
          </div>
        </template>
        <el-table :data="loginLogs" border stripe class="table-wrap" height="320">
          <el-table-column prop="logId" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" width="120" />
          <el-table-column prop="ip" label="IP" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="loginTime" label="登录时间" />
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>操作日志</strong>
            <el-button size="small" @click="cleanOperationLogs">清空日志</el-button>
          </div>
        </template>
        <el-table :data="operationLogs" border stripe class="table-wrap" height="320">
          <el-table-column prop="logId" label="ID" width="80" />
          <el-table-column prop="title" label="标题" show-overflow-tooltip />
          <el-table-column prop="operName" label="操作人" />
          <el-table-column prop="operIp" label="IP" />
          <el-table-column prop="operTime" label="时间" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-dialog v-model="roleDialogVisible" :title="roleEditing ? '编辑角色' : '新增角色'" width="520px">
    <el-form :model="roleForm" label-width="92px">
      <el-form-item label="角色名称"><el-input v-model="roleForm.roleName" placeholder="请输入角色名称" /></el-form-item>
      <el-form-item label="角色编码"><el-input v-model="roleForm.roleCode" placeholder="请输入角色编码" /></el-form-item>
      <el-form-item label="数据范围">
        <el-select v-model="roleForm.dataScope" style="width: 100%">
          <el-option :value="1" label="全部数据" />
          <el-option :value="2" label="本部门及以下" />
          <el-option :value="3" label="仅本部门" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="roleForm.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="roleDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitRole">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="deptDialogVisible" :title="deptEditing ? '编辑部门' : '新增部门'" width="560px">
    <el-form :model="deptForm" label-width="92px">
      <el-form-item label="部门名称"><el-input v-model="deptForm.deptName" placeholder="请输入部门名称" /></el-form-item>
      <el-form-item label="上级部门">
        <el-select v-model="deptForm.parentId" style="width: 100%">
          <el-option :value="0" label="顶级部门" />
          <el-option v-for="dept in deptParentOptions" :key="dept.deptId" :value="dept.deptId" :label="dept.deptName" />
        </el-select>
      </el-form-item>
      <el-form-item label="排序"><el-input-number v-model="deptForm.orderNum" :min="0" style="width: 100%" /></el-form-item>
      <el-form-item label="负责人"><el-input v-model="deptForm.leader" placeholder="请输入负责人" /></el-form-item>
      <el-form-item label="电话"><el-input v-model="deptForm.phone" placeholder="请输入联系电话" /></el-form-item>
      <el-form-item label="邮箱"><el-input v-model="deptForm.email" placeholder="请输入邮箱" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="deptForm.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="deptDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDept">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { cleanLoginLogApi, cleanOperationLogApi, databaseStatsApi, deptCreateApi, deptDeleteApi, deptStatusApi, deptTreeApi, deptUpdateApi, latestMetricApi, loginLogApi, onlineUsersApi, operationLogApi, paramListApi, roleCreateApi, roleDeleteApi, roleListApi, roleStatusApi, roleUpdateApi, userListApi, userResetPasswordApi, userStatusApi } from '../api/modules'

const userList = ref([])
const roleList = ref([])
const deptList = ref([])
const paramList = ref([])
const databaseStats = ref([])
const loginLogs = ref([])
const operationLogs = ref([])
const onlineUsers = ref([])
const metric = ref({})
const roleDialogVisible = ref(false)
const roleEditing = ref(false)
const roleForm = ref({ roleId: null, roleName: '', roleCode: '', dataScope: 1, status: 1 })
const deptDialogVisible = ref(false)
const deptEditing = ref(false)
const deptForm = ref({ deptId: null, deptName: '', parentId: 0, orderNum: 0, leader: '', phone: '', email: '', status: 1 })
const firstLoad = ref(true)
const deptParentOptions = computed(() => deptList.value.filter((item) => !deptEditing.value || Number(item.deptId) !== Number(deptForm.value.deptId)))
const resolveData = (taskResult, fallback = []) => {
  if (taskResult.status !== 'fulfilled') {
    return fallback
  }
  const payload = taskResult.value
  if (!payload || payload.code !== 200) {
    return fallback
  }
  return payload.data || fallback
}

const loadData = async () => {
  const [users, roles, depts, params, dbStats, logs, opLogs, online, metricRes] = await Promise.allSettled([
    userListApi(),
    roleListApi(),
    deptTreeApi(),
    paramListApi(),
    databaseStatsApi(),
    loginLogApi(),
    operationLogApi(),
    onlineUsersApi(),
    latestMetricApi()
  ])
  userList.value = resolveData(users)
  roleList.value = resolveData(roles)
  deptList.value = resolveData(depts)
  paramList.value = resolveData(params)
  databaseStats.value = resolveData(dbStats)
  loginLogs.value = resolveData(logs)
  operationLogs.value = resolveData(opLogs)
  onlineUsers.value = resolveData(online)
  metric.value = resolveData(metricRes, {})
  const failedCount = [users, roles, depts, params, dbStats, logs, opLogs, online, metricRes].filter((item) => item.status === 'rejected').length
  if (failedCount > 0 && firstLoad.value) {
    ElMessage.warning('部分系统数据加载失败，已展示可用数据')
  }
  firstLoad.value = false
}

const toggleUserStatus = async (row) => {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const res = await userStatusApi(row.userId, nextStatus)
  if (res.code === 200) {
    ElMessage.success('用户状态已更新')
    await loadData()
    return
  }
  ElMessage.error(res.message || '状态更新失败')
}

const resetPassword = async (row) => {
  const res = await userResetPasswordApi(row.userId)
  if (res.code === 200) {
    ElMessage.success(`已重置 ${row.username} 的密码为 123456`)
    return
  }
  ElMessage.error(res.message || '重置密码失败')
}

const cleanLoginLogs = async () => {
  const res = await cleanLoginLogApi()
  if (res.code === 200) {
    ElMessage.success('登录日志已清空')
    await loadData()
    return
  }
  ElMessage.error(res.message || '清空登录日志失败')
}

const cleanOperationLogs = async () => {
  const res = await cleanOperationLogApi()
  if (res.code === 200) {
    ElMessage.success('操作日志已清空')
    await loadData()
    return
  }
  ElMessage.error(res.message || '清空操作日志失败')
}

const openRoleCreateDialog = () => {
  roleEditing.value = false
  roleForm.value = { roleId: null, roleName: '', roleCode: '', dataScope: 1, status: 1 }
  roleDialogVisible.value = true
}

const openRoleEditDialog = (row) => {
  roleEditing.value = true
  roleForm.value = {
    roleId: row.roleId,
    roleName: row.roleName || '',
    roleCode: row.roleCode || '',
    dataScope: Number(row.dataScope || 1),
    status: Number(row.status || 0)
  }
  roleDialogVisible.value = true
}

const submitRole = async () => {
  if (!roleForm.value.roleName.trim() || !roleForm.value.roleCode.trim()) {
    ElMessage.error('请填写角色名称和编码')
    return
  }
  const payload = {
    roleId: roleForm.value.roleId,
    roleName: roleForm.value.roleName.trim(),
    roleCode: roleForm.value.roleCode.trim(),
    dataScope: Number(roleForm.value.dataScope),
    status: Number(roleForm.value.status)
  }
  const res = roleEditing.value ? await roleUpdateApi(payload) : await roleCreateApi(payload)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success(roleEditing.value ? '角色已更新' : '角色已创建')
    roleDialogVisible.value = false
    await loadData()
    return
  }
  ElMessage.error(res.message || '角色保存失败')
}

const toggleRoleStatus = async (row) => {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const res = await roleStatusApi(row.roleId, nextStatus)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success('角色状态已更新')
    await loadData()
    return
  }
  ElMessage.error(res.message || '角色状态更新失败')
}

const deleteRole = async (row) => {
  const res = await roleDeleteApi(row.roleId)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success('角色已删除')
    await loadData()
    return
  }
  ElMessage.error(res.message || '角色删除失败')
}

const openDeptCreateDialog = () => {
  deptEditing.value = false
  deptForm.value = { deptId: null, deptName: '', parentId: 0, orderNum: 0, leader: '', phone: '', email: '', status: 1 }
  deptDialogVisible.value = true
}

const openDeptEditDialog = (row) => {
  deptEditing.value = true
  deptForm.value = {
    deptId: row.deptId,
    deptName: row.deptName || '',
    parentId: Number(row.parentId || 0),
    orderNum: Number(row.orderNum || 0),
    leader: row.leader || '',
    phone: row.phone || '',
    email: row.email || '',
    status: Number(row.status || 0)
  }
  deptDialogVisible.value = true
}

const submitDept = async () => {
  if (!deptForm.value.deptName.trim()) {
    ElMessage.error('请填写部门名称')
    return
  }
  if (deptEditing.value && Number(deptForm.value.parentId) === Number(deptForm.value.deptId)) {
    ElMessage.error('上级部门不能是当前部门')
    return
  }
  const payload = {
    deptId: deptForm.value.deptId,
    deptName: deptForm.value.deptName.trim(),
    parentId: Number(deptForm.value.parentId),
    orderNum: Number(deptForm.value.orderNum),
    leader: deptForm.value.leader?.trim() || null,
    phone: deptForm.value.phone?.trim() || null,
    email: deptForm.value.email?.trim() || null,
    status: Number(deptForm.value.status)
  }
  const res = deptEditing.value ? await deptUpdateApi(payload) : await deptCreateApi(payload)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success(deptEditing.value ? '部门已更新' : '部门已创建')
    deptDialogVisible.value = false
    await loadData()
    return
  }
  ElMessage.error(res.message || '部门保存失败')
}

const toggleDeptStatus = async (row) => {
  const nextStatus = Number(row.status) === 1 ? 0 : 1
  const res = await deptStatusApi(row.deptId, nextStatus)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success('部门状态已更新')
    await loadData()
    return
  }
  ElMessage.error(res.message || '部门状态更新失败')
}

const deleteDept = async (row) => {
  const res = await deptDeleteApi(row.deptId)
  if (res.code === 200 && res.data?.success !== false) {
    ElMessage.success('部门已删除')
    await loadData()
    return
  }
  ElMessage.error(res.message || '部门删除失败')
}

onMounted(loadData)
</script>

<style scoped>
.metric-card {
  min-height: 116px;
}
.metric-label {
  color: #57739f;
  font-size: 14px;
}
.metric-value {
  margin: 10px 0 0;
  font-size: 30px;
  color: #1d4f97;
}
.panel-col {
  display: flex;
}
.panel-card {
  width: 100%;
}
.panel-card :deep(.el-card__body) {
  padding: 0 12px 12px;
}
.table-wrap {
  width: 100%;
}
.card-header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
