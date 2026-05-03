package com.railway.safety.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RailwayInspectionService {
    Map<String, Object> createPlan(Map<String, Object> body, Long operatorId);
    List<Map<String, Object>> planList();
    List<Map<String, Object>> planItems(Long planId);
    List<Map<String, Object>> taskList(Long executorId, Integer status);
    Map<String, Object> submitTask(Long taskId, Map<String, Object> body, Long operatorId);
    List<Map<String, Object>> historyList(Long equipId, LocalDate startDate, LocalDate endDate);
    Map<String, Object> generateTasksForToday();
}
