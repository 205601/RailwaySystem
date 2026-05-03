package com.railway.system.controller;

import com.railway.common.core.domain.Result;
import com.railway.system.service.RailwayNoticeService;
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
@RequestMapping("/api/system/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final RailwayNoticeService noticeService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(value = "status", required = false) Integer status) {
        return Result.ok(noticeService.noticeList(status));
    }

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        return Result.ok(noticeService.createNotice(body));
    }

    @PostMapping("/{noticeId}/status/{status}")
    public Result<Map<String, Object>> status(@PathVariable Long noticeId,
                                              @PathVariable Integer status,
                                              @RequestBody(required = false) Map<String, Object> body) {
        String operatorName = body == null ? null : (body.get("operatorName") == null ? null : String.valueOf(body.get("operatorName")));
        return Result.ok(noticeService.updateStatus(noticeId, status, operatorName));
    }

    @PostMapping("/delete/{noticeId}")
    public Result<Map<String, Object>> delete(@PathVariable Long noticeId) {
        return Result.ok(noticeService.deleteNotice(noticeId));
    }
}
