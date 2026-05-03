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
@TableName("railway_repair_request")
public class RailwayRepairRequest extends BaseEntity {
    @TableId(value = "request_id", type = IdType.AUTO)
    private Long requestId;
    private String requestNo;
    private Long equipId;
    private Long reportUserId;
    private String faultDesc;
    private Integer urgency;
    private LocalDateTime reportTime;
    private Integer status;
}
