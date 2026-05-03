package com.railway.equipment.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_repair_dispatch")
public class RailwayRepairDispatch extends BaseEntity {
    @TableId(value = "dispatch_id", type = IdType.AUTO)
    private Long dispatchId;
    private Long requestId;
    private Long dispatcherId;
    private Long repairUserId;
    private LocalDateTime expectFinishTime;
    private LocalDateTime dispatchTime;
    private Integer status;
}
