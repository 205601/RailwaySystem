package com.railway.equipment.controller;

import com.railway.common.core.domain.Result;
import com.railway.equipment.service.RailwayScrapService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scrap")
@RequiredArgsConstructor
public class ScrapController {
    private final RailwayScrapService scrapService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(scrapService.scrapList());
    }

    @PostMapping("/apply")
    public Result<Map<String, Object>> apply(@RequestBody Map<String, Object> body) {
        return Result.ok(scrapService.applyScrap(body));
    }

    @PostMapping("/approve")
    public Result<Map<String, Object>> approve(@RequestBody Map<String, Object> body) {
        return Result.ok(scrapService.approveScrap(body));
    }
}
