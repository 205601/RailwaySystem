package com.railway.dispatch.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.railway.dispatch.domain.RailwayTrainLog;
import java.util.List;

public interface RailwayTrainLogService extends IService<RailwayTrainLog> {
    List<RailwayTrainLog> selectTrainLogList(RailwayTrainLog trainLog);
}
