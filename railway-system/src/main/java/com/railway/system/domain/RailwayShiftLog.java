package com.railway.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_shift_log")
public class RailwayShiftLog extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private Long scheduleId;
    private Long userId;
    private Long handoverUserId;
    private String shiftContent;
    private Integer abnormalStatus;
    private LocalDateTime logTime;
}
