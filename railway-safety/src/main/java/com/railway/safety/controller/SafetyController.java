package com.railway.safety.controller;

import com.railway.common.core.domain.Result;
import com.railway.safety.domain.RailwayHiddenDanger;
import com.railway.safety.mapper.RailwayTrainingMapper;
import com.railway.safety.service.RailwayHiddenDangerService;
import com.railway.safety.service.RailwayInspectionService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/safety")
@RequiredArgsConstructor
public class SafetyController {

    private final RailwayHiddenDangerService hiddenDangerService;
    private final RailwayTrainingMapper trainingMapper;
    private final RailwayInspectionService inspectionService;

    @PostMapping("/danger/register")
    public Result<RailwayHiddenDanger> registerDanger(@RequestBody RailwayHiddenDanger danger) {
        return Result.ok(hiddenDangerService.registerDanger(danger, danger.getFinderId() == null ? 1L : danger.getFinderId()));
    }

    @PostMapping("/danger/{dangerId}/assign")
    public Result<RailwayHiddenDanger> assignDanger(@PathVariable Long dangerId, @RequestBody Map<String, Object> body) {
        return Result.ok(hiddenDangerService.assignDanger(dangerId, body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @PostMapping("/danger/{dangerId}/feedback")
    public Result<RailwayHiddenDanger> feedbackDanger(@PathVariable Long dangerId, @RequestBody Map<String, Object> body) {
        return Result.ok(hiddenDangerService.feedbackDanger(dangerId, body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @PostMapping("/danger/{dangerId}/accept")
    public Result<RailwayHiddenDanger> acceptDanger(@PathVariable Long dangerId, @RequestBody Map<String, Object> body) {
        return Result.ok(hiddenDangerService.acceptDanger(dangerId, body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @PostMapping("/danger/{dangerId}/deadline")
    public Result<RailwayHiddenDanger> updateDangerDeadline(@PathVariable Long dangerId, @RequestBody Map<String, Object> body) {
        return Result.ok(hiddenDangerService.updateDangerDeadline(dangerId, body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @PostMapping("/danger/overdue/escalate")
    public Result<Map<String, Object>> escalateOverdueDangers(@RequestBody(required = false) Map<String, Object> body) {
        Long operatorId = body == null ? 1L : longOrDefault(body.get("operatorId"), 1L);
        return Result.ok(hiddenDangerService.escalateOverdueDangers(operatorId));
    }

    @GetMapping("/danger/dashboard")
    public Result<Map<String, Object>> dangerDashboard() {
        return Result.ok(hiddenDangerService.dangerDashboard());
    }

    @PostMapping("/inspection/plan")
    public Result<Map<String, Object>> createInspectionPlan(@RequestBody Map<String, Object> body) {
        return Result.ok(inspectionService.createPlan(body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @GetMapping("/inspection/plan/list")
    public Result<List<Map<String, Object>>> inspectionPlanList() {
        return Result.ok(inspectionService.planList());
    }

    @GetMapping("/inspection/plan/{planId}/items")
    public Result<List<Map<String, Object>>> inspectionPlanItems(@PathVariable Long planId) {
        return Result.ok(inspectionService.planItems(planId));
    }

    @GetMapping("/inspection/task/list")
    public Result<List<Map<String, Object>>> inspectionTaskList(@RequestParam(value = "executorId", required = false) Long executorId,
                                                                @RequestParam(value = "status", required = false) Integer status) {
        return Result.ok(inspectionService.taskList(executorId, status));
    }

    @PostMapping("/inspection/task/{taskId}/submit")
    public Result<Map<String, Object>> submitInspectionTask(@PathVariable Long taskId, @RequestBody Map<String, Object> body) {
        return Result.ok(inspectionService.submitTask(taskId, body, longOrDefault(body.get("operatorId"), 1L)));
    }

    @GetMapping("/inspection/history/list")
    public Result<List<Map<String, Object>>> inspectionHistoryList(@RequestParam(value = "equipId", required = false) Long equipId,
                                                                   @RequestParam(value = "startDate", required = false) String startDate,
                                                                   @RequestParam(value = "endDate", required = false) String endDate) {
        LocalDate start = startDate == null || startDate.isBlank() ? null : LocalDate.parse(startDate.trim());
        LocalDate end = endDate == null || endDate.isBlank() ? null : LocalDate.parse(endDate.trim());
        return Result.ok(inspectionService.historyList(equipId, start, end));
    }

    @PostMapping("/inspection/task/generate")
    public Result<Map<String, Object>> generateInspectionTask() {
        return Result.ok(inspectionService.generateTasksForToday());
    }

    @GetMapping("/danger/list")
    public Result<List<RailwayHiddenDanger>> listDanger(RailwayHiddenDanger danger) {
        return Result.ok(hiddenDangerService.selectDangerList(danger));
    }

    @GetMapping("/danger/{dangerId}")
    public Result<RailwayHiddenDanger> detailDanger(@PathVariable Long dangerId) {
        RailwayHiddenDanger danger = hiddenDangerService.getById(dangerId);
        if (danger == null) {
            return Result.fail("隐患不存在");
        }
        return Result.ok(danger);
    }

    @PostMapping("/danger/delete/{dangerId}")
    public Result<Boolean> deleteDanger(@PathVariable Long dangerId) {
        return Result.ok(hiddenDangerService.removeById(dangerId));
    }

    @PostMapping("/training/plan")
    public Result<Object> createTrainingPlan(@RequestBody Map<String, Object> body) {
        String topic = body.get("topic") == null ? null : String.valueOf(body.get("topic")).trim();
        String trainingTime = body.get("trainingTime") == null ? null : String.valueOf(body.get("trainingTime")).trim();
        if (topic == null || topic.isBlank()) {
            return Result.fail("培训主题不能为空");
        }
        if (trainingTime == null || trainingTime.isBlank()) {
            return Result.fail("培训时间不能为空");
        }
        String location = body.get("location") == null ? null : String.valueOf(body.get("location")).trim();
        String lecturer = body.get("lecturer") == null ? null : String.valueOf(body.get("lecturer")).trim();
        String content = body.get("content") == null ? null : String.valueOf(body.get("content")).trim();
        Integer status = parseInteger(body.get("status"));
        int rows = trainingMapper.insertPlan(topic, trainingTime, location, lecturer, content, status == null ? 1 : status, "admin");
        return Result.ok(Map.of("status", rows > 0 ? "已创建" : "创建失败"));
    }

    @GetMapping("/training/plan/list")
    public Result<List<Map<String, Object>>> trainingPlanList() {
        return Result.ok(trainingMapper.planList());
    }

    @PostMapping("/training/signin")
    public Result<Object> trainingSignin(@RequestBody Map<String, Object> body) {
        Long planId = parseLong(body.get("planId"));
        Long userId = parseLong(body.get("userId"));
        if (planId == null || planId <= 0) {
            return Result.fail("培训计划不能为空");
        }
        if (userId == null || userId <= 0) {
            return Result.fail("签到用户不能为空");
        }
        if (safeCount(trainingMapper.countPlan(planId)) <= 0) {
            return Result.fail("培训计划不存在");
        }
        if (safeCount(trainingMapper.countActiveUser(userId)) <= 0) {
            return Result.fail("签到用户不存在或已停用");
        }
        try {
            trainingMapper.insertSignin(planId, userId, "admin");
            return Result.ok(Map.of("status", "已签到"));
        } catch (Exception ex) {
            return Result.fail("签到失败，可能重复签到");
        }
    }

    @GetMapping("/training/signin/list")
    public Result<List<Map<String, Object>>> trainingSigninList(@RequestParam(value = "planId", required = false) Long planId) {
        return Result.ok(trainingMapper.signinList(planId));
    }

    @PostMapping("/training/score")
    public Result<Object> trainingScore(@RequestBody Map<String, Object> body) {
        Long planId = parseLong(body.get("planId"));
        Long userId = parseLong(body.get("userId"));
        Double score = parseDouble(body.get("score"));
        if (planId == null || planId <= 0) {
            return Result.fail("培训计划不能为空");
        }
        if (userId == null || userId <= 0) {
            return Result.fail("成绩用户不能为空");
        }
        if (score == null || score < 0 || score > 100) {
            return Result.fail("成绩范围应为0-100");
        }
        if (safeCount(trainingMapper.countPlan(planId)) <= 0) {
            return Result.fail("培训计划不存在");
        }
        if (safeCount(trainingMapper.countActiveUser(userId)) <= 0) {
            return Result.fail("成绩用户不存在或已停用");
        }
        Integer qualified = score >= 60 ? 1 : 0;
        trainingMapper.upsertScore(planId, userId, score, qualified, "admin");
        return Result.ok(Map.of("status", "已录入", "qualified", qualified));
    }

    @GetMapping("/training/score/list")
    public Result<List<Map<String, Object>>> trainingScoreList(@RequestParam(value = "planId", required = false) Long planId) {
        return Result.ok(trainingMapper.scoreList(planId));
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Double parseDouble(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Long longOrDefault(Object value, Long defaultValue) {
        Long parsed = parseLong(value);
        return parsed == null ? defaultValue : parsed;
    }

    private long safeCount(Long value) {
        return value == null ? 0L : value;
    }
}
