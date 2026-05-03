package com.railway.safety.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.common.exception.BusinessException;
import com.railway.safety.domain.RailwayHiddenDanger;
import com.railway.safety.mapper.RailwayHiddenDangerMapper;
import com.railway.safety.mapper.RailwayOperationLogMapper;
import com.railway.safety.service.RailwayHiddenDangerService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RailwayHiddenDangerServiceImpl extends ServiceImpl<RailwayHiddenDangerMapper, RailwayHiddenDanger> implements RailwayHiddenDangerService {

    private final RailwayOperationLogMapper operationLogMapper;

    @Override
    public List<RailwayHiddenDanger> selectDangerList(RailwayHiddenDanger danger) {
        LambdaQueryWrapper<RailwayHiddenDanger> queryWrapper = new LambdaQueryWrapper<>();
        if (danger != null) {
            if (StringUtils.hasText(danger.getDangerNo())) {
                queryWrapper.like(RailwayHiddenDanger::getDangerNo, danger.getDangerNo());
            }
            if (danger.getLevel() != null) {
                queryWrapper.eq(RailwayHiddenDanger::getLevel, danger.getLevel());
            }
            if (danger.getStatus() != null) {
                queryWrapper.eq(RailwayHiddenDanger::getStatus, danger.getStatus());
            }
            if (danger.getEquipId() != null) {
                queryWrapper.eq(RailwayHiddenDanger::getEquipId, danger.getEquipId());
            }
        }
        queryWrapper.orderByDesc(RailwayHiddenDanger::getFindTime);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RailwayHiddenDanger registerDanger(RailwayHiddenDanger danger, Long operatorId) {
        if (!StringUtils.hasText(danger.getLocation()) || !StringUtils.hasText(danger.getDescription()) || danger.getLevel() == null) {
            throw new BusinessException("隐患位置、描述、等级不能为空");
        }
        String dangerNo = generateDangerNo();
        if (!StringUtils.hasText(dangerNo)) {
            throw new BusinessException("隐患编号生成失败");
        }
        danger.setDangerNo(dangerNo);
        danger.setFinderId(operatorId);
        danger.setFindTime(LocalDateTime.now());
        danger.setStatus(1);
        danger.setCreateBy(operatorName(operatorId));
        danger.setCreateTime(LocalDateTime.now());
        baseMapper.insertWithDangerNo(danger);
        writeLog("隐患登记", "SafetyController.registerDanger", "/api/safety/danger/register", operatorId, 1L);
        return getById(danger.getDangerId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RailwayHiddenDanger assignDanger(Long dangerId, Map<String, Object> body, Long operatorId) {
        RailwayHiddenDanger current = requiredDanger(dangerId);
        if (current.getStatus() == null || current.getStatus() != 1) {
            throw new BusinessException("仅待分配状态允许指派");
        }
        Long dutyDeptId = parseLong(body.get("dutyDeptId"));
        Long dutyPersonId = parseLong(body.get("dutyPersonId"));
        LocalDate deadline = parseDate(body.get("deadline"));
        if (dutyDeptId == null || dutyPersonId == null || deadline == null) {
            throw new BusinessException("责任部门、责任人、整改时限不能为空");
        }
        RailwayHiddenDanger update = new RailwayHiddenDanger();
        update.setDangerId(dangerId);
        update.setDutyDeptId(dutyDeptId);
        update.setDutyPersonId(dutyPersonId);
        update.setDeadline(deadline);
        update.setStatus(2);
        update.setUpdateBy(operatorName(operatorId));
        update.setUpdateTime(LocalDateTime.now());
        updateById(update);
        writeLog("隐患分配", "SafetyController.assignDanger", "/api/safety/danger/" + dangerId + "/assign", operatorId, 1L);
        return getById(dangerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RailwayHiddenDanger feedbackDanger(Long dangerId, Map<String, Object> body, Long operatorId) {
        RailwayHiddenDanger current = requiredDanger(dangerId);
        if (current.getStatus() == null || current.getStatus() != 2) {
            throw new BusinessException("仅整改中状态允许反馈");
        }
        if (current.getDutyPersonId() != null && (operatorId == null || !current.getDutyPersonId().equals(operatorId))) {
            throw new BusinessException("仅责任人可提交整改反馈");
        }
        String rectifyMeasure = str(body.get("rectifyMeasure"));
        if (!StringUtils.hasText(rectifyMeasure)) {
            throw new BusinessException("整改措施不能为空");
        }
        RailwayHiddenDanger update = new RailwayHiddenDanger();
        update.setDangerId(dangerId);
        update.setRectifyMeasure(rectifyMeasure.trim());
        update.setRectifyFeedbackTime(LocalDateTime.now());
        update.setStatus(3);
        update.setUpdateBy(operatorName(operatorId));
        update.setUpdateTime(LocalDateTime.now());
        updateById(update);
        writeLog("隐患整改反馈", "SafetyController.feedbackDanger", "/api/safety/danger/" + dangerId + "/feedback", operatorId, 1L);
        return getById(dangerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RailwayHiddenDanger acceptDanger(Long dangerId, Map<String, Object> body, Long operatorId) {
        RailwayHiddenDanger current = requiredDanger(dangerId);
        if (current.getStatus() == null || current.getStatus() != 3) {
            throw new BusinessException("仅待验收状态允许验收");
        }
        Boolean pass = parseBoolean(body.get("pass"));
        if (pass == null) {
            throw new BusinessException("验收结果不能为空");
        }
        String opinion = str(body.get("acceptOpinion"));
        if (!StringUtils.hasText(opinion)) {
            throw new BusinessException("验收意见不能为空");
        }
        RailwayHiddenDanger update = new RailwayHiddenDanger();
        update.setDangerId(dangerId);
        update.setAcceptUserId(operatorId);
        update.setAcceptTime(LocalDateTime.now());
        update.setAcceptOpinion(opinion.trim());
        update.setStatus(Boolean.TRUE.equals(pass) ? 4 : 2);
        update.setUpdateBy(operatorName(operatorId));
        update.setUpdateTime(LocalDateTime.now());
        updateById(update);
        writeLog(Boolean.TRUE.equals(pass) ? "隐患验收通过" : "隐患验收退回", "SafetyController.acceptDanger",
                "/api/safety/danger/" + dangerId + "/accept", operatorId, 1L);
        return getById(dangerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RailwayHiddenDanger updateDangerDeadline(Long dangerId, Map<String, Object> body, Long operatorId) {
        RailwayHiddenDanger current = requiredDanger(dangerId);
        if (current.getStatus() == null || current.getStatus() == 4) {
            throw new BusinessException("已完成隐患不允许修改整改时限");
        }
        LocalDate deadline = parseDate(body.get("deadline"));
        if (deadline == null) {
            throw new BusinessException("整改时限不能为空");
        }
        RailwayHiddenDanger update = new RailwayHiddenDanger();
        update.setDangerId(dangerId);
        update.setDeadline(deadline);
        update.setUpdateBy(operatorName(operatorId));
        update.setUpdateTime(LocalDateTime.now());
        updateById(update);
        writeLog("整改时限调整", "SafetyController.updateDangerDeadline", "/api/safety/danger/" + dangerId + "/deadline", operatorId, 1L);
        return getById(dangerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> escalateOverdueDangers(Long operatorId) {
        LocalDate today = LocalDate.now();
        List<RailwayHiddenDanger> overdueList = lambdaQuery()
                .in(RailwayHiddenDanger::getStatus, 2, 3)
                .isNotNull(RailwayHiddenDanger::getDeadline)
                .lt(RailwayHiddenDanger::getDeadline, today)
                .list();
        int escalatedCount = 0;
        int highestLevelCount = 0;
        for (RailwayHiddenDanger item : overdueList) {
            int currentLevel = item.getLevel() == null ? 3 : item.getLevel();
            if (currentLevel <= 1) {
                highestLevelCount++;
                continue;
            }
            RailwayHiddenDanger update = new RailwayHiddenDanger();
            update.setDangerId(item.getDangerId());
            update.setLevel(currentLevel - 1);
            update.setUpdateBy(operatorName(operatorId));
            update.setUpdateTime(LocalDateTime.now());
            updateById(update);
            escalatedCount++;
        }
        writeLog("隐患逾期升级", "SafetyController.escalateOverdueDangers", "/api/safety/danger/overdue/escalate", operatorId, 1L);
        Map<String, Object> result = new HashMap<>();
        result.put("overdueCount", overdueList.size());
        result.put("escalatedCount", escalatedCount);
        result.put("highestLevelCount", highestLevelCount);
        return result;
    }

    @Override
    public Map<String, Object> dangerDashboard() {
        List<RailwayHiddenDanger> dangers = list();
        int totalCount = dangers.size();
        int pendingAssignCount = 0;
        int processingCount = 0;
        int waitingAcceptCount = 0;
        int closedCount = 0;
        int highRiskCount = 0;
        int overdueCount = 0;
        int overdueProcessingCount = 0;
        int overdueAcceptCount = 0;
        LocalDate today = LocalDate.now();
        for (RailwayHiddenDanger item : dangers) {
            Integer status = item.getStatus();
            if (status != null) {
                if (status == 1) {
                    pendingAssignCount++;
                } else if (status == 2) {
                    processingCount++;
                } else if (status == 3) {
                    waitingAcceptCount++;
                } else if (status == 4) {
                    closedCount++;
                }
            }
            if (item.getLevel() != null && item.getLevel() == 1) {
                highRiskCount++;
            }
            if (item.getDeadline() != null && item.getDeadline().isBefore(today) && (status == null || status != 4)) {
                overdueCount++;
                if (status != null && status == 2) {
                    overdueProcessingCount++;
                } else if (status != null && status == 3) {
                    overdueAcceptCount++;
                }
            }
        }
        BigDecimal closureRate = BigDecimal.ZERO;
        if (totalCount > 0) {
            closureRate = BigDecimal.valueOf(closedCount * 100.0d)
                    .divide(BigDecimal.valueOf(totalCount), 2, RoundingMode.HALF_UP);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("pendingAssignCount", pendingAssignCount);
        result.put("processingCount", processingCount);
        result.put("waitingAcceptCount", waitingAcceptCount);
        result.put("closedCount", closedCount);
        result.put("highRiskCount", highRiskCount);
        result.put("overdueCount", overdueCount);
        result.put("overdueProcessingCount", overdueProcessingCount);
        result.put("overdueAcceptCount", overdueAcceptCount);
        result.put("closureRate", closureRate);
        return result;
    }

    private RailwayHiddenDanger requiredDanger(Long dangerId) {
        RailwayHiddenDanger current = getById(dangerId);
        if (current == null) {
            throw new BusinessException("隐患不存在");
        }
        return current;
    }

    private String generateDangerNo() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = "YH" + date;
        RailwayHiddenDanger latest = lambdaQuery().likeRight(RailwayHiddenDanger::getDangerNo, prefix)
                .orderByDesc(RailwayHiddenDanger::getDangerNo).last("limit 1").one();
        int seq = 1;
        if (latest != null && StringUtils.hasText(latest.getDangerNo()) && latest.getDangerNo().length() >= 12) {
            String seqText = latest.getDangerNo().substring(latest.getDangerNo().length() - 4);
            try {
                seq = Integer.parseInt(seqText) + 1;
            } catch (NumberFormatException ignored) {
                seq = 1;
            }
        }
        return prefix + String.format("%04d", seq);
    }

    private void writeLog(String title, String method, String url, Long operatorId, Long costTime) {
        operationLogMapper.insertLog(title, 2, method, "POST", operatorName(operatorId), url, "127.0.0.1", 1, costTime, "system");
    }

    private String operatorName(Long operatorId) {
        return operatorId == null ? "user-unknown" : "user-" + operatorId;
    }

    private LocalDate parseDate(Object value) {
        String text = str(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (Exception ex) {
            throw new BusinessException("整改时限格式不正确");
        }
    }

    private Long parseLong(Object value) {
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

    private Boolean parseBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        String text = String.valueOf(value).trim();
        if ("1".equals(text) || "true".equalsIgnoreCase(text) || "yes".equalsIgnoreCase(text)) {
            return true;
        }
        if ("0".equals(text) || "false".equalsIgnoreCase(text) || "no".equalsIgnoreCase(text)) {
            return false;
        }
        return null;
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }
}
