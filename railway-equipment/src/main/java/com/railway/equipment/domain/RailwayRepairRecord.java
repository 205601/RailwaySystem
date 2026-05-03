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
@TableName("railway_repair_record")
public class RailwayRepairRecord extends BaseEntity {
    @TableId(value = "record_id", type = IdType.AUTO)
    private Long recordId;
    private Long requestId;
    private Long repairUserId;
    private String processDesc;
    private String replaceParts;
    private String result;
    private LocalDateTime repairTime;
    private Integer status;
}
