package com.railway.safety.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_inspection_plan_item")
public class RailwayInspectionPlanItem extends BaseEntity {
    @TableId(value = "item_id", type = IdType.AUTO)
    private Long itemId;
    private Long planId;
    private Long equipId;
    private String checkItem;
    private String standard;
    private Integer sort;
}
