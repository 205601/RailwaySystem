package com.railway.equipment.service.impl;

import com.railway.common.exception.BusinessException;
import com.railway.equipment.domain.RailwayEquipment;
import com.railway.equipment.domain.RailwayEquipmentScrap;
import com.railway.equipment.mapper.RailwayEquipmentMapper;
import com.railway.equipment.mapper.RailwayEquipmentScrapMapper;
import com.railway.equipment.service.RailwayScrapService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RailwayScrapServiceImpl implements RailwayScrapService {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RailwayEquipmentScrapMapper scrapMapper;
    private final RailwayEquipmentMapper equipmentMapper;

    public RailwayScrapServiceImpl(RailwayEquipmentScrapMapper scrapMapper, RailwayEquipmentMapper equipmentMapper) {
        this.scrapMapper = scrapMapper;
        this.equipmentMapper = equipmentMapper;
    }

    @Override
    public List<Map<String, Object>> scrapList() {
        return scrapMapper.scrapList();
    }

    @Override
    public Map<String, Object> applyScrap(Map<String, Object> body) {
        Long equipId = longValue(body.get("equipId"));
        Long applyUserId = longValue(body.get("applyUserId"));
        String reason = str(body.get("reason"));
        if (equipId == null || equipId <= 0) {
            throw new BusinessException("设备不能为空");
        }
        if (applyUserId == null || applyUserId <= 0) {
            throw new BusinessException("申请人不能为空");
        }
        if (!StringUtils.hasText(reason)) {
            throw new BusinessException("报废原因不能为空");
        }
        RailwayEquipmentScrap scrap = new RailwayEquipmentScrap();
        scrap.setEquipId(equipId);
        scrap.setApplyUserId(applyUserId);
        scrap.setApplyTime(parseDateTime(body.get("applyTime")));
        scrap.setReason(reason.trim());
        scrap.setStatus(1);
        scrap.setCreateBy(operatorName(body));
        scrap.setCreateTime(LocalDateTime.now());
        scrapMapper.insert(scrap);
        return Map.of("scrapId", scrap.getScrapId(), "status", "已提交");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> approveScrap(Map<String, Object> body) {
        Long scrapId = longValue(body.get("scrapId"));
        Integer status = intValue(body.get("status"));
        Long approveUserId = longValue(body.get("approveUserId"));
        if (scrapId == null || scrapId <= 0) {
            throw new BusinessException("报废单不能为空");
        }
        if (status == null || (status != 2 && status != 3)) {
            throw new BusinessException("审批状态不正确");
        }
        if (approveUserId == null || approveUserId <= 0) {
            throw new BusinessException("审批人不能为空");
        }
        RailwayEquipmentScrap scrap = scrapMapper.selectById(scrapId);
        if (scrap == null) {
            throw new BusinessException("报废单不存在");
        }
        if (scrap.getStatus() != null && scrap.getStatus() != 1) {
            throw new BusinessException("报废单已处理");
        }
        RailwayEquipmentScrap update = new RailwayEquipmentScrap();
        update.setScrapId(scrapId);
        update.setStatus(status);
        update.setApproveUserId(approveUserId);
        update.setApproveTime(parseDateTime(body.get("approveTime")));
        update.setUpdateBy(operatorName(body));
        update.setUpdateTime(LocalDateTime.now());
        scrapMapper.updateById(update);
        if (status == 2) {
            RailwayEquipment equipUpdate = new RailwayEquipment();
            equipUpdate.setEquipId(scrap.getEquipId());
            equipUpdate.setStatus(4);
            equipUpdate.setUpdateBy(operatorName(body));
            equipUpdate.setUpdateTime(LocalDateTime.now());
            equipmentMapper.updateById(equipUpdate);
        }
        return Map.of("status", status == 2 ? "已通过" : "已驳回");
    }

    private LocalDateTime parseDateTime(Object value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        String text = String.valueOf(value).trim();
        if (!StringUtils.hasText(text)) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(text, DATE_TIME);
        } catch (Exception ex) {
            try {
                return LocalDateTime.parse(text);
            } catch (Exception inner) {
                return LocalDateTime.now();
            }
        }
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer intValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private String operatorName(Map<String, Object> body) {
        String name = str(body.get("operatorName"));
        if (StringUtils.hasText(name)) {
            return name;
        }
        return "admin";
    }
}
