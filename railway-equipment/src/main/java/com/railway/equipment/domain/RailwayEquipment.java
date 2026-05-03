package com.railway.equipment.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_equipment")
public class RailwayEquipment extends BaseEntity {
    @TableId(value = "equip_id", type = IdType.AUTO)
    private Long equipId;
    private String equipNo;
    private String name;
    private String type;
    private String model;
    private String manufacturer;
    private Long deptId;
    private String location;
    private Integer status;
}
