package com.railway.equipment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.equipment.domain.RailwaySpareIoRecord;
import com.railway.equipment.domain.RailwaySparePart;
import java.util.List;

public interface RailwaySparePartService extends IService<RailwaySparePart> {
    List<RailwaySparePart> selectPartList(RailwaySparePart part);
    List<RailwaySparePart> selectWarningPartList();
    List<RailwaySpareIoRecord> selectIoList(RailwaySpareIoRecord record);
    boolean changeStock(Long partId, Integer ioType, Integer quantity, Long operatorId, String bizNo);
    boolean cancelIoRecord(Long ioId, Long operatorId);
}
