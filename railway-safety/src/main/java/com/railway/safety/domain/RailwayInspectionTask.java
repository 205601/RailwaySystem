package com.railway.safety.domain;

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
@TableName("railway_inspection_task")
public class RailwayInspectionTask extends BaseEntity {
    @TableId(value = "task_id", type = IdType.AUTO)
    private Long taskId;
    private String taskNo;
    private Long planId;
    private Long executorId;
    private LocalDate taskDate;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
    private Integer abnormalCount;
}
