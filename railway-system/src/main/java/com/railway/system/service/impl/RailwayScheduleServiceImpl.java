package com.railway.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railway.common.exception.BusinessException;
import com.railway.system.domain.RailwayShiftLog;
import com.railway.system.domain.RailwayStaffSchedule;
import com.railway.system.mapper.RailwayShiftLogMapper;
import com.railway.system.mapper.RailwayStaffScheduleMapper;
import com.railway.system.service.RailwayScheduleService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class RailwayScheduleServiceImpl implements RailwayScheduleService {

    private final RailwayStaffScheduleMapper scheduleMapper;
    private final RailwayShiftLogMapper logMapper;

    public RailwayScheduleServiceImpl(RailwayStaffScheduleMapper scheduleMapper, RailwayShiftLogMapper logMapper) {
        this.scheduleMapper = scheduleMapper;
        this.logMapper = logMapper;
    }

    @Override
    public List<Map<String, Object>> scheduleList(Long deptId, String shiftDate) {
        return scheduleMapper.scheduleList(deptId, shiftDate);
    }

    @Override
    public Map<String, Object> addSchedule(Map<String, Object> body) {
        Long userId = longValue(body.get("userId"));
        Long deptId = longValue(body.get("deptId"));
        LocalDate shiftDate = parseDate(body.get("shiftDate"));
        Integer shiftType = intValue(body.get("shiftType"));
        if (userId == null || deptId == null || shiftDate == null || shiftType == null) {
            throw new BusinessException("排班信息不完整(需要员工、部门、日期、班次)");
        }
        Long count = scheduleMapper.selectCount(new LambdaQueryWrapper<RailwayStaffSchedule>()
                .eq(RailwayStaffSchedule::getUserId, userId)
                .eq(RailwayStaffSchedule::getShiftDate, shiftDate));
        if (count != null && count > 0) {
            throw new BusinessException("该员工在选定日期已存在排班记录");
        }
        RailwayStaffSchedule schedule = new RailwayStaffSchedule();
        schedule.setUserId(userId);
        schedule.setDeptId(deptId);
        schedule.setShiftDate(shiftDate);
        schedule.setShiftType(shiftType);
        schedule.setStatus(1);
        schedule.setCreateBy(str(body.get("operatorName"), "admin"));
        schedule.setCreateTime(LocalDateTime.now());
        scheduleMapper.insert(schedule);
        return Map.of("scheduleId", schedule.getScheduleId(), "status", "已排班");
    }

    @Override
    public List<Map<String, Object>> logList(Long userId) {
        return logMapper.logList(userId);
    }

    @Override
    public Map<String, Object> submitLog(Map<String, Object> body) {
        Long scheduleId = longValue(body.get("scheduleId"));
        Long userId = longValue(body.get("userId"));
        String shiftContent = str(body.get("shiftContent"), null);
        if (scheduleId == null || userId == null || shiftContent == null || shiftContent.isBlank()) {
            throw new BusinessException("交接班记录信息不完整");
        }
        RailwayStaffSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException("关联的排班记录不存在");
        }
        RailwayShiftLog log = new RailwayShiftLog();
        log.setScheduleId(scheduleId);
        log.setUserId(userId);
        log.setHandoverUserId(longValue(body.get("handoverUserId")));
        log.setShiftContent(shiftContent);
        log.setAbnormalStatus(intValue(body.get("abnormalStatus")) == null ? 1 : intValue(body.get("abnormalStatus")));
        log.setLogTime(LocalDateTime.now());
        log.setCreateBy(str(body.get("operatorName"), "admin"));
        log.setCreateTime(LocalDateTime.now());
        logMapper.insert(log);
        return Map.of("logId", log.getLogId(), "status", "交接班已记录");
    }

    private Long longValue(Object value) {
        if (value == null || String.valueOf(value).isBlank()) return null;
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private Integer intValue(Object value) {
        if (value == null || String.valueOf(value).isBlank()) return null;
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private String str(Object value, String def) {
        if (value == null || String.valueOf(value).isBlank()) return def;
        return String.valueOf(value).trim();
    }

    private LocalDate parseDate(Object value) {
        if (value == null || String.valueOf(value).isBlank()) return null;
        try {
            return LocalDate.parse(String.valueOf(value).trim());
        } catch (Exception e) {
            return null;
        }
    }
}
