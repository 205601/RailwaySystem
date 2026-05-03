<template>
  <div class="page-header">
    <div class="page-title">设备管理</div>
    <el-space>
      <el-tag type="success">设备：{{ equipmentTotal }}</el-tag>
      <el-tag type="warning">备件：{{ spareList.length }}</el-tag>
      <el-tag type="danger">预警：{{ warningList.length }}</el-tag>
    </el-space>
  </div>
  <el-card class="page-card page-section">
    <el-form :inline="true" :model="equipmentQuery">
      <el-form-item label="设备编号"><el-input v-model="equipmentQuery.equipNo" clearable placeholder="模糊查询" /></el-form-item>
      <el-form-item label="设备名称"><el-input v-model="equipmentQuery.name" clearable placeholder="模糊查询" /></el-form-item>
      <el-form-item label="设备类型"><el-input v-model="equipmentQuery.type" clearable placeholder="模糊查询" /></el-form-item>
      <el-form-item label="状态">
        <el-select v-model="equipmentQuery.status" clearable style="width: 140px">
          <el-option :value="1" label="正常" />
          <el-option :value="2" label="故障" />
          <el-option :value="3" label="维修中" />
          <el-option :value="4" label="报废" />
        </el-select>
      </el-form-item>
      <el-form-item label="使用部门"><el-input v-model="equipmentQuery.deptId" clearable placeholder="部门ID" /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSearch">查询</el-button>
        <el-button @click="onReset">重置</el-button>
        <el-button type="success" @click="openAddDialog">新增设备</el-button>
      </el-form-item>
    </el-form>
  </el-card>
  <el-row :gutter="16" class="grid-gap">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <strong>设备台账</strong>
        </template>
        <el-table :data="equipmentList" border stripe class="table-wrap" height="320">
          <el-table-column prop="equipNo" label="设备编号" />
          <el-table-column prop="name" label="设备名称" show-overflow-tooltip />
          <el-table-column prop="type" label="类型" width="110" />
          <el-table-column prop="model" label="型号" width="110" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'danger' : row.status === 3 ? 'warning' : 'info'">
                {{ statusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态变更" width="170">
            <template #default="{ row }">
              <el-select :model-value="row.status" size="small" style="width: 140px" @change="(value) => changeEquipmentStatus(row, value)">
                <el-option :value="1" label="正常" />
                <el-option :value="2" label="故障" />
                <el-option :value="3" label="维修中" />
                <el-option :value="4" label="报废" />
              </el-select>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          class="page-bar"
          background
          layout="total, prev, pager, next, sizes"
          :current-page="equipmentPage.pageNum"
          :page-size="equipmentPage.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="equipmentTotal"
          @current-change="onPageChange"
          @size-change="onSizeChange"
        />
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <div class="card-header-actions">
            <strong>备件库存</strong>
            <el-button type="primary" size="small" @click="openIoDialog">出入库</el-button>
          </div>
        </template>
        <el-table :data="spareList" border stripe class="table-wrap" height="320">
          <el-table-column prop="partNo" label="备件编号" />
          <el-table-column prop="name" label="名称" show-overflow-tooltip />
          <el-table-column prop="model" label="型号" width="110" />
          <el-table-column prop="stock" label="库存" width="90" />
          <el-table-column prop="warningThreshold" label="预警值" width="90" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-row :gutter="16" class="grid-gap page-section">
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <strong>库存预警列表</strong>
        </template>
        <el-table :data="warningList" border stripe class="table-wrap" height="320">
          <el-table-column prop="partNo" label="备件编号" />
          <el-table-column prop="name" label="名称" show-overflow-tooltip />
          <el-table-column prop="stock" label="库存" width="90" />
          <el-table-column prop="warningThreshold" label="阈值" width="90" />
        </el-table>
      </el-card>
    </el-col>
    <el-col :span="12" class="panel-col">
      <el-card class="page-card panel-card">
        <template #header>
          <strong>出入库流水</strong>
        </template>
        <el-table :data="ioList" border stripe class="table-wrap" height="320">
          <el-table-column prop="ioId" label="流水ID" width="90" />
          <el-table-column prop="partName" label="备件名称" width="130" show-overflow-tooltip />
          <el-table-column prop="ioType" label="类型" width="80">
            <template #default="{ row }">
              <el-tag :type="row.ioType === 1 ? 'success' : 'warning'">{{ row.ioType === 1 ? '入库' : '出库' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="bizNo" label="业务单号" />
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button text type="danger" @click="cancelIo(row)">冲销</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>
  </el-row>
  <el-dialog v-model="ioDialogVisible" title="备件出入库" width="420px">
    <el-form :model="ioForm" label-width="90px">
      <el-form-item label="备件">
        <el-select v-model="ioForm.partId" style="width: 100%" placeholder="请选择备件">
          <el-option
            v-for="part in spareList"
            :key="part.partId"
            :label="`${part.partNo}｜${part.name}（库存:${part.stock}）`"
            :value="part.partId"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="ioForm.ioType" style="width: 100%">
          <el-option :value="1" label="入库" />
          <el-option :value="2" label="出库" />
        </el-select>
      </el-form-item>
      <el-form-item label="数量">
        <el-input-number v-model="ioForm.quantity" :min="1" :max="9999" style="width: 100%" />
      </el-form-item>
      <el-form-item label="业务单号">
        <el-input v-model="ioForm.bizNo" placeholder="不填则自动生成" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="ioDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitIo">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="addDialogVisible" title="新增设备" width="560px">
    <el-form :model="addForm" label-width="96px">
      <el-form-item label="设备编号"><el-input v-model="addForm.equipNo" /></el-form-item>
      <el-form-item label="设备名称"><el-input v-model="addForm.name" /></el-form-item>
      <el-form-item label="设备类型"><el-input v-model="addForm.type" /></el-form-item>
      <el-form-item label="设备型号"><el-input v-model="addForm.model" /></el-form-item>
      <el-form-item label="厂家"><el-input v-model="addForm.manufacturer" /></el-form-item>
      <el-form-item label="使用部门"><el-input v-model="addForm.deptId" /></el-form-item>
      <el-form-item label="位置"><el-input v-model="addForm.location" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="addDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAdd">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { equipmentAddApi, equipmentListApi, equipmentPageApi, equipmentStatusApi, spareIoApi, spareIoCancelApi, spareIoListApi, spareListApi, spareWarningListApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const equipmentList = ref([])
const equipmentTotal = ref(0)
const equipmentPage = ref({ pageNum: 1, pageSize: 10 })
const equipmentQuery = ref({ equipNo: '', name: '', type: '', status: null, deptId: '' })
const spareList = ref([])
const warningList = ref([])
const ioList = ref([])
const ioDialogVisible = ref(false)
const addDialogVisible = ref(false)
const addForm = ref({ equipNo: '', name: '', type: '', model: '', manufacturer: '', deptId: '', location: '' })
const ioForm = ref({ partId: null, ioType: 1, quantity: 1, operatorId: null, bizNo: '' })
const emptyWarned = ref(false)

const getOperatorId = () => {
  const currentUserId = Number(userStore.userInfo?.userId)
  return Number.isFinite(currentUserId) && currentUserId > 0 ? currentUserId : 1
}
const pickValue = (item, keys, fallback = null) => {
  for (const key of keys) {
    if (item?.[key] !== undefined && item?.[key] !== null && item?.[key] !== '') {
      return item[key]
    }
  }
  return fallback
}
const resolvePartName = (partId) => {
  if (!partId) return '-'
  const match = spareList.value.find((item) => Number(item.partId) === Number(partId))
  return match?.name || '-'
}
const normalizeIoList = (rows) =>
  (rows || []).map((item) => {
    const partId = pickValue(item, ['partId', 'part_id', 'partid'], null)
    return {
      ...item,
      ioId: pickValue(item, ['ioId', 'io_id', 'ioid'], item.ioId),
      partId,
      partName: pickValue(item, ['partName', 'part_name', 'partname'], resolvePartName(partId)),
      ioType: Number(pickValue(item, ['ioType', 'io_type', 'iotype'], item.ioType)),
      quantity: Number(pickValue(item, ['quantity'], item.quantity) || 0),
      bizNo: pickValue(item, ['bizNo', 'biz_no', 'bizno'], item.bizNo)
    }
  })

const applyLocalQueryAndPage = (list) => {
  const equipNo = equipmentQuery.value.equipNo?.trim()
  const name = equipmentQuery.value.name?.trim()
  const type = equipmentQuery.value.type?.trim()
  const status = equipmentQuery.value.status
  const deptId = equipmentQuery.value.deptId?.trim()
  const filtered = (list || []).filter((item) => {
    if (equipNo && !String(item.equipNo || '').includes(equipNo)) return false
    if (name && !String(item.name || '').includes(name)) return false
    if (type && !String(item.type || '').includes(type)) return false
    if (status !== null && status !== undefined && Number(item.status) !== Number(status)) return false
    if (deptId && Number(item.deptId) !== Number(deptId)) return false
    return true
  })
  equipmentTotal.value = filtered.length
  const start = (equipmentPage.value.pageNum - 1) * equipmentPage.value.pageSize
  const end = start + equipmentPage.value.pageSize
  equipmentList.value = filtered.slice(start, end)
}

const loadEquipmentPage = async () => {
  const params = {
    pageNum: equipmentPage.value.pageNum,
    pageSize: equipmentPage.value.pageSize,
    equipNo: equipmentQuery.value.equipNo?.trim() || undefined,
    name: equipmentQuery.value.name?.trim() || undefined,
    type: equipmentQuery.value.type?.trim() || undefined,
    status: equipmentQuery.value.status ?? undefined,
    deptId: equipmentQuery.value.deptId ? Number(equipmentQuery.value.deptId) : undefined
  }
  try {
    const res = await equipmentPageApi(params)
    equipmentList.value = res.data?.rows || []
    equipmentTotal.value = Number(res.data?.total || 0)
  } catch (error) {
    const fallbackRes = await equipmentListApi()
    applyLocalQueryAndPage(fallbackRes.data || [])
  }
}

const loadData = async () => {
  loadEquipmentPage().catch(() => {
    ElMessage.error('设备数据加载失败')
  })
  spareListApi()
    .then((res) => {
      spareList.value = res.data || []
      ioList.value = normalizeIoList(ioList.value)
      if (spareList.value.length === 0 && !emptyWarned.value) {
        ElMessage.warning('备件表暂无数据，请先导入 sql/railway_data.sql 或 railway_schema.sql')
        emptyWarned.value = true
      }
    })
    .catch(() => {
      spareList.value = []
      ElMessage.error('备件数据加载失败，请检查后端服务和数据库')
    })
  spareWarningListApi()
    .then((res) => {
      warningList.value = res.data || []
    })
    .catch(() => {
      warningList.value = []
    })
  spareIoListApi()
    .then((res) => {
      ioList.value = normalizeIoList(res.data || [])
    })
    .catch(() => {
      ioList.value = []
    })
}

const loadSpareListOnly = async () => {
  const res = await spareListApi()
  spareList.value = res.data || []
}

const statusLabel = (status) => {
  if (Number(status) === 1) return '正常'
  if (Number(status) === 2) return '故障'
  if (Number(status) === 3) return '维修中'
  if (Number(status) === 4) return '报废'
  return '未知'
}

const onSearch = async () => {
  equipmentPage.value.pageNum = 1
  await loadEquipmentPage()
}

const onReset = async () => {
  equipmentQuery.value = { equipNo: '', name: '', type: '', status: null, deptId: '' }
  equipmentPage.value.pageNum = 1
  equipmentPage.value.pageSize = 10
  await loadEquipmentPage()
}

const onPageChange = async (pageNum) => {
  equipmentPage.value.pageNum = pageNum
  await loadEquipmentPage()
}

const onSizeChange = async (pageSize) => {
  equipmentPage.value.pageSize = pageSize
  equipmentPage.value.pageNum = 1
  await loadEquipmentPage()
}

const openAddDialog = () => {
  addForm.value = { equipNo: '', name: '', type: '', model: '', manufacturer: '', deptId: '', location: '' }
  addDialogVisible.value = true
}

const submitAdd = async () => {
  if (!addForm.value.equipNo?.trim() || !addForm.value.name?.trim()) {
    ElMessage.error('设备编号和名称不能为空')
    return
  }
  const payload = {
    equipNo: addForm.value.equipNo.trim(),
    name: addForm.value.name.trim(),
    type: addForm.value.type?.trim() || null,
    model: addForm.value.model?.trim() || null,
    manufacturer: addForm.value.manufacturer?.trim() || null,
    deptId: addForm.value.deptId ? Number(addForm.value.deptId) : null,
    location: addForm.value.location?.trim() || null,
    status: 1
  }
  try {
    const res = await equipmentAddApi(payload)
    if (res.code === 200) {
      ElMessage.success('设备新增成功')
      addDialogVisible.value = false
      await loadEquipmentPage()
      return
    }
    ElMessage.error(res.message || '设备新增失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '设备新增失败，请检查后端服务')
  }
}

const changeEquipmentStatus = async (row, status) => {
  if (Number(row.status) === Number(status)) {
    return
  }
  try {
    const res = await equipmentStatusApi(row.equipId, Number(status))
    if (res.code === 200) {
      ElMessage.success(`设备状态已更新为${statusLabel(status)}`)
      await loadEquipmentPage()
      return
    }
    ElMessage.error(res.message || '状态更新失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '状态更新失败，请检查后端服务')
  }
}

const openIoDialog = async () => {
  if (spareList.value.length === 0) {
    await loadSpareListOnly()
  }
  if (spareList.value.length === 0) {
    ElMessage.warning('暂无可操作备件，请先检查备件数据')
    return
  }
  if (!ioForm.value.partId && spareList.value.length > 0) {
    ioForm.value.partId = spareList.value[0].partId
  }
  ioForm.value.operatorId = getOperatorId()
  ioForm.value.quantity = 1
  ioForm.value.ioType = 1
  ioForm.value.bizNo = ''
  ioDialogVisible.value = true
}

const submitIo = async () => {
  if (!ioForm.value.partId) {
    ElMessage.error('请选择备件')
    return
  }
  if (!ioForm.value.quantity || Number(ioForm.value.quantity) <= 0) {
    ElMessage.error('数量必须大于0')
    return
  }
  const payload = {
    partId: Number(ioForm.value.partId),
    ioType: Number(ioForm.value.ioType),
    quantity: Number(ioForm.value.quantity),
    operatorId: Number(ioForm.value.operatorId || getOperatorId()),
    bizNo: ioForm.value.bizNo?.trim() || null
  }
  try {
    const res = await spareIoApi(payload)
    if (res.code === 200 && res.data?.success) {
      ElMessage.success('库存已更新')
      ioDialogVisible.value = false
      await loadData()
      return
    }
    ElMessage.error(res.message || '库存更新失败，请检查库存或参数')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '出入库请求失败，请检查后端服务')
  }
}

const cancelIo = async (row) => {
  try {
    const res = await spareIoCancelApi(row.ioId, { operatorId: getOperatorId() })
    if (res.code === 200 && res.data) {
      ElMessage.success('冲销成功')
      await loadData()
      return
    }
    ElMessage.error(res.message || '冲销失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '冲销请求失败，请检查后端服务')
  }
}

onMounted(loadData)
</script>

<style scoped>
.card-header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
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
.page-bar {
  margin-top: 10px;
  justify-content: flex-end;
}
</style>
