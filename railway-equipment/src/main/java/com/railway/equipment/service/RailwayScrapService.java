package com.railway.equipment.service;

import java.util.List;
import java.util.Map;

public interface RailwayScrapService {
    List<Map<String, Object>> scrapList();

    Map<String, Object> applyScrap(Map<String, Object> body);

    Map<String, Object> approveScrap(Map<String, Object> body);
}
