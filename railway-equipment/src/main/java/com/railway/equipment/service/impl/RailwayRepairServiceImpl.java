package com.railway.equipment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railway.common.exception.BusinessException;
import com.railway.equipment.domain.RailwayRepairDispatch;
import com.railway.equipment.domain.RailwayRepairRecord;
import com.railway.equipment.domain.RailwayRepairRequest;
import com.railway.equipment.mapper.RailwayRepairDispatchMapper;
import com.railway.equipment.mapper.RailwayRepairRecordMapper;
import com.railway.equipment.mapper.RailwayRepairRequestMapper;
import com.railway.equipment.service.RailwayRepairService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class RailwayRepairServiceImpl implements RailwayRepairService {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RailwayRepairRequestMapper requestMapper;
    private final RailwayRepairDispatchMapper dispatchMapper;
    private final RailwayRepairRecordMapper recordMapper;

    public RailwayRepairServiceImpl(RailwayRepairRequestMapper requestMapper,
                                    RailwayRepairDispatchMapper dispatchMapper,
                                    RailwayRepairRecordMapper recordMapper) {
        this.requestMapper = requestMapper;
        this.dispatchMapper = dispatchMapper;
        this.recordMapper = recordMapper;
    }

    @Override
    public List<Map<String, Object>> requestList(Integer status) {
        return requestMapper.requestList(status);
    }

    @Override
    public Map<String, Object> createRequest(Map<String, Object> body) {
        Long equipId = longValue(body.get("equipId"));
        Long reportUserId = longValue(body.get("reportUserId"));
        String faultDesc = str(body.get("faultDesc"));
        if (equipId == null || equipId <= 0) {
            throw new BusinessException("设备不能为空");
        }
        if (reportUserId == null || reportUserId <= 0) {
            throw new BusinessException("报修人不能为空");
        }
        if (!StringUtils.hasText(faultDesc)) {
            throw new BusinessException("故障描述不能为空");
        }
        RailwayRepairRequest request = new RailwayRepairRequest();
        request.setEquipId(equipId);
        request.setReportUserId(reportUserId);
        request.setFaultDesc(faultDesc.trim());
        request.setUrgency(intValue(body.get("urgency")) == null ? 1 : intValue(body.get("urgency")));
        request.setReportTime(parseDateTime(body.get("reportTime")));
        request.setStatus(1);
        request.setRequestNo(resolveRequestNo(str(body.get("requestNo"))));
        request.setCreateBy(operatorName(body));
        request.setCreateTime(LocalDateTime.now());
        requestMapper.insert(request);
        return Map.of("requestId", request.getRequestId(), "requestNo", request.getRequestNo());
    }

    @Override
    public List<Map<String, Object>> dispatchList() {
        return dispatchMapper.dispatchList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> dispatchRepair(Map<String, Object> body) {
        Long requestId = longValue(body.get("requestId"));
        Long dispatcherId = longValue(body.get("dispatcherId"));
        Long repairUserId = longValue(body.get("repairUserId"));
        if (requestId == null || requestId <= 0) {
            throw new BusinessException("报修单不能为空");
        }
        if (dispatcherId == null || dispatcherId <= 0) {
            throw new BusinessException("调度人不能为空");
        }
        if (repairUserId == null || repairUserId <= 0) {
            throw new BusinessException("检修人不能为空");
        }
        RailwayRepairRequest request = requestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("报修单不存在");
        }
        if (request.getStatus() != null && request.getStatus() >= 3) {
            throw new BusinessException("报修单已完成或关闭");
        }
        RailwayRepairDispatch dispatch = new RailwayRepairDispatch();
        dispatch.setRequestId(requestId);
        dispatch.setDispatcherId(dispatcherId);
        dispatch.setRepairUserId(repairUserId);
        dispatch.setExpectFinishTime(parseDateTime(body.get("expectFinishTime")));
        dispatch.setDispatchTime(parseDateTime(body.get("dispatchTime")));
        dispatch.setStatus(intValue(body.get("status")) == null ? 1 : intValue(body.get("status")));
        dispatch.setCreateBy(operatorName(body));
        dispatch.setCreateTime(LocalDateTime.now());
        dispatchMapper.insert(dispatch);
        RailwayRepairRequest update = new RailwayRepairRequest();
        update.setRequestId(requestId);
        update.setStatus(2);
        update.setUpdateBy(operatorName(body));
        update.setUpdateTime(LocalDateTime.now());
        requestMapper.updateById(update);
        return Map.of("dispatchId", dispatch.getDispatchId(), "status", "已派工");
    }

    @Override
    public List<Map<String, Object>> recordList() {
        return recordMapper.recordList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> submitRecord(Map<String, Object> body) {
        Long requestId = longValue(body.get("requestId"));
        Long repairUserId = longValue(body.get("repairUserId"));
        if (requestId == null || requestId <= 0) {
            throw new BusinessException("报修单不能为空");
        }
        if (repairUserId == null || repairUserId <= 0) {
            throw new BusinessException("检修人不能为空");
        }
        RailwayRepairRequest request = requestMapper.selectById(requestId);
        if (request == null) {
            throw new BusinessException("报修单不存在");
        }
        RailwayRepairRecord record = new RailwayRepairRecord();
        record.setRequestId(requestId);
        record.setRepairUserId(repairUserId);
        record.setProcessDesc(str(body.get("processDesc")));
        record.setReplaceParts(str(body.get("replaceParts")));
        record.setResult(str(body.get("result")));
        record.setRepairTime(parseDateTime(body.get("repairTime")));
        record.setStatus(intValue(body.get("status")) == null ? 1 : intValue(body.get("status")));
        record.setCreateBy(operatorName(body));
        record.setCreateTime(LocalDateTime.now());
        recordMapper.insert(record);
        RailwayRepairRequest update = new RailwayRepairRequest();
        update.setRequestId(requestId);
        update.setStatus(3);
        update.setUpdateBy(operatorName(body));
        update.setUpdateTime(LocalDateTime.now());
        requestMapper.updateById(update);
        return Map.of("recordId", record.getRecordId(), "status", "已完成");
    }

    private String resolveRequestNo(String requestNo) {
        if (!StringUtils.hasText(requestNo)) {
            return "REP-" + System.currentTimeMillis();
        }
        String trimmed = requestNo.trim();
        Long count = requestMapper.selectCount(new LambdaQueryWrapper<RailwayRepairRequest>()
                .eq(RailwayRepairRequest::getRequestNo, trimmed));
        if (count != null && count > 0) {
            return trimmed + "-" + System.currentTimeMillis();
        }
        return trimmed;
    }

    private LocalDateTime parseDateTime(Object value) {
        if (value == null) {
            return LocalDateTime.now();
        }
        String text = String.valueOf(value).trim();
        if (!StringUtils.hasText(text)) {
            return LocalDateTime.now();
        }
        try {
            return LocalDateTime.parse(text, DATE_TIME);
        } catch (Exception ex) {
            try {
                return LocalDateTime.parse(text);
            } catch (Exception inner) {
                return LocalDateTime.now();
            }
        }
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer intValue(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private String operatorName(Map<String, Object> body) {
        String name = str(body.get("operatorName"));
        if (StringUtils.hasText(name)) {
            return name;
        }
        return "admin";
    }
}
