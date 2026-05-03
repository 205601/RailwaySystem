package com.railway.safety.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.safety.domain.RailwayHiddenDanger;
import java.util.List;
import java.util.Map;

public interface RailwayHiddenDangerService extends IService<RailwayHiddenDanger> {
    List<RailwayHiddenDanger> selectDangerList(RailwayHiddenDanger danger);
    RailwayHiddenDanger registerDanger(RailwayHiddenDanger danger, Long operatorId);
    RailwayHiddenDanger assignDanger(Long dangerId, Map<String, Object> body, Long operatorId);
    RailwayHiddenDanger feedbackDanger(Long dangerId, Map<String, Object> body, Long operatorId);
    RailwayHiddenDanger acceptDanger(Long dangerId, Map<String, Object> body, Long operatorId);
    RailwayHiddenDanger updateDangerDeadline(Long dangerId, Map<String, Object> body, Long operatorId);
    Map<String, Object> escalateOverdueDangers(Long operatorId);
    Map<String, Object> dangerDashboard();
}
