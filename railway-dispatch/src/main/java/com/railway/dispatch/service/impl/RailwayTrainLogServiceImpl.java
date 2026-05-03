package com.railway.dispatch.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.railway.dispatch.domain.RailwayTrainLog;
import com.railway.dispatch.mapper.RailwayTrainLogMapper;
import com.railway.dispatch.service.RailwayTrainLogService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RailwayTrainLogServiceImpl extends ServiceImpl<RailwayTrainLogMapper, RailwayTrainLog> implements RailwayTrainLogService {
    @Override
    public List<RailwayTrainLog> selectTrainLogList(RailwayTrainLog trainLog) {
        LambdaQueryWrapper<RailwayTrainLog> queryWrapper = new LambdaQueryWrapper<>();
        if (trainLog != null) {
            if (StringUtils.hasText(trainLog.getTrainNo())) {
                queryWrapper.like(RailwayTrainLog::getTrainNo, trainLog.getTrainNo());
            }
            if (StringUtils.hasText(trainLog.getStationName())) {
                queryWrapper.like(RailwayTrainLog::getStationName, trainLog.getStationName());
            }
            if (trainLog.getRunDate() != null) {
                queryWrapper.eq(RailwayTrainLog::getRunDate, trainLog.getRunDate());
            }
        }
        queryWrapper.orderByDesc(RailwayTrainLog::getRunDate).orderByDesc(RailwayTrainLog::getLogId);
        return list(queryWrapper);
    }
}
