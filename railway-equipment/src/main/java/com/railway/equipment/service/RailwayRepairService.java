package com.railway.equipment.service;

import java.util.List;
import java.util.Map;

public interface RailwayRepairService {
    List<Map<String, Object>> requestList(Integer status);

    Map<String, Object> createRequest(Map<String, Object> body);

    List<Map<String, Object>> dispatchList();

    Map<String, Object> dispatchRepair(Map<String, Object> body);

    List<Map<String, Object>> recordList();

    Map<String, Object> submitRecord(Map<String, Object> body);
}
