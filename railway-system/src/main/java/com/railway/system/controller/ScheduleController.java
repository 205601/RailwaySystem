package com.railway.system.controller;

import com.railway.common.core.domain.Result;
import com.railway.system.service.RailwayScheduleService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final RailwayScheduleService scheduleService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(value = "deptId", required = false) Long deptId,
                                                  @RequestParam(value = "shiftDate", required = false) String shiftDate) {
        return Result.ok(scheduleService.scheduleList(deptId, shiftDate));
    }

    @PostMapping("/add")
    public Result<Map<String, Object>> add(@RequestBody Map<String, Object> body) {
        return Result.ok(scheduleService.addSchedule(body));
    }

    @GetMapping("/log/list")
    public Result<List<Map<String, Object>>> logList(@RequestParam(value = "userId", required = false) Long userId) {
        return Result.ok(scheduleService.logList(userId));
    }

    @PostMapping("/log/submit")
    public Result<Map<String, Object>> submitLog(@RequestBody Map<String, Object> body) {
        return Result.ok(scheduleService.submitLog(body));
    }
}
