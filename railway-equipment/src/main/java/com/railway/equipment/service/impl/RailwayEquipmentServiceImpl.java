package com.railway.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.common.exception.BusinessException;
import com.railway.equipment.domain.RailwayEquipment;
import com.railway.equipment.mapper.RailwayEquipmentMapper;
import com.railway.equipment.service.RailwayEquipmentService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RailwayEquipmentServiceImpl extends ServiceImpl<RailwayEquipmentMapper, RailwayEquipment> implements RailwayEquipmentService {

    @Override
    public List<RailwayEquipment> selectEquipmentList(RailwayEquipment equipment) {
        return list(buildQueryWrapper(equipment));
    }

    @Override
    public Map<String, Object> selectEquipmentPage(RailwayEquipment equipment, long pageNum, long pageSize) {
        Page<RailwayEquipment> page = new Page<>(pageNum, pageSize);
        Page<RailwayEquipment> result = page(page, buildQueryWrapper(equipment));
        return Map.of(
                "rows", result.getRecords(),
                "total", result.getTotal(),
                "pageNum", result.getCurrent(),
                "pageSize", result.getSize());
    }

    @Override
    public RailwayEquipment createEquipment(RailwayEquipment equipment, String operator) {
        if (!StringUtils.hasText(equipment.getEquipNo())) {
            throw new BusinessException("设备编号不能为空");
        }
        Long duplicate = lambdaQuery().eq(RailwayEquipment::getEquipNo, equipment.getEquipNo().trim()).count();
        if (duplicate != null && duplicate > 0) {
            throw new BusinessException("设备编号已存在");
        }
        equipment.setEquipNo(equipment.getEquipNo().trim());
        equipment.setCreateBy(operator);
        equipment.setCreateTime(LocalDateTime.now());
        if (equipment.getStatus() == null) {
            equipment.setStatus(1);
        }
        save(equipment);
        return equipment;
    }

    @Override
    public RailwayEquipment changeStatus(Long equipId, Integer status, String operator) {
        if (equipId == null || equipId <= 0) {
            throw new BusinessException("设备ID不能为空");
        }
        if (status == null || status < 1 || status > 4) {
            throw new BusinessException("设备状态非法");
        }
        RailwayEquipment current = getById(equipId);
        if (current == null) {
            throw new BusinessException("设备不存在");
        }
        RailwayEquipment update = new RailwayEquipment();
        update.setEquipId(equipId);
        update.setStatus(status);
        update.setUpdateBy(operator);
        update.setUpdateTime(LocalDateTime.now());
        updateById(update);
        return getById(equipId);
    }

    private LambdaQueryWrapper<RailwayEquipment> buildQueryWrapper(RailwayEquipment equipment) {
        LambdaQueryWrapper<RailwayEquipment> queryWrapper = new LambdaQueryWrapper<>();
        if (equipment != null) {
            if (StringUtils.hasText(equipment.getEquipNo())) {
                queryWrapper.like(RailwayEquipment::getEquipNo, equipment.getEquipNo().trim());
            }
            if (StringUtils.hasText(equipment.getName())) {
                queryWrapper.like(RailwayEquipment::getName, equipment.getName());
            }
            if (StringUtils.hasText(equipment.getType())) {
                queryWrapper.like(RailwayEquipment::getType, equipment.getType());
            }
            if (equipment.getStatus() != null) {
                queryWrapper.eq(RailwayEquipment::getStatus, equipment.getStatus());
            }
            if (equipment.getDeptId() != null) {
                queryWrapper.eq(RailwayEquipment::getDeptId, equipment.getDeptId());
            }
        }
        queryWrapper.orderByDesc(RailwayEquipment::getCreateTime);
        return queryWrapper;
    }
}
