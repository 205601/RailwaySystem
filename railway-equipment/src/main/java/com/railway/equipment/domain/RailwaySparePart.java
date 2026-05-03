package com.railway.equipment.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_spare_part")
public class RailwaySparePart extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long partId;
    private String partNo;
    private String name;
    private String model;
    private Integer stock;
    private Integer warningThreshold;
    private String unit;
    private Integer status;
}
