package com.railway.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.equipment.domain.RailwaySpareIoRecord;
import com.railway.equipment.domain.RailwaySparePart;
import com.railway.equipment.mapper.RailwaySpareIoRecordMapper;
import com.railway.equipment.mapper.RailwaySparePartMapper;
import com.railway.equipment.service.RailwaySparePartService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class RailwaySparePartServiceImpl extends ServiceImpl<RailwaySparePartMapper, RailwaySparePart> implements RailwaySparePartService {

    private final RailwaySpareIoRecordMapper spareIoRecordMapper;

    @Override
    public List<RailwaySparePart> selectPartList(RailwaySparePart part) {
        LambdaQueryWrapper<RailwaySparePart> queryWrapper = new LambdaQueryWrapper<>();
        if (part != null) {
            if (StringUtils.hasText(part.getPartNo())) {
                queryWrapper.eq(RailwaySparePart::getPartNo, part.getPartNo());
            }
            if (StringUtils.hasText(part.getName())) {
                queryWrapper.like(RailwaySparePart::getName, part.getName());
            }
            if (part.getStatus() != null) {
                queryWrapper.eq(RailwaySparePart::getStatus, part.getStatus());
            }
        }
        return list(queryWrapper);
    }

    @Override
    public List<RailwaySparePart> selectWarningPartList() {
        LambdaQueryWrapper<RailwaySparePart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.apply("stock <= warning_threshold");
        queryWrapper.eq(RailwaySparePart::getStatus, 1);
        return list(queryWrapper);
    }

    @Override
    public List<RailwaySpareIoRecord> selectIoList(RailwaySpareIoRecord record) {
        LambdaQueryWrapper<RailwaySpareIoRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (record != null) {
            if (record.getPartId() != null) {
                queryWrapper.eq(RailwaySpareIoRecord::getPartId, record.getPartId());
            }
            if (record.getIoType() != null) {
                queryWrapper.eq(RailwaySpareIoRecord::getIoType, record.getIoType());
            }
            if (StringUtils.hasText(record.getBizNo())) {
                queryWrapper.like(RailwaySpareIoRecord::getBizNo, record.getBizNo());
            }
        }
        queryWrapper.orderByDesc(RailwaySpareIoRecord::getIoId);
        return spareIoRecordMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changeStock(Long partId, Integer ioType, Integer quantity, Long operatorId, String bizNo) {
        if (partId == null || ioType == null || quantity == null || quantity <= 0 || operatorId == null) {
            return false;
        }
        if (StringUtils.hasText(bizNo)) {
            RailwaySpareIoRecord existing = spareIoRecordMapper.selectOne(
                    new LambdaQueryWrapper<RailwaySpareIoRecord>().eq(RailwaySpareIoRecord::getBizNo, bizNo).last("limit 1"));
            if (existing != null) {
                return false;
            }
        }
        RailwaySparePart part = getById(partId);
        if (part == null) {
            return false;
        }
        int stock = part.getStock() == null ? 0 : part.getStock();
        if (ioType == 1) {
            stock += quantity;
        } else if (ioType == 2) {
            if (stock < quantity) {
                return false;
            }
            stock -= quantity;
        } else {
            return false;
        }
        part.setStock(stock);
        updateById(part);
        RailwaySpareIoRecord record = new RailwaySpareIoRecord();
        record.setPartId(partId);
        record.setIoType(ioType);
        record.setQuantity(quantity);
        record.setOperatorId(operatorId);
        record.setBizNo(bizNo);
        record.setIoTime(LocalDateTime.now());
        spareIoRecordMapper.insert(record);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelIoRecord(Long ioId, Long operatorId) {
        if (ioId == null || operatorId == null) {
            return false;
        }
        RailwaySpareIoRecord ioRecord = spareIoRecordMapper.selectById(ioId);
        if (ioRecord == null) {
            return false;
        }
        if (ioRecord.getBizNo() != null && ioRecord.getBizNo().startsWith("CANCEL-")) {
            return false;
        }
        Integer reverseType = ioRecord.getIoType() != null && ioRecord.getIoType() == 1 ? 2 : 1;
        String cancelBizNo = "CANCEL-" + ioRecord.getIoId() + "-" + System.currentTimeMillis();
        return changeStock(ioRecord.getPartId(), reverseType, ioRecord.getQuantity(), operatorId, cancelBizNo);
    }
}
