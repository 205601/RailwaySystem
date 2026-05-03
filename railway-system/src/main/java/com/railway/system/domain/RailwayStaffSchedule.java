package com.railway.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDate;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_staff_schedule")
public class RailwayStaffSchedule extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long scheduleId;
    private Long userId;
    private Long deptId;
    private LocalDate shiftDate;
    private Integer shiftType;
    private Integer status;
}
