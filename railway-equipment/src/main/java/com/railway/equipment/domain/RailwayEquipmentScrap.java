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
@TableName("railway_equipment_scrap")
public class RailwayEquipmentScrap extends BaseEntity {
    @TableId(value = "scrap_id", type = IdType.AUTO)
    private Long scrapId;
    private Long equipId;
    private Long applyUserId;
    private LocalDateTime applyTime;
    private String reason;
    private Integer status;
    private Long approveUserId;
    private LocalDateTime approveTime;
}
