package com.railway.system.service;

import java.util.List;
import java.util.Map;

public interface RailwayNoticeService {
    List<Map<String, Object>> noticeList(Integer status);
    Map<String, Object> createNotice(Map<String, Object> body);
    Map<String, Object> updateStatus(Long noticeId, Integer status, String operatorName);
    Map<String, Object> deleteNotice(Long noticeId);
}
