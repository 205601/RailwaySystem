package com.railway.dispatch.controller;

import com.railway.common.core.domain.Result;
import com.railway.dispatch.domain.RailwayDispatchOrder;
import com.railway.dispatch.domain.RailwayTrainLog;
import com.railway.dispatch.service.RailwayDispatchOrderService;
import com.railway.dispatch.service.RailwayTrainLogService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final RailwayDispatchOrderService dispatchOrderService;
    private final RailwayTrainLogService trainLogService;

    @PostMapping("/order/create")
    public Result<RailwayDispatchOrder> create(@RequestBody RailwayDispatchOrder order) {
        if (order.getStatus() == null) {
            order.setStatus(0);
        }
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()) {
            order.setOrderNo("DISP-" + System.currentTimeMillis());
        }
        dispatchOrderService.save(order);
        return Result.ok(order);
    }

    @PostMapping("/order/draft")
    public Result<RailwayDispatchOrder> draft(@RequestBody RailwayDispatchOrder order) {
        order.setStatus(0);
        if (order.getOrderNo() == null || order.getOrderNo().isBlank()) {
            order.setOrderNo("DISP-" + System.currentTimeMillis());
        }
        dispatchOrderService.save(order);
        return Result.ok(order);
    }

    @PostMapping("/order/{orderId}/audit")
    public Result<RailwayDispatchOrder> audit(@PathVariable Long orderId, @RequestBody RailwayDispatchOrder order) {
        RailwayDispatchOrder current = dispatchOrderService.getById(orderId);
        if (current == null) {
            return Result.fail("调度命令不存在");
        }
        if (current.getStatus() == null || current.getStatus() != 0) {
            return Result.fail("仅草稿状态允许下达");
        }
        order.setOrderId(orderId);
        order.setStatus(1);
        order.setIssueTime(LocalDateTime.now());
        dispatchOrderService.updateById(order);
        return Result.ok(dispatchOrderService.getById(orderId));
    }

    @PostMapping("/order/{orderId}/feedback")
    public Result<RailwayDispatchOrder> feedback(@PathVariable Long orderId, @RequestBody Map<String, Object> body) {
        RailwayDispatchOrder current = dispatchOrderService.getById(orderId);
        if (current == null) {
            return Result.fail("调度命令不存在");
        }
        current.setStatus(2);
        if (body.get("remark") != null) {
            current.setRemark(String.valueOf(body.get("remark")));
        }
        dispatchOrderService.updateById(current);
        return Result.ok(current);
    }

    @GetMapping("/order/list")
    public Result<List<RailwayDispatchOrder>> orderList(RailwayDispatchOrder order) {
        return Result.ok(dispatchOrderService.selectOrderList(order));
    }

    @GetMapping("/order/{orderId}")
    public Result<RailwayDispatchOrder> detail(@PathVariable Long orderId) {
        RailwayDispatchOrder order = dispatchOrderService.getById(orderId);
        if (order == null) {
            return Result.fail("调度命令不存在");
        }
        return Result.ok(order);
    }

    @PostMapping("/order/update")
    public Result<RailwayDispatchOrder> update(@RequestBody RailwayDispatchOrder order) {
        if (order.getOrderId() == null) {
            return Result.fail("缺少命令ID");
        }
        dispatchOrderService.updateById(order);
        return Result.ok(dispatchOrderService.getById(order.getOrderId()));
    }

    @PostMapping("/order/delete/{orderId}")
    public Result<Boolean> delete(@PathVariable Long orderId) {
        return Result.ok(dispatchOrderService.removeById(orderId));
    }

    @PostMapping("/train-log")
    public Result<RailwayTrainLog> addTrainLog(@RequestBody RailwayTrainLog trainLog) {
        if (trainLog.getRunDate() == null) {
            trainLog.setRunDate(LocalDate.now());
        }
        trainLogService.save(trainLog);
        return Result.ok(trainLog);
    }

    @GetMapping("/train-log/list")
    public Result<List<RailwayTrainLog>> trainLogList(RailwayTrainLog trainLog) {
        return Result.ok(trainLogService.selectTrainLogList(trainLog));
    }

    @PostMapping("/train-log/delete/{logId}")
    public Result<Boolean> deleteTrainLog(@PathVariable Long logId) {
        return Result.ok(trainLogService.removeById(logId));
    }
}
