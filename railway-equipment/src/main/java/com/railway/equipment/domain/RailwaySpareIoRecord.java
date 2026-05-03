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
@TableName("railway_spare_io_record")
public class RailwaySpareIoRecord extends BaseEntity {
    @TableId(value = "io_id", type = IdType.AUTO)
    private Long ioId;
    private Long partId;
    private Integer ioType;
    private Integer quantity;
    private Long operatorId;
    private LocalDateTime ioTime;
    private String bizNo;
}
