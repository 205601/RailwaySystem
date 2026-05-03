package com.railway.equipment.controller;

import com.railway.common.core.domain.Result;
import com.railway.equipment.service.RailwayRepairService;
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
@RequestMapping("/api/repair")
@RequiredArgsConstructor
public class RepairController {
    private final RailwayRepairService repairService;

    @GetMapping("/request/list")
    public Result<List<Map<String, Object>>> requestList(@RequestParam(value = "status", required = false) Integer status) {
        return Result.ok(repairService.requestList(status));
    }

    @PostMapping("/request")
    public Result<Map<String, Object>> createRequest(@RequestBody Map<String, Object> body) {
        return Result.ok(repairService.createRequest(body));
    }

    @GetMapping("/dispatch/list")
    public Result<List<Map<String, Object>>> dispatchList() {
        return Result.ok(repairService.dispatchList());
    }

    @PostMapping("/dispatch")
    public Result<Map<String, Object>> dispatch(@RequestBody Map<String, Object> body) {
        return Result.ok(repairService.dispatchRepair(body));
    }

    @GetMapping("/record/list")
    public Result<List<Map<String, Object>>> recordList() {
        return Result.ok(repairService.recordList());
    }

    @PostMapping("/record")
    public Result<Map<String, Object>> record(@RequestBody Map<String, Object> body) {
        return Result.ok(repairService.submitRecord(body));
    }
}
