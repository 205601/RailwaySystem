package com.railway.equipment.controller;

import com.railway.common.core.domain.Result;
import com.railway.equipment.domain.RailwayEquipment;
import com.railway.equipment.domain.RailwaySpareIoRecord;
import com.railway.equipment.domain.RailwaySparePart;
import com.railway.equipment.service.RailwayEquipmentService;
import com.railway.equipment.service.RailwaySparePartService;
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
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
public class EquipmentController {

    private final RailwayEquipmentService equipmentService;
    private final RailwaySparePartService sparePartService;

    @GetMapping("/list")
    public Result<List<RailwayEquipment>> list(RailwayEquipment equipment) {
        return Result.ok(equipmentService.selectEquipmentList(equipment));
    }

    @GetMapping("/page")
    public Result<Map<String, Object>> page(RailwayEquipment equipment,
                                            @RequestParam(value = "pageNum", defaultValue = "1") Long pageNum,
                                            @RequestParam(value = "pageSize", defaultValue = "10") Long pageSize) {
        return Result.ok(equipmentService.selectEquipmentPage(equipment, pageNum, pageSize));
    }

    @PostMapping("/add")
    public Result<RailwayEquipment> add(@RequestBody RailwayEquipment equipment) {
        return Result.ok(equipmentService.createEquipment(equipment, "admin"));
    }

    @PostMapping("/update")
    public Result<RailwayEquipment> update(@RequestBody RailwayEquipment equipment) {
        equipmentService.updateById(equipment);
        return Result.ok(equipment);
    }

    @PostMapping("/delete/{equipId}")
    public Result<Boolean> delete(@PathVariable Long equipId) {
        return Result.ok(equipmentService.removeById(equipId));
    }

    @PostMapping("/{equipId}/status/{status}")
    public Result<RailwayEquipment> changeStatus(@PathVariable Long equipId, @PathVariable Integer status) {
        return Result.ok(equipmentService.changeStatus(equipId, status, "admin"));
    }

    @GetMapping("/spare/list")
    public Result<List<RailwaySparePart>> spareList(RailwaySparePart part) {
        return Result.ok(sparePartService.selectPartList(part));
    }

    @GetMapping("/spare/warning/list")
    public Result<List<RailwaySparePart>> warningList() {
        return Result.ok(sparePartService.selectWarningPartList());
    }

    @GetMapping("/spare/{partId}")
    public Result<RailwaySparePart> spareDetail(@PathVariable Long partId) {
        RailwaySparePart part = sparePartService.getById(partId);
        if (part == null) {
            return Result.fail("备件不存在");
        }
        return Result.ok(part);
    }

    @PostMapping("/spare/add")
    public Result<RailwaySparePart> addSpare(@RequestBody RailwaySparePart part) {
        sparePartService.save(part);
        return Result.ok(part);
    }

    @PostMapping("/spare/update")
    public Result<RailwaySparePart> updateSpare(@RequestBody RailwaySparePart part) {
        sparePartService.updateById(part);
        return Result.ok(part);
    }

    @PostMapping("/spare/delete/{partId}")
    public Result<Boolean> deleteSpare(@PathVariable Long partId) {
        return Result.ok(sparePartService.removeById(partId));
    }

    @PostMapping("/spare/io")
    public Result<Object> spareIo(@RequestBody Map<String, Object> body) {
        Long partId = parseLong(body.get("partId"));
        Integer ioType = parseInteger(body.get("ioType"));
        Integer quantity = parseInteger(body.get("quantity"));
        Long operatorId = parseLong(body.get("operatorId"));
        String bizNo = body.get("bizNo") == null ? null : String.valueOf(body.get("bizNo")).trim();
        if (partId == null || partId <= 0) {
            return Result.fail("请选择有效备件");
        }
        if (ioType == null || (ioType != 1 && ioType != 2)) {
            return Result.fail("出入库类型错误");
        }
        if (quantity == null || quantity <= 0) {
            return Result.fail("出入库数量必须大于0");
        }
        if (operatorId == null || operatorId <= 0) {
            return Result.fail("操作人不能为空");
        }
        RailwaySparePart part = sparePartService.getById(partId);
        if (part == null) {
            return Result.fail("备件不存在");
        }
        if (part.getStatus() != null && part.getStatus() != 1) {
            return Result.fail("备件状态不可用");
        }
        int stock = part.getStock() == null ? 0 : part.getStock();
        if (ioType == 2 && stock < quantity) {
            return Result.fail("库存不足，当前库存：" + stock);
        }
        if (bizNo == null || bizNo.isBlank()) {
            bizNo = (ioType == 1 ? "IN-" : "OUT-") + System.currentTimeMillis();
        }
        boolean success = sparePartService.changeStock(partId, ioType, quantity, operatorId, bizNo);
        if (!success) {
            return Result.fail("库存更新失败，可能业务单号重复或参数异常");
        }
        return Result.ok(Map.of("success", true, "bizNo", bizNo));
    }

    @GetMapping("/spare/io/list")
    public Result<List<RailwaySpareIoRecord>> spareIoList(RailwaySpareIoRecord ioRecord) {
        return Result.ok(sparePartService.selectIoList(ioRecord));
    }

    @PostMapping("/spare/io/cancel/{ioId}")
    public Result<Boolean> cancelSpareIo(@PathVariable Long ioId, @RequestBody Map<String, Object> body) {
        Long operatorId = parseLong(body.get("operatorId"));
        return Result.ok(sparePartService.cancelIoRecord(ioId, operatorId));
    }

    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }
}
