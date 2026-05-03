package com.railway.dispatch.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_train_log")
public class RailwayTrainLog extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private String trainNo;
    private String stationName;
    private LocalDateTime arriveTime;
    private LocalDateTime departTime;
    private String trackNo;
    private Long operatorId;
    private LocalDate runDate;
}
