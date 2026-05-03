package com.railway.safety.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_inspection_item_result")
public class RailwayInspectionItemResult extends BaseEntity {
    @TableId(value = "result_id", type = IdType.AUTO)
    private Long resultId;
    private Long taskId;
    private Long itemId;
    private Integer result;
    private String abnormalDesc;
    private String photoUrl;
    private Long dangerId;
}
