package com.railway.system.service;

import java.util.List;
import java.util.Map;

public interface RailwayScheduleService {
    List<Map<String, Object>> scheduleList(Long deptId, String shiftDate);

    Map<String, Object> addSchedule(Map<String, Object> body);

    List<Map<String, Object>> logList(Long userId);

    Map<String, Object> submitLog(Map<String, Object> body);
}
