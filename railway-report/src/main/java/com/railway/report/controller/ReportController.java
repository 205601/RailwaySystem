package com.railway.report.controller;

import com.railway.common.core.domain.Result;
import com.railway.report.mapper.ReportStatisticsMapper;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportStatisticsMapper reportStatisticsMapper;

    @GetMapping("/dashboard/summary")
    public Result<Object> summary() {
        return Result.ok(Map.of(
                "equipmentTotal", nvl(reportStatisticsMapper.countEquipmentTotal()),
                "faultEquipment", nvl(reportStatisticsMapper.countFaultEquipment()),
                "dangerPending", nvl(reportStatisticsMapper.countDangerPending()),
                "staffOnJob", nvl(reportStatisticsMapper.countStaffOnJob())));
    }

    @GetMapping("/dashboard/charts")
    public Result<Object> charts() {
        List<Map<String, Object>> trend = reportStatisticsMapper.faultTrendFromSnapshot();
        if (trend == null || trend.isEmpty()) {
            trend = reportStatisticsMapper.repairTrend();
        }
        List<Map<String, Object>> level = reportStatisticsMapper.dangerLevelStat();
        List<Object> trendDays = new ArrayList<>();
        List<Object> trendValues = new ArrayList<>();
        for (Map<String, Object> item : trend) {
            trendDays.add(item.get("day"));
            trendValues.add(item.get("value"));
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("faultTrendDays", trendDays);
        payload.put("faultTrend", trendValues);
        payload.put("dangerLevel", level);
        payload.put("repairStat", trendValues);
        payload.put("trainingRate", nvlDouble(reportStatisticsMapper.latestTrainingFinishRate()));
        return Result.ok(payload);
    }

    @PostMapping("/export")
    public Result<Object> export(@RequestBody Map<String, Object> body) {
        return Result.ok(Map.of("status", "导出任务已创建"));
    }

    @GetMapping("/manager/overview")
    public Result<Object> managerOverview() {
        return Result.ok(Map.of(
                "todayTrainLogs", nvl(reportStatisticsMapper.countTodayTrainLogs()),
                "pendingRepairs", nvl(reportStatisticsMapper.countPendingRepairs()),
                "overdueInspections", nvl(reportStatisticsMapper.countOverdueInspections()),
                "lowStockParts", nvl(reportStatisticsMapper.countLowStockParts()),
                "draftOrders", nvl(reportStatisticsMapper.countDraftOrders())));
    }

    @GetMapping("/manager/risk-alerts")
    public Result<Object> riskAlerts() {
        List<Map<String, Object>> all = new ArrayList<>();
        all.addAll(reportStatisticsMapper.riskAlerts());
        all.addAll(reportStatisticsMapper.lowStockRiskAlerts());
        all.addAll(reportStatisticsMapper.pendingRepairRiskAlerts());
        all.addAll(reportStatisticsMapper.draftOrderRiskAlerts());
        all.sort(Comparator
                .comparingInt(this::levelWeight)
                .thenComparing(item -> String.valueOf(item.get("eventTime")), Comparator.reverseOrder()));
        if (all.size() > 20) {
            all = new ArrayList<>(all.subList(0, 20));
        }
        Map<String, Long> summary = Map.of(
                "dangerCount", all.stream().filter(item -> "隐患".equals(String.valueOf(item.get("source")))).count(),
                "partCount", all.stream().filter(item -> "备件".equals(String.valueOf(item.get("source")))).count(),
                "repairCount", all.stream().filter(item -> "报修".equals(String.valueOf(item.get("source")))).count(),
                "dispatchCount", all.stream().filter(item -> "调度".equals(String.valueOf(item.get("source")))).count());
        return Result.ok(Map.of("items", all, "summary", summary));
    }

    private long nvl(Long value) {
        return value == null ? 0L : value;
    }

    private double nvlDouble(Double value) {
        return value == null ? 0.0D : value;
    }

    private int levelWeight(Map<String, Object> item) {
        Object value = item.get("level");
        if (value == null) {
            return 99;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return 99;
        }
    }
}
