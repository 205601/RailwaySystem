<template>
  <div class="page-header">
    <div class="page-title">隐患、巡检与培训</div>
    <el-space>
      <el-tag type="warning">隐患：{{ dangerList.length }}</el-tag>
      <el-tag type="primary">巡检任务：{{ inspectionTaskList.length }}</el-tag>
      <el-tag type="success">培训：{{ trainingPlanList.length }}</el-tag>
    </el-space>
  </div>
  <el-tabs v-model="activeTab" class="page-card page-section tab-shell">
    <el-tab-pane label="隐患管理" name="danger">
      <div class="tab-action-row">
        <el-button type="primary" @click="openCreateDialog">新增隐患</el-button>
        <el-button type="warning" plain @click="escalateOverdueDangers">执行逾期升级</el-button>
      </div>
      <el-row :gutter="16" class="grid-gap">
        <el-col :span="6">
          <el-card class="page-card metric-card">
            <div class="metric-label">高风险</div>
            <div class="metric-value">{{ dangerDashboard.highRiskCount ?? dangerLevelCount.danger }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="page-card metric-card">
            <div class="metric-label">处理中</div>
            <div class="metric-value">{{ dangerDashboard.processingCount ?? dangerStatusCount.processing }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="page-card metric-card">
            <div class="metric-label">逾期隐患</div>
            <div class="metric-value">{{ dangerDashboard.overdueCount ?? 0 }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="page-card metric-card">
            <div class="metric-label">闭环率</div>
            <div class="metric-value">{{ closureRateText }}</div>
          </el-card>
        </el-col>
      </el-row>
      <el-card class="page-card page-section">
        <template #header><strong>隐患列表</strong></template>
        <el-table :data="dangerList" border stripe class="table-wrap" height="420">
          <el-table-column prop="dangerNo" label="隐患编号" />
          <el-table-column prop="location" label="位置" show-overflow-tooltip />
          <el-table-column prop="level" label="等级" width="90">
            <template #default="{ row }">
              <el-tag :type="row.level === 1 ? 'danger' : row.level === 2 ? 'warning' : 'info'">
                {{ row.level === 1 ? '一级' : row.level === 2 ? '二级' : '三级' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="dangerStatusTag(row.status)">{{ dangerStatusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="deadline" label="整改时限" width="190">
            <template #default="{ row }">
              <el-space>
                <span>{{ row.deadline || '-' }}</span>
                <el-tag v-if="isDangerOverdue(row)" type="danger">已逾期</el-tag>
              </el-space>
            </template>
          </el-table-column>
          <el-table-column label="处置" width="360">
            <template #default="{ row }">
              <el-space>
                <el-button link type="warning" :disabled="normalizeDangerStatus(row.status) !== 1" @click="assignDanger(row)">指派</el-button>
                <el-button link type="info" :disabled="!canUpdateDeadline(row)" @click="openDeadlineDialog(row)">改期</el-button>
                <el-button link type="primary" :disabled="!canFeedbackDanger(row)" @click="feedbackDanger(row)">反馈</el-button>
                <el-button link type="success" :disabled="normalizeDangerStatus(row.status) !== 3" @click="acceptDanger(row, true)">验收通过</el-button>
                <el-button link type="danger" :disabled="normalizeDangerStatus(row.status) !== 3" @click="acceptDanger(row, false)">验收退回</el-button>
              </el-space>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-tab-pane>
    <el-tab-pane label="巡检记录" name="inspection">
      <div class="tab-action-row">
        <el-button type="primary" @click="openInspectionPlanDialog">新增巡检计划</el-button>
        <el-button type="success" @click="generateInspectionTasks">生成今日任务</el-button>
      </div>
      <el-row :gutter="16" class="grid-gap">
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><strong>巡检计划</strong></template>
            <el-table :data="inspectionPlanList" border stripe class="table-wrap" height="300">
              <el-table-column prop="planId" label="ID" width="80" />
              <el-table-column prop="planName" label="计划名称" />
              <el-table-column prop="route" label="路线" show-overflow-tooltip />
              <el-table-column prop="cycleType" label="周期" width="100">
                <template #default="{ row }">
                  {{ row.cycleType === 1 ? '日' : row.cycleType === 2 ? '周' : '月' }} / {{ row.cycleValue }}
                </template>
              </el-table-column>
              <el-table-column prop="itemCount" label="检查项" width="90" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><strong>待执行任务</strong></template>
            <el-table :data="inspectionTaskList" border stripe class="table-wrap" height="300">
              <el-table-column prop="taskNo" label="任务编号" />
              <el-table-column prop="planName" label="计划" />
              <el-table-column prop="taskDate" label="日期" width="120" />
              <el-table-column prop="status" label="状态" width="90">
                <template #default="{ row }">
                  <el-tag :type="Number(row.status) === 3 ? 'success' : 'warning'">{{ Number(row.status) === 3 ? '已完成' : '待执行' }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="90">
                <template #default="{ row }">
                  <el-button link type="primary" :disabled="Number(row.status) === 3 || !row.canExecute" @click="openSubmitTaskDialog(row)">填报</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
      <el-card class="page-card page-section">
        <template #header>
          <div class="card-header-actions">
            <strong>巡检历史</strong>
            <el-space>
              <el-input v-model="historyQuery.equipId" style="width: 140px" placeholder="设备ID" />
              <el-date-picker v-model="historyQuery.startDate" type="date" value-format="YYYY-MM-DD" placeholder="开始日期" />
              <el-date-picker v-model="historyQuery.endDate" type="date" value-format="YYYY-MM-DD" placeholder="结束日期" />
              <el-button type="primary" @click="loadInspectionHistory">查询</el-button>
            </el-space>
          </div>
        </template>
        <el-table :data="inspectionHistoryList" border stripe class="table-wrap" height="280">
          <el-table-column prop="taskNo" label="任务编号" width="160" />
          <el-table-column prop="equipName" label="设备" width="150" />
          <el-table-column prop="checkItem" label="检查项" />
          <el-table-column prop="result" label="结果" width="90">
            <template #default="{ row }">
              <el-tag :type="Number(row.result) === 1 ? 'success' : 'danger'">{{ Number(row.result) === 1 ? '正常' : '异常' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="abnormalDesc" label="异常描述" show-overflow-tooltip />
          <el-table-column prop="dangerId" label="隐患ID" width="100" />
        </el-table>
      </el-card>
    </el-tab-pane>
    <el-tab-pane label="培训管理" name="training">
      <div class="tab-action-row">
        <el-button type="primary" @click="openPlanDialog">新增培训计划</el-button>
      </div>
      <el-row :gutter="16" class="grid-gap">
        <el-col :span="8">
          <el-card class="page-card metric-card">
            <div class="metric-label">培训计划</div>
            <div class="metric-value">{{ trainingPlanList.length }}</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="page-card metric-card">
            <div class="metric-label">签到人数</div>
            <div class="metric-value">{{ trainingSigninList.length }}</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="page-card metric-card">
            <div class="metric-label">成绩记录</div>
            <div class="metric-value">{{ trainingScoreList.length }}</div>
          </el-card>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="grid-gap page-section">
        <el-col :span="24">
          <el-card class="page-card">
            <template #header><strong>培训计划</strong></template>
            <el-table :data="trainingPlanList" border stripe class="table-wrap" height="320">
              <el-table-column prop="planId" label="计划ID" width="90" />
              <el-table-column prop="topic" label="培训主题" show-overflow-tooltip />
              <el-table-column prop="trainingTime" label="培训时间" width="170" />
              <el-table-column prop="location" label="地点" show-overflow-tooltip />
              <el-table-column prop="lecturer" label="讲师" width="120" />
              <el-table-column prop="signinCount" label="签到" width="70" />
              <el-table-column prop="scoreCount" label="成绩" width="70" />
              <el-table-column prop="avgScore" label="均分" width="80" />
              <el-table-column label="操作" width="220">
                <template #default="{ row }">
                  <el-space>
                    <el-button link type="primary" @click="openSigninDialog(row)">签到</el-button>
                    <el-button link type="success" @click="openScoreDialog(row)">录分</el-button>
                    <el-button link @click="openTrainingRecords(row)">查看记录</el-button>
                  </el-space>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="grid-gap page-section">
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><strong>签到记录（计划 {{ selectedPlanId || '-' }}）</strong></template>
            <el-table :data="trainingSigninList" border stripe class="table-wrap" height="260">
              <el-table-column prop="signinId" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="nickname" label="昵称" />
              <el-table-column prop="signinTime" label="签到时间" />
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><strong>成绩记录（计划 {{ selectedPlanId || '-' }}）</strong></template>
            <el-table :data="trainingScoreList" border stripe class="table-wrap" height="260">
              <el-table-column prop="scoreId" label="ID" width="80" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="score" label="分数" width="90" />
              <el-table-column prop="qualified" label="是否合格" width="100">
                <template #default="{ row }">
                  <el-tag :type="Number(row.qualified) === 1 ? 'success' : 'danger'">{{ Number(row.qualified) === 1 ? '合格' : '不合格' }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </el-tab-pane>
  </el-tabs>
  <el-dialog v-model="createDialogVisible" title="新增隐患" width="560px">
    <el-form :model="createForm" label-width="92px">
      <el-form-item label="隐患位置">
        <el-input v-model="createForm.location" placeholder="请输入隐患位置" />
      </el-form-item>
      <el-form-item label="隐患等级">
        <el-select v-model="createForm.level" style="width: 100%">
          <el-option :value="1" label="一级" />
          <el-option :value="2" label="二级" />
          <el-option :value="3" label="三级" />
        </el-select>
      </el-form-item>
      <el-form-item label="隐患描述">
        <el-input v-model="createForm.description" type="textarea" :rows="4" placeholder="请输入隐患描述" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDanger">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="assignDialogVisible" title="隐患分配" width="520px">
    <el-form :model="assignForm" label-width="98px">
      <el-form-item label="责任部门">
        <el-select v-model="assignForm.dutyDeptId" style="width: 100%" placeholder="请选择责任部门">
          <el-option v-for="dept in deptOptions" :key="dept.deptId" :value="dept.deptId" :label="dept.deptName" />
        </el-select>
      </el-form-item>
      <el-form-item label="责任人">
        <el-select v-model="assignForm.dutyPersonId" style="width: 100%" placeholder="请选择责任人">
          <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="`${user.username}（${user.nickname || '无昵称'}）`" />
        </el-select>
      </el-form-item>
      <el-form-item label="整改时限">
        <el-date-picker v-model="assignForm.deadline" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="assignDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAssignDanger">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="feedbackDialogVisible" title="整改反馈" width="560px">
    <el-form :model="feedbackForm" label-width="92px">
      <el-form-item label="整改措施">
        <el-input v-model="feedbackForm.rectifyMeasure" type="textarea" :rows="5" placeholder="请填写整改措施" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="feedbackDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitFeedbackDanger">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="deadlineDialogVisible" title="修改整改时限" width="500px">
    <el-form :model="deadlineForm" label-width="98px">
      <el-form-item label="整改时限">
        <el-date-picker v-model="deadlineForm.deadline" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="deadlineDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDeadlineUpdate">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="acceptDialogVisible" :title="acceptForm.pass ? '验收通过' : '验收退回'" width="560px">
    <el-form :model="acceptForm" label-width="92px">
      <el-form-item label="验收意见">
        <el-input v-model="acceptForm.acceptOpinion" type="textarea" :rows="4" :placeholder="acceptForm.pass ? '请填写通过意见' : '请填写退回原因'" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="acceptDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAcceptDanger">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="planDialogVisible" title="新增培训计划" width="560px">
    <el-form :model="planForm" label-width="92px">
      <el-form-item label="培训主题"><el-input v-model="planForm.topic" placeholder="请输入培训主题" /></el-form-item>
      <el-form-item label="培训时间">
        <el-date-picker v-model="planForm.trainingTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" placeholder="请选择培训时间" />
      </el-form-item>
      <el-form-item label="培训地点"><el-input v-model="planForm.location" placeholder="请输入培训地点" /></el-form-item>
      <el-form-item label="讲师"><el-input v-model="planForm.lecturer" placeholder="请输入讲师姓名" /></el-form-item>
      <el-form-item label="培训内容"><el-input v-model="planForm.content" type="textarea" :rows="4" placeholder="请输入培训内容" /></el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="planDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitPlan">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="signinDialogVisible" title="培训签到" width="420px">
    <el-form :model="signinForm" label-width="90px">
      <el-form-item label="培训计划"><el-input :model-value="selectedPlanId" disabled /></el-form-item>
      <el-form-item label="签到人员">
        <el-select v-model="signinForm.userId" style="width: 100%" placeholder="请选择人员">
          <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="`${user.username}（${user.nickname || '无昵称'}）`" />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="signinDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitSignin">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="scoreDialogVisible" title="培训录分" width="420px">
    <el-form :model="scoreForm" label-width="90px">
      <el-form-item label="培训计划"><el-input :model-value="selectedPlanId" disabled /></el-form-item>
      <el-form-item label="参训人员">
        <el-select v-model="scoreForm.userId" style="width: 100%" placeholder="请选择人员">
          <el-option v-for="user in userOptions" :key="user.userId" :value="user.userId" :label="`${user.username}（${user.nickname || '无昵称'}）`" />
        </el-select>
      </el-form-item>
      <el-form-item label="成绩">
        <el-input-number v-model="scoreForm.score" :min="0" :max="100" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="scoreDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitScore">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="inspectionPlanDialogVisible" title="新增巡检计划" width="700px">
    <el-form :model="inspectionPlanForm" label-width="110px">
      <el-form-item label="计划名称"><el-input v-model="inspectionPlanForm.planName" /></el-form-item>
      <el-form-item label="周期类型">
        <el-select v-model="inspectionPlanForm.cycleType" style="width: 100%">
          <el-option :value="1" label="日" />
          <el-option :value="2" label="周" />
          <el-option :value="3" label="月" />
        </el-select>
      </el-form-item>
      <el-form-item label="周期值"><el-input-number v-model="inspectionPlanForm.cycleValue" :min="1" style="width: 100%" /></el-form-item>
      <el-form-item label="路线"><el-input v-model="inspectionPlanForm.route" /></el-form-item>
      <el-form-item label="执行人ID"><el-input v-model="inspectionPlanForm.executorId" /></el-form-item>
      <el-form-item label="开始日期"><el-date-picker v-model="inspectionPlanForm.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="结束日期"><el-date-picker v-model="inspectionPlanForm.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" /></el-form-item>
      <el-form-item label="检查项">
        <el-space direction="vertical" style="width: 100%">
          <el-row v-for="(item, idx) in inspectionPlanForm.items" :key="idx" :gutter="8">
            <el-col :span="5"><el-input v-model="item.equipId" placeholder="设备ID" /></el-col>
            <el-col :span="7"><el-input v-model="item.checkItem" placeholder="检查项" /></el-col>
            <el-col :span="8"><el-input v-model="item.standard" placeholder="标准" /></el-col>
            <el-col :span="4"><el-button type="danger" plain @click="removeInspectionItem(idx)">删除</el-button></el-col>
          </el-row>
          <el-button @click="addInspectionItem">新增检查项</el-button>
        </el-space>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="inspectionPlanDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitInspectionPlan">提交</el-button>
    </template>
  </el-dialog>
  <el-dialog v-model="submitTaskDialogVisible" title="巡检任务填报" width="800px">
    <el-table :data="taskSubmitItems" border stripe class="table-wrap" max-height="400">
      <el-table-column prop="equipName" label="设备" width="140" />
      <el-table-column prop="checkItem" label="检查项" />
      <el-table-column label="结果" width="120">
        <template #default="{ row }">
          <el-select v-model="row.result" style="width: 100%">
            <el-option :value="1" label="正常" />
            <el-option :value="2" label="异常" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="异常描述" width="180">
        <template #default="{ row }">
          <el-input v-model="row.abnormalDesc" :disabled="Number(row.result) !== 2" />
        </template>
      </el-table-column>
      <el-table-column label="图片地址" width="180">
        <template #default="{ row }">
          <el-input v-model="row.photoUrl" :disabled="Number(row.result) !== 2" />
        </template>
      </el-table-column>
      <el-table-column label="预览" width="110">
        <template #default="{ row }">
          <el-image v-if="row.photoUrl" :src="row.photoUrl" fit="cover" style="width: 60px; height: 60px" :preview-src-list="[row.photoUrl]" />
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="submitTaskDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitInspectionTask">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  deptTreeApi,
  dangerAcceptApi,
  dangerAssignApi,
  dangerDashboardApi,
  dangerDeadlineUpdateApi,
  dangerFeedbackApi,
  dangerListApi,
  dangerOverdueEscalateApi,
  dangerRegisterApi,
  inspectionGenerateApi,
  inspectionHistoryListApi,
  inspectionPlanCreateApi,
  inspectionPlanItemsApi,
  inspectionPlanListApi,
  inspectionTaskListApi,
  inspectionTaskSubmitApi,
  trainingPlanCreateApi,
  trainingPlanListApi,
  trainingScoreApi,
  trainingScoreListApi,
  trainingSigninApi,
  trainingSigninListApi,
  userListApi
} from '../api/modules'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const activeTab = ref('danger')
const dangerList = ref([])
const dangerDashboard = ref({})
const createDialogVisible = ref(false)
const createForm = ref({ location: '', level: 2, description: '' })
const deptOptions = ref([])
const assignDialogVisible = ref(false)
const assignForm = ref({ dangerId: null, dutyDeptId: null, dutyPersonId: null, deadline: '' })
const feedbackDialogVisible = ref(false)
const feedbackForm = ref({ dangerId: null, rectifyMeasure: '' })
const deadlineDialogVisible = ref(false)
const deadlineForm = ref({ dangerId: null, deadline: '' })
const acceptDialogVisible = ref(false)
const acceptForm = ref({ dangerId: null, pass: true, acceptOpinion: '' })
const inspectionPlanList = ref([])
const inspectionTaskList = ref([])
const inspectionHistoryList = ref([])
const historyQuery = ref({ equipId: '', startDate: '', endDate: '' })
const inspectionPlanDialogVisible = ref(false)
const submitTaskDialogVisible = ref(false)
const inspectionPlanForm = ref({ planName: '', cycleType: 1, cycleValue: 1, route: '', executorId: '', startDate: '', endDate: '', items: [{ equipId: '', checkItem: '', standard: '' }] })
const currentSubmitTask = ref(null)
const taskSubmitItems = ref([])
const trainingPlanList = ref([])
const trainingSigninList = ref([])
const trainingScoreList = ref([])
const selectedPlanId = ref(null)
const userOptions = ref([])
const planDialogVisible = ref(false)
const signinDialogVisible = ref(false)
const scoreDialogVisible = ref(false)
const planForm = ref({ topic: '', trainingTime: '', location: '', lecturer: '', content: '' })
const signinForm = ref({ userId: null })
const scoreForm = ref({ userId: null, score: 80 })

const getOperatorId = () => {
  const userId = Number(userStore.userInfo?.userId)
  return Number.isFinite(userId) && userId > 0 ? userId : 1
}
const pickValue = (item, keys, fallback = null) => {
  for (const key of keys) {
    if (item?.[key] !== undefined && item?.[key] !== null && item?.[key] !== '') {
      return item[key]
    }
  }
  return fallback
}
const resolvePlanId = (value) => {
  const planId = Number(value)
  return Number.isFinite(planId) && planId > 0 ? planId : null
}
const normalizeTrainingPlan = (item) => {
  const planId = resolvePlanId(pickValue(item, ['planId', 'plan_id', 'planid']))
  return {
    ...item,
    planId,
    topic: pickValue(item, ['topic'], '-'),
    trainingTime: pickValue(item, ['trainingTime', 'training_time', 'trainingtime'], '-'),
    location: pickValue(item, ['location'], '-'),
    lecturer: pickValue(item, ['lecturer'], '-'),
    signinCount: Number(pickValue(item, ['signinCount', 'signin_count', 'signincount'], 0)),
    scoreCount: Number(pickValue(item, ['scoreCount', 'score_count', 'scorecount'], 0)),
    avgScore: Number(pickValue(item, ['avgScore', 'avg_score', 'avgscore'], 0))
  }
}
const normalizeSigninItem = (item) => ({
  ...item,
  signinId: pickValue(item, ['signinId', 'signin_id', 'signinid'], '-'),
  planId: resolvePlanId(pickValue(item, ['planId', 'plan_id', 'planid'])),
  username: pickValue(item, ['username'], '-'),
  nickname: pickValue(item, ['nickname'], '-'),
  signinTime: pickValue(item, ['signinTime', 'signin_time', 'signintime'], '-')
})
const normalizeScoreItem = (item) => ({
  ...item,
  scoreId: pickValue(item, ['scoreId', 'score_id', 'scoreid'], '-'),
  planId: resolvePlanId(pickValue(item, ['planId', 'plan_id', 'planid'])),
  username: pickValue(item, ['username'], '-'),
  score: Number(pickValue(item, ['score'], 0)),
  qualified: Number(pickValue(item, ['qualified'], 0))
})
const dangerLevelCount = computed(() => ({
  danger: dangerList.value.filter((item) => Number(item.level) === 1).length
}))
const normalizeDangerStatus = (status) => {
  const num = Number(status)
  if (Number.isFinite(num) && num >= 1 && num <= 4) {
    return num
  }
  const text = String(status || '').trim()
  if (text === '待分配') return 1
  if (text === '整改中') return 2
  if (text === '待验收') return 3
  if (text === '已完成') return 4
  return 0
}
const dangerStatusCount = computed(() => ({
  processing: dangerList.value.filter((item) => normalizeDangerStatus(item.status) === 2).length,
  closed: dangerList.value.filter((item) => normalizeDangerStatus(item.status) === 4).length
}))
const closureRateText = computed(() => {
  const value = Number(dangerDashboard.value?.closureRate ?? 0)
  return `${value.toFixed(2)}%`
})
const dangerStatusLabel = (status) => {
  const value = normalizeDangerStatus(status)
  if (value === 1) return '待分配'
  if (value === 2) return '整改中'
  if (value === 3) return '待验收'
  if (value === 4) return '已完成'
  return '未知'
}
const dangerStatusTag = (status) => {
  const value = normalizeDangerStatus(status)
  if (value === 1) return 'warning'
  if (value === 2) return 'primary'
  if (value === 3) return 'success'
  if (value === 4) return 'info'
  return 'info'
}
const canFeedbackDanger = (row) => normalizeDangerStatus(row.status) === 2 && Number(row.dutyPersonId || 0) === getOperatorId()
const canUpdateDeadline = (row) => {
  const status = normalizeDangerStatus(row.status)
  return status === 2 || status === 3
}
const localDateText = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}
const isDangerOverdue = (row) => {
  if (!row?.deadline) {
    return false
  }
  return normalizeDangerStatus(row.status) !== 4 && String(row.deadline) < localDateText()
}
const extractErrorMessage = (error, fallback) => error?.response?.data?.message || error?.message || fallback
const loadDangerData = async () => {
  try {
    const res = await dangerListApi()
    dangerList.value = res.data || []
  } catch (error) {
    dangerList.value = []
    ElMessage.error(extractErrorMessage(error, '隐患数据加载失败'))
  }
}
const loadDangerDashboard = async () => {
  try {
    const res = await dangerDashboardApi()
    dangerDashboard.value = res.data || {}
  } catch (error) {
    dangerDashboard.value = {}
    ElMessage.error(extractErrorMessage(error, '隐患看板加载失败'))
  }
}
const refreshDangerData = async () => {
  await Promise.all([loadDangerData(), loadDangerDashboard()])
}
const loadDeptOptions = async () => {
  try {
    const res = await deptTreeApi()
    const source = res.data || []
    const flat = []
    const walk = (nodes) => {
      for (const node of nodes || []) {
        flat.push({ deptId: node.deptId, deptName: node.deptName, status: Number(node.status) })
        if (Array.isArray(node.children) && node.children.length > 0) {
          walk(node.children)
        }
      }
    }
    walk(source)
    deptOptions.value = flat.filter((item) => item.status === 1)
  } catch (error) {
    deptOptions.value = []
    ElMessage.error(extractErrorMessage(error, '部门数据加载失败'))
  }
}
const loadTrainingPlans = async () => {
  try {
    const res = await trainingPlanListApi()
    trainingPlanList.value = (res.data || []).map(normalizeTrainingPlan)
  } catch (error) {
    trainingPlanList.value = []
    ElMessage.error(extractErrorMessage(error, '培训计划加载失败'))
  }
}
const loadTrainingRecords = async (planId) => {
  const normalizedPlanId = resolvePlanId(planId)
  if (!normalizedPlanId) {
    trainingSigninList.value = []
    trainingScoreList.value = []
    selectedPlanId.value = null
    ElMessage.warning('当前培训计划无效')
    return
  }
  try {
    selectedPlanId.value = normalizedPlanId
    const [signinRes, scoreRes] = await Promise.all([trainingSigninListApi(normalizedPlanId), trainingScoreListApi(normalizedPlanId)])
    trainingSigninList.value = (signinRes.data || []).map(normalizeSigninItem)
    trainingScoreList.value = (scoreRes.data || []).map(normalizeScoreItem)
  } catch (error) {
    trainingSigninList.value = []
    trainingScoreList.value = []
    ElMessage.error(extractErrorMessage(error, '培训记录加载失败'))
  }
}
const openTrainingRecords = async (row) => {
  await loadTrainingRecords(pickValue(row, ['planId', 'plan_id', 'planid']))
}
const loadUserOptions = async () => {
  try {
    const res = await userListApi()
    userOptions.value = (res.data || []).filter((item) => Number(item.status) === 1)
  } catch (error) {
    userOptions.value = []
    ElMessage.error(extractErrorMessage(error, '用户数据加载失败'))
  }
}
const loadInspectionPlans = async () => {
  try {
    const res = await inspectionPlanListApi()
    inspectionPlanList.value = res.data || []
  } catch (error) {
    inspectionPlanList.value = []
    ElMessage.error(extractErrorMessage(error, '巡检计划加载失败'))
  }
}
const loadInspectionTasks = async () => {
  try {
    const res = await inspectionTaskListApi()
    inspectionTaskList.value = (res.data || []).filter((item) => Number(item.status) !== 3)
  } catch (error) {
    inspectionTaskList.value = []
    ElMessage.error(extractErrorMessage(error, '巡检任务加载失败'))
  }
}
const loadInspectionHistory = async () => {
  try {
    const res = await inspectionHistoryListApi({
      equipId: historyQuery.value.equipId ? Number(historyQuery.value.equipId) : undefined,
      startDate: historyQuery.value.startDate || undefined,
      endDate: historyQuery.value.endDate || undefined
    })
    inspectionHistoryList.value = res.data || []
  } catch (error) {
    inspectionHistoryList.value = []
    ElMessage.error(extractErrorMessage(error, '巡检历史加载失败'))
  }
}

const openCreateDialog = () => {
  createForm.value = { location: '', level: 2, description: '' }
  createDialogVisible.value = true
}
const submitDanger = async () => {
  if (!createForm.value.location || !createForm.value.description) {
    ElMessage.error('请填写位置和描述')
    return
  }
  try {
    const res = await dangerRegisterApi({
      location: createForm.value.location.trim(),
      description: createForm.value.description.trim(),
      level: Number(createForm.value.level),
      sourceType: 1,
      finderId: getOperatorId()
    })
    if (res.code === 200) {
      ElMessage.success('隐患已登记')
      createDialogVisible.value = false
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '隐患登记失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '隐患登记失败，请检查后端服务'))
  }
}
const assignDanger = (row) => {
  const deadline = new Date()
  deadline.setDate(deadline.getDate() + 7)
  assignForm.value = {
    dangerId: row.dangerId,
    dutyDeptId: Number(row.dutyDeptId) || Number(userStore.userInfo?.deptId) || null,
    dutyPersonId: Number(row.dutyPersonId) || null,
    deadline: row.deadline || deadline.toISOString().slice(0, 10)
  }
  assignDialogVisible.value = true
}
const submitAssignDanger = async () => {
  if (!assignForm.value.dangerId || !assignForm.value.dutyDeptId || !assignForm.value.dutyPersonId || !assignForm.value.deadline) {
    ElMessage.error('请完整填写责任部门、责任人和整改时限')
    return
  }
  try {
    const res = await dangerAssignApi(assignForm.value.dangerId, {
      dutyDeptId: Number(assignForm.value.dutyDeptId),
      dutyPersonId: Number(assignForm.value.dutyPersonId),
      deadline: assignForm.value.deadline,
      operatorId: getOperatorId()
    })
    if (res.code === 200) {
      ElMessage.success('隐患已指派并进入整改中')
      assignDialogVisible.value = false
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '指派失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '指派失败，请检查后端服务')
  }
}
const feedbackDanger = (row) => {
  feedbackForm.value = { dangerId: row.dangerId, rectifyMeasure: row.rectifyMeasure || '' }
  feedbackDialogVisible.value = true
}
const openDeadlineDialog = (row) => {
  const deadline = new Date()
  deadline.setDate(deadline.getDate() + 7)
  deadlineForm.value = {
    dangerId: row.dangerId,
    deadline: row.deadline || deadline.toISOString().slice(0, 10)
  }
  deadlineDialogVisible.value = true
}
const submitDeadlineUpdate = async () => {
  if (!deadlineForm.value.dangerId || !deadlineForm.value.deadline) {
    ElMessage.error('请填写整改时限')
    return
  }
  try {
    const res = await dangerDeadlineUpdateApi(deadlineForm.value.dangerId, {
      deadline: deadlineForm.value.deadline,
      operatorId: getOperatorId()
    })
    if (res.code === 200) {
      ElMessage.success('整改时限已更新')
      deadlineDialogVisible.value = false
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '整改时限更新失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '整改时限更新失败，请检查后端服务'))
  }
}
const submitFeedbackDanger = async () => {
  if (!feedbackForm.value.dangerId || !feedbackForm.value.rectifyMeasure?.trim()) {
    ElMessage.error('请填写整改措施')
    return
  }
  try {
    const res = await dangerFeedbackApi(feedbackForm.value.dangerId, { rectifyMeasure: feedbackForm.value.rectifyMeasure.trim(), operatorId: getOperatorId() })
    if (res.code === 200) {
      ElMessage.success('整改反馈已提交，状态已变为待验收')
      feedbackDialogVisible.value = false
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '反馈失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '反馈失败，请检查后端服务')
  }
}
const acceptDanger = (row, pass) => {
  acceptForm.value = {
    dangerId: row.dangerId,
    row,
    pass,
    acceptOpinion: pass ? '验收通过' : '验收不通过，退回整改'
  }
  acceptDialogVisible.value = true
}
const submitAcceptDanger = async () => {
  if (!acceptForm.value.dangerId || !acceptForm.value.acceptOpinion?.trim()) {
    ElMessage.error('请填写验收意见')
    return
  }
  try {
    const res = await dangerAcceptApi(acceptForm.value.dangerId, {
      pass: Boolean(acceptForm.value.pass),
      operatorId: getOperatorId(),
      acceptOpinion: acceptForm.value.acceptOpinion.trim()
    })
    if (res.code === 200) {
      ElMessage.success(acceptForm.value.pass ? '隐患已验收通过并完成闭环' : '隐患已退回整改中')
      if (acceptForm.value.row) {
        acceptForm.value.row.status = acceptForm.value.pass ? 4 : 2
      }
      acceptDialogVisible.value = false
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '验收失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '验收失败，请检查后端服务')
  }
}
const escalateOverdueDangers = async () => {
  try {
    const res = await dangerOverdueEscalateApi({ operatorId: getOperatorId() })
    if (res.code === 200) {
      const data = res.data || {}
      ElMessage.success(`逾期 ${data.overdueCount || 0} 条，升级 ${data.escalatedCount || 0} 条`)
      await refreshDangerData()
      return
    }
    ElMessage.error(res.message || '逾期升级失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '逾期升级失败，请检查后端服务'))
  }
}

const openInspectionPlanDialog = () => {
  inspectionPlanForm.value = { planName: '', cycleType: 1, cycleValue: 1, route: '', executorId: String(getOperatorId()), startDate: '', endDate: '', items: [{ equipId: '', checkItem: '', standard: '' }] }
  inspectionPlanDialogVisible.value = true
}
const addInspectionItem = () => {
  inspectionPlanForm.value.items.push({ equipId: '', checkItem: '', standard: '' })
}
const removeInspectionItem = (idx) => {
  inspectionPlanForm.value.items.splice(idx, 1)
}
const submitInspectionPlan = async () => {
  if (!inspectionPlanForm.value.planName) {
    ElMessage.error('请填写计划名称')
    return
  }
  const payload = {
    planName: inspectionPlanForm.value.planName.trim(),
    cycleType: Number(inspectionPlanForm.value.cycleType),
    cycleValue: Number(inspectionPlanForm.value.cycleValue),
    route: inspectionPlanForm.value.route?.trim() || null,
    executorId: inspectionPlanForm.value.executorId ? Number(inspectionPlanForm.value.executorId) : getOperatorId(),
    startDate: inspectionPlanForm.value.startDate || null,
    endDate: inspectionPlanForm.value.endDate || null,
    operatorId: getOperatorId(),
    items: inspectionPlanForm.value.items
      .filter((item) => item.checkItem?.trim())
      .map((item, idx) => ({
        equipId: item.equipId ? Number(item.equipId) : null,
        checkItem: item.checkItem.trim(),
        standard: item.standard?.trim() || null,
        sort: idx + 1
      }))
  }
  try {
    const res = await inspectionPlanCreateApi(payload)
    if (res.code === 200) {
      ElMessage.success('巡检计划已创建')
      inspectionPlanDialogVisible.value = false
      await Promise.all([loadInspectionPlans(), loadInspectionTasks()])
      return
    }
    ElMessage.error(res.message || '巡检计划创建失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '巡检计划创建失败，请检查后端服务')
  }
}
const generateInspectionTasks = async () => {
  try {
    const res = await inspectionGenerateApi()
    if (res.code === 200) {
      const createdCount = Number(res.data?.createdCount || 0)
      const skippedCount = Number(res.data?.skippedCount || 0)
      ElMessage.success(`已生成 ${createdCount} 条任务，跳过 ${skippedCount} 条`)
      await Promise.all([loadInspectionPlans(), loadInspectionTasks()])
      return
    }
    ElMessage.error(res.message || '任务生成失败')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '任务生成失败，请检查后端服务')
  }
}
const openSubmitTaskDialog = async (task) => {
  if (!task.canExecute) {
    ElMessage.warning(task.blockReason || '任务不可执行')
    return
  }
  try {
    const res = await inspectionPlanItemsApi(task.planId)
    const items = res.data || []
    taskSubmitItems.value = items.map((item) => ({
      itemId: item.itemId,
      equipName: item.equipName || item.equipNo || '-',
      checkItem: item.checkItem,
      result: 1,
      abnormalDesc: '',
      photoUrl: ''
    }))
    currentSubmitTask.value = task
    submitTaskDialogVisible.value = true
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '巡检检查项加载失败，请检查后端服务'))
  }
}
const submitInspectionTask = async () => {
  if (!currentSubmitTask.value) {
    return
  }
  const payload = {
    operatorId: getOperatorId(),
    itemResults: taskSubmitItems.value.map((item) => ({
      itemId: item.itemId,
      result: Number(item.result),
      abnormalDesc: item.abnormalDesc?.trim() || null,
      photoUrl: item.photoUrl?.trim() || null
    }))
  }
  try {
    const res = await inspectionTaskSubmitApi(currentSubmitTask.value.taskId, payload)
    if (res.code === 200) {
      ElMessage.success('巡检任务已提交')
      submitTaskDialogVisible.value = false
      await Promise.all([loadInspectionTasks(), loadInspectionHistory(), refreshDangerData()])
      return
    }
    ElMessage.error(res.message || '巡检任务提交失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '巡检任务提交失败，请检查后端服务'))
  }
}

const openPlanDialog = () => {
  planForm.value = { topic: '', trainingTime: '', location: '', lecturer: '', content: '' }
  planDialogVisible.value = true
}
const submitPlan = async () => {
  if (!planForm.value.topic || !planForm.value.trainingTime) {
    ElMessage.error('请填写主题和培训时间')
    return
  }
  try {
    const res = await trainingPlanCreateApi({
      topic: planForm.value.topic.trim(),
      trainingTime: planForm.value.trainingTime,
      location: planForm.value.location?.trim() || null,
      lecturer: planForm.value.lecturer?.trim() || null,
      content: planForm.value.content?.trim() || null,
      status: 1
    })
    if (res.code === 200) {
      ElMessage.success('培训计划已创建')
      planDialogVisible.value = false
      await loadTrainingPlans()
      if (!selectedPlanId.value && trainingPlanList.value.length > 0) {
        await loadTrainingRecords(trainingPlanList.value[0].planId)
      }
      return
    }
    ElMessage.error(res.message || '培训计划创建失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '培训计划创建失败，请检查后端服务'))
  }
}
const openSigninDialog = async (row) => {
  selectedPlanId.value = resolvePlanId(pickValue(row, ['planId', 'plan_id', 'planid']))
  signinForm.value = { userId: null }
  if (userOptions.value.length === 0) {
    await loadUserOptions()
  }
  signinDialogVisible.value = true
}
const submitSignin = async () => {
  if (!selectedPlanId.value || !signinForm.value.userId) {
    ElMessage.error('请选择签到人员')
    return
  }
  try {
    const res = await trainingSigninApi({ planId: selectedPlanId.value, userId: signinForm.value.userId })
    if (res.code === 200) {
      ElMessage.success('签到成功')
      signinDialogVisible.value = false
      await loadTrainingPlans()
      await loadTrainingRecords(selectedPlanId.value)
      return
    }
    ElMessage.error(res.message || '签到失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '签到失败，请检查后端服务'))
  }
}
const openScoreDialog = async (row) => {
  selectedPlanId.value = resolvePlanId(pickValue(row, ['planId', 'plan_id', 'planid']))
  scoreForm.value = { userId: null, score: 80 }
  if (userOptions.value.length === 0) {
    await loadUserOptions()
  }
  scoreDialogVisible.value = true
}
const submitScore = async () => {
  if (!selectedPlanId.value || !scoreForm.value.userId) {
    ElMessage.error('请选择录分人员')
    return
  }
  try {
    const res = await trainingScoreApi({ planId: selectedPlanId.value, userId: scoreForm.value.userId, score: Number(scoreForm.value.score) })
    if (res.code === 200) {
      ElMessage.success('成绩录入成功')
      scoreDialogVisible.value = false
      await loadTrainingPlans()
      await loadTrainingRecords(selectedPlanId.value)
      return
    }
    ElMessage.error(res.message || '录分失败')
  } catch (error) {
    ElMessage.error(extractErrorMessage(error, '录分失败，请检查后端服务'))
  }
}

onMounted(async () => {
  await Promise.all([refreshDangerData(), loadInspectionPlans(), loadInspectionTasks(), loadInspectionHistory(), loadTrainingPlans(), loadUserOptions(), loadDeptOptions()])
  if (trainingPlanList.value.length > 0) {
    await loadTrainingRecords(trainingPlanList.value[0].planId)
  }
})
</script>

<style scoped>
.tab-shell :deep(.el-tabs__content) {
  padding: 8px 12px 16px;
}
.tab-action-row {
  margin-bottom: 12px;
}
.card-header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.metric-card {
  min-height: 102px;
}
.metric-label {
  color: #5676a6;
}
.metric-value {
  margin-top: 8px;
  font-size: 30px;
  font-weight: 700;
  color: #1d4f97;
}
</style>
