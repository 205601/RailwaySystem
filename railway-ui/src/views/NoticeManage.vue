<template>
  <div class="page-header">
    <div class="page-title">通知公告</div>
    <el-space>
      <el-tag type="primary">总数：{{ noticeList.length }}</el-tag>
      <el-tag type="success">已发布：{{ publishedCount }}</el-tag>
      <el-tag type="warning">草稿：{{ draftCount }}</el-tag>
    </el-space>
  </div>
  <el-card class="page-card page-section">
    <div class="action-row">
      <el-space>
        <el-select v-model="statusFilter" clearable placeholder="状态筛选" style="width: 140px">
          <el-option :value="1" label="草稿" />
          <el-option :value="2" label="已发布" />
          <el-option :value="3" label="已下线" />
        </el-select>
        <el-button type="primary" @click="loadNotices">查询</el-button>
        <el-button @click="resetFilter">重置</el-button>
      </el-space>
      <el-space>
        <el-button type="success" @click="openCreateDialog">新增公告</el-button>
        <el-button @click="loadNotices">刷新</el-button>
      </el-space>
    </div>
  </el-card>
  <el-card class="page-card">
    <el-table :data="noticeList" border stripe class="table-wrap" height="520">
      <el-table-column prop="noticeId" label="ID" width="90" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="level" label="级别" width="90">
        <template #default="{ row }">
          <el-tag :type="row.level === 1 ? 'danger' : row.level === 2 ? 'warning' : 'info'">{{ levelText(row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishScope" label="发布范围" width="120" />
      <el-table-column prop="publisherName" label="发布人" width="120" />
      <el-table-column prop="publishTime" label="发布时间" width="180" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-space>
            <el-button link type="success" :disabled="Number(row.status) === 2" @click="changeStatus(row, 2)">发布</el-button>
            <el-button link type="warning" :disabled="Number(row.status) === 1" @click="changeStatus(row, 1)">转草稿</el-button>
            <el-button link type="info" :disabled="Number(row.status) === 3" @click="changeStatus(row, 3)">下线</el-button>
            <el-button link type="danger" @click="removeNotice(row)">删除</el-button>
          </el-space>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="createDialogVisible" title="新增公告" width="620px">
    <el-form :model="noticeForm" label-width="92px">
      <el-form-item label="公告标题">
        <el-input v-model="noticeForm.title" maxlength="200" show-word-limit />
      </el-form-item>
      <el-form-item label="公告级别">
        <el-select v-model="noticeForm.level" style="width: 100%">
          <el-option :value="1" label="紧急" />
          <el-option :value="2" label="重要" />
          <el-option :value="3" label="普通" />
        </el-select>
      </el-form-item>
      <el-form-item label="发布范围">
        <el-select v-model="noticeForm.publishScope" style="width: 100%">
          <el-option value="全员" label="全员" />
          <el-option value="调度中心" label="调度中心" />
          <el-option value="检修部门" label="检修部门" />
          <el-option value="安全部门" label="安全部门" />
        </el-select>
      </el-form-item>
      <el-form-item label="保存状态">
        <el-radio-group v-model="noticeForm.status">
          <el-radio :label="1">草稿</el-radio>
          <el-radio :label="2">直接发布</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="公告内容">
        <el-input v-model="noticeForm.content" type="textarea" :rows="6" maxlength="4000" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitNotice">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { noticeCreateApi, noticeDeleteApi, noticeListApi, noticeStatusApi } from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const noticeList = ref([])
const statusFilter = ref(null)
const createDialogVisible = ref(false)
const noticeForm = ref({ title: '', content: '', level: 2, publishScope: '全员', status: 2 })

const publishedCount = computed(() => noticeList.value.filter((item) => Number(item.status) === 2).length)
const draftCount = computed(() => noticeList.value.filter((item) => Number(item.status) === 1).length)

const loadNotices = async () => {
  const res = await noticeListApi({ status: statusFilter.value ?? undefined })
  noticeList.value = res.data || []
}

const resetFilter = async () => {
  statusFilter.value = null
  await loadNotices()
}

const openCreateDialog = () => {
  noticeForm.value = { title: '', content: '', level: 2, publishScope: '全员', status: 2 }
  createDialogVisible.value = true
}

const submitNotice = async () => {
  if (!noticeForm.value.title?.trim() || !noticeForm.value.content?.trim()) {
    ElMessage.error('公告标题和内容不能为空')
    return
  }
  const payload = {
    title: noticeForm.value.title.trim(),
    content: noticeForm.value.content.trim(),
    level: Number(noticeForm.value.level),
    publishScope: noticeForm.value.publishScope,
    status: Number(noticeForm.value.status),
    publisherId: Number(userStore.userInfo?.userId || 1),
    operatorName: userStore.userInfo?.username || 'admin'
  }
  const res = await noticeCreateApi(payload)
  if (res.code === 200) {
    ElMessage.success('公告已保存')
    createDialogVisible.value = false
    await loadNotices()
  }
}

const changeStatus = async (row, status) => {
  const res = await noticeStatusApi(row.noticeId, status, { operatorName: userStore.userInfo?.username || 'admin' })
  if (res.code === 200) {
    ElMessage.success('状态更新成功')
    await loadNotices()
  }
}

const removeNotice = async (row) => {
  await ElMessageBox.confirm(`确认删除公告【${row.title}】吗？`, '删除确认', { type: 'warning' })
  const res = await noticeDeleteApi(row.noticeId)
  if (res.code === 200) {
    ElMessage.success('删除成功')
    await loadNotices()
  }
}

const statusText = (status) => {
  if (Number(status) === 1) return '草稿'
  if (Number(status) === 2) return '已发布'
  if (Number(status) === 3) return '已下线'
  return '未知'
}

const statusTag = (status) => {
  if (Number(status) === 1) return 'info'
  if (Number(status) === 2) return 'success'
  if (Number(status) === 3) return 'warning'
  return 'info'
}

const levelText = (level) => {
  if (Number(level) === 1) return '紧急'
  if (Number(level) === 2) return '重要'
  return '普通'
}

onMounted(async () => {
  try {
    await loadNotices()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '公告数据加载失败')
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
