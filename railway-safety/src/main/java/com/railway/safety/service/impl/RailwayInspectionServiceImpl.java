package com.railway.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railway.common.exception.BusinessException;
import com.railway.safety.domain.RailwayHiddenDanger;
import com.railway.safety.domain.RailwayInspectionItemResult;
import com.railway.safety.domain.RailwayInspectionPlan;
import com.railway.safety.domain.RailwayInspectionPlanItem;
import com.railway.safety.domain.RailwayInspectionTask;
import com.railway.safety.mapper.RailwayInspectionItemResultMapper;
import com.railway.safety.mapper.RailwayInspectionPlanItemMapper;
import com.railway.safety.mapper.RailwayInspectionPlanMapper;
import com.railway.safety.mapper.RailwayInspectionQueryMapper;
import com.railway.safety.mapper.RailwayInspectionTaskMapper;
import com.railway.safety.service.RailwayHiddenDangerService;
import com.railway.safety.service.RailwayInspectionService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RailwayInspectionServiceImpl implements RailwayInspectionService {

    private final RailwayInspectionPlanMapper planMapper;
    private final RailwayInspectionPlanItemMapper planItemMapper;
    private final RailwayInspectionTaskMapper taskMapper;
    private final RailwayInspectionItemResultMapper itemResultMapper;
    private final RailwayInspectionQueryMapper inspectionQueryMapper;
    private final RailwayHiddenDangerService hiddenDangerService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createPlan(Map<String, Object> body, Long operatorId) {
        String planName = str(body.get("planName"));
        Integer cycleType = intValue(body.get("cycleType"));
        Integer cycleValue = intValue(body.get("cycleValue"));
        if (!StringUtils.hasText(planName) || cycleType == null || cycleValue == null || cycleValue <= 0) {
            throw new BusinessException("计划名称、周期类型、周期值不能为空");
        }
        if (cycleType < 1 || cycleType > 3) {
            throw new BusinessException("周期类型仅支持日、周、月");
        }
        LocalDate startDate = parseDate(body.get("startDate"));
        LocalDate endDate = parseDate(body.get("endDate"));
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException("结束日期不能早于开始日期");
        }
        Long executorId = longValue(body.get("executorId"));
        if (executorId == null || executorId <= 0) {
            throw new BusinessException("执行人不能为空");
        }
        List<Map<String, Object>> items = mapList(body.get("items"));
        long validItemCount = items.stream().map(item -> str(item.get("checkItem"))).filter(StringUtils::hasText).count();
        if (validItemCount <= 0) {
            throw new BusinessException("至少需要一个检查项");
        }
        RailwayInspectionPlan plan = new RailwayInspectionPlan();
        plan.setPlanName(planName.trim());
        plan.setCycleType(cycleType);
        plan.setCycleValue(cycleValue);
        plan.setRoute(str(body.get("route")));
        plan.setStartDate(startDate);
        plan.setEndDate(endDate);
        plan.setStatus(intValue(body.get("status")) == null ? 1 : intValue(body.get("status")));
        plan.setRemark(executorId == null ? null : ("executorId:" + executorId));
        plan.setCreateBy(operatorName(operatorId));
        plan.setCreateTime(LocalDateTime.now());
        planMapper.insert(plan);
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> item = items.get(i);
            String checkItem = str(item.get("checkItem"));
            if (!StringUtils.hasText(checkItem)) {
                continue;
            }
            RailwayInspectionPlanItem planItem = new RailwayInspectionPlanItem();
            planItem.setPlanId(plan.getPlanId());
            planItem.setEquipId(longValue(item.get("equipId")));
            planItem.setCheckItem(checkItem.trim());
            planItem.setStandard(str(item.get("standard")));
            Integer sort = intValue(item.get("sort"));
            planItem.setSort(sort == null ? i + 1 : sort);
            planItem.setCreateBy(operatorName(operatorId));
            planItem.setCreateTime(LocalDateTime.now());
            planItemMapper.insert(planItem);
        }
        return Map.of("planId", plan.getPlanId(), "status", "已创建");
    }

    @Override
    public List<Map<String, Object>> planList() {
        return inspectionQueryMapper.planList();
    }

    @Override
    public List<Map<String, Object>> planItems(Long planId) {
        return inspectionQueryMapper.planItems(planId);
    }

    @Override
    public List<Map<String, Object>> taskList(Long executorId, Integer status) {
        List<Map<String, Object>> tasks = inspectionQueryMapper.taskList(executorId, status);
        for (Map<String, Object> task : tasks) {
            Long planId = longValue(task.get("planId"));
            long blockedCount = planId == null ? 0 : safeCount(inspectionQueryMapper.countNonNormalEquipment(planId));
            boolean canExecute = blockedCount == 0;
            task.put("canExecute", canExecute);
            if (!canExecute) {
                task.put("blockReason", "计划包含故障/维修/报废设备");
            }
        }
        return tasks;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitTask(Long taskId, Map<String, Object> body, Long operatorId) {
        RailwayInspectionTask task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("巡检任务不存在");
        }
        if (task.getStatus() != null && task.getStatus() == 3) {
            throw new BusinessException("巡检任务已完成");
        }
        long blockedCount = safeCount(inspectionQueryMapper.countNonNormalEquipment(task.getPlanId()));
        if (blockedCount > 0) {
            throw new BusinessException("计划中包含非正常设备，禁止执行巡检");
        }
        List<Map<String, Object>> planItems = inspectionQueryMapper.planItems(task.getPlanId());
        Map<Long, Map<String, Object>> submittedMap = new HashMap<>();
        for (Map<String, Object> item : mapList(body.get("itemResults"))) {
            Long itemId = longValue(item.get("itemId"));
            if (itemId != null) {
                submittedMap.put(itemId, item);
            }
        }
        int abnormalCount = 0;
        for (Map<String, Object> planItem : planItems) {
            Long itemId = longValue(planItem.get("itemId"));
            Map<String, Object> submitted = submittedMap.get(itemId);
            if (submitted == null) {
                continue;
            }
            Integer result = intValue(submitted.get("result"));
            if (result == null || (result != 1 && result != 2)) {
                throw new BusinessException("巡检结果必须为正常或异常");
            }
            String abnormalDesc = str(submitted.get("abnormalDesc"));
            String photoUrl = str(submitted.get("photoUrl"));
            RailwayInspectionItemResult existed = itemResultMapper.selectOne(new LambdaQueryWrapper<RailwayInspectionItemResult>()
                    .eq(RailwayInspectionItemResult::getTaskId, taskId)
                    .eq(RailwayInspectionItemResult::getItemId, itemId)
                    .last("limit 1"));
            RailwayInspectionItemResult resultEntity = existed == null ? new RailwayInspectionItemResult() : existed;
            resultEntity.setTaskId(taskId);
            resultEntity.setItemId(itemId);
            resultEntity.setResult(result);
            resultEntity.setAbnormalDesc(abnormalDesc);
            resultEntity.setPhotoUrl(photoUrl);
            if (result == 2) {
                abnormalCount++;
                RailwayHiddenDanger danger = new RailwayHiddenDanger();
                danger.setSourceType(2);
                danger.setEquipId(longValue(planItem.get("equipId")));
                danger.setLocation(StringUtils.hasText(str(planItem.get("equipName"))) ? str(planItem.get("equipName")) : "巡检现场");
                danger.setDescription(StringUtils.hasText(abnormalDesc) ? abnormalDesc : ("巡检异常：" + str(planItem.get("checkItem"))));
                danger.setLevel(2);
                RailwayHiddenDanger saved = hiddenDangerService.registerDanger(danger, operatorId);
                resultEntity.setDangerId(saved.getDangerId());
            }
            resultEntity.setUpdateBy(operatorName(operatorId));
            resultEntity.setUpdateTime(LocalDateTime.now());
            if (existed == null) {
                resultEntity.setCreateBy(operatorName(operatorId));
                resultEntity.setCreateTime(LocalDateTime.now());
                itemResultMapper.insert(resultEntity);
            } else {
                itemResultMapper.updateById(resultEntity);
            }
        }
        RailwayInspectionTask update = new RailwayInspectionTask();
        update.setTaskId(taskId);
        update.setStatus(3);
        update.setAbnormalCount(abnormalCount);
        update.setStartTime(task.getStartTime() == null ? LocalDateTime.now() : task.getStartTime());
        update.setEndTime(LocalDateTime.now());
        update.setUpdateBy(operatorName(operatorId));
        update.setUpdateTime(LocalDateTime.now());
        taskMapper.updateById(update);
        return Map.of("taskId", taskId, "status", "已完成", "abnormalCount", abnormalCount);
    }

    @Override
    public List<Map<String, Object>> historyList(Long equipId, LocalDate startDate, LocalDate endDate) {
        return inspectionQueryMapper.historyList(equipId, startDate, endDate);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> generateTasksForToday() {
        LocalDate today = LocalDate.now();
        List<RailwayInspectionPlan> plans = planMapper.selectList(new LambdaQueryWrapper<RailwayInspectionPlan>()
                .eq(RailwayInspectionPlan::getStatus, 1));
        int created = 0;
        int skippedOutOfDate = 0;
        int skippedExistingToday = 0;
        int skippedNoItems = 0;
        int skippedUnfinished = 0;
        int skippedByCycle = 0;
        int skippedNoExecutor = 0;
        for (RailwayInspectionPlan plan : plans) {
            if (!inPlanDate(plan, today)) {
                skippedOutOfDate++;
                continue;
            }
            if (safeCount(inspectionQueryMapper.countTaskByPlanDate(plan.getPlanId(), today)) > 0) {
                skippedExistingToday++;
                continue;
            }
            if (safeCount(inspectionQueryMapper.countPlanItems(plan.getPlanId())) <= 0) {
                skippedNoItems++;
                continue;
            }
            if (safeCount(inspectionQueryMapper.countUnfinishedTaskBeforeDate(plan.getPlanId(), today)) > 0) {
                skippedUnfinished++;
                continue;
            }
            if (!needGenerate(plan, today)) {
                skippedByCycle++;
                continue;
            }
            Long executorId = inspectionQueryMapper.latestExecutorByPlan(plan.getPlanId());
            if (executorId == null) {
                executorId = extractExecutorId(plan.getRemark());
            }
            if (executorId == null) {
                skippedNoExecutor++;
                continue;
            }
            RailwayInspectionTask task = new RailwayInspectionTask();
            task.setTaskNo(nextTaskNo(today));
            task.setPlanId(plan.getPlanId());
            task.setExecutorId(executorId);
            task.setTaskDate(today);
            task.setStatus(1);
            task.setAbnormalCount(0);
            task.setCreateBy("system");
            task.setCreateTime(LocalDateTime.now());
            taskMapper.insert(task);
            created++;
        }
        int skippedCount = skippedOutOfDate + skippedExistingToday + skippedNoItems + skippedUnfinished + skippedByCycle + skippedNoExecutor;
        return Map.of(
                "today", today.toString(),
                "totalPlanCount", plans.size(),
                "createdCount", created,
                "skippedCount", skippedCount,
                "skippedOutOfDate", skippedOutOfDate,
                "skippedExistingToday", skippedExistingToday,
                "skippedNoItems", skippedNoItems,
                "skippedUnfinished", skippedUnfinished,
                "skippedByCycle", skippedByCycle,
                "skippedNoExecutor", skippedNoExecutor);
    }

    private boolean needGenerate(RailwayInspectionPlan plan, LocalDate today) {
        RailwayInspectionTask latestTask = taskMapper.selectOne(new LambdaQueryWrapper<RailwayInspectionTask>()
                .eq(RailwayInspectionTask::getPlanId, plan.getPlanId())
                .orderByDesc(RailwayInspectionTask::getTaskDate)
                .orderByDesc(RailwayInspectionTask::getTaskId)
                .last("limit 1"));
        if (latestTask == null || latestTask.getTaskDate() == null) {
            return true;
        }
        int cycleValue = plan.getCycleValue() == null || plan.getCycleValue() <= 0 ? 1 : plan.getCycleValue();
        if (plan.getCycleType() == null || plan.getCycleType() == 1) {
            return !latestTask.getTaskDate().isAfter(today.minusDays(cycleValue));
        }
        if (plan.getCycleType() == 2) {
            return !latestTask.getTaskDate().isAfter(today.minusWeeks(cycleValue));
        }
        if (plan.getCycleType() == 3) {
            return !latestTask.getTaskDate().isAfter(today.minusMonths(cycleValue));
        }
        return false;
    }

    private boolean inPlanDate(RailwayInspectionPlan plan, LocalDate today) {
        if (plan.getStartDate() != null && today.isBefore(plan.getStartDate())) {
            return false;
        }
        if (plan.getEndDate() != null && today.isAfter(plan.getEndDate())) {
            return false;
        }
        return true;
    }

    private String nextTaskNo(LocalDate date) {
        String prefix = "TASK-" + date.format(DateTimeFormatter.BASIC_ISO_DATE);
        Long count = taskMapper.selectCount(new LambdaQueryWrapper<RailwayInspectionTask>().likeRight(RailwayInspectionTask::getTaskNo, prefix));
        long seq = safeCount(count) + 1;
        return prefix + "-" + String.format("%03d", seq);
    }

    private Long extractExecutorId(String remark) {
        if (!StringUtils.hasText(remark) || !remark.contains("executorId:")) {
            return null;
        }
        String text = remark.substring(remark.indexOf("executorId:") + 11).trim();
        if (text.contains(",")) {
            text = text.substring(0, text.indexOf(",")).trim();
        }
        return longValue(text);
    }

    private long safeCount(Long value) {
        return value == null ? 0L : value;
    }

    private String operatorName(Long operatorId) {
        return operatorId == null ? "user-unknown" : "user-" + operatorId;
    }

    private Integer intValue(Object value) {
        String text = str(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long longValue(Object value) {
        String text = str(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private LocalDate parseDate(Object value) {
        String text = str(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception ex) {
            throw new BusinessException("日期格式不正确");
        }
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> mapList(Object value) {
        if (!(value instanceof List)) {
            return List.of();
        }
        List<?> source = (List<?>) value;
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object item : source) {
            if (item instanceof Map) {
                result.add((Map<String, Object>) item);
            }
        }
        return result;
    }
}
