package com.railway.equipment.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.equipment.domain.RailwayEquipment;
import java.util.List;
import java.util.Map;

public interface RailwayEquipmentService extends IService<RailwayEquipment> {
    List<RailwayEquipment> selectEquipmentList(RailwayEquipment equipment);
    Map<String, Object> selectEquipmentPage(RailwayEquipment equipment, long pageNum, long pageSize);
    RailwayEquipment createEquipment(RailwayEquipment equipment, String operator);
    RailwayEquipment changeStatus(Long equipId, Integer status, String operator);
}
