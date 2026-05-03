package com.railway.safety.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_inspection_plan")
public class RailwayInspectionPlan extends BaseEntity {
    @TableId(value = "plan_id", type = IdType.AUTO)
    private Long planId;
    private String planName;
    private Integer cycleType;
    private Integer cycleValue;
    private String route;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
}
