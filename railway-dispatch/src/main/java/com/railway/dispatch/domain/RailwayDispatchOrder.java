package com.railway.dispatch.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_dispatch_order")
public class RailwayDispatchOrder extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long orderId;
    private String orderNo;
    private String title;
    private Integer type;
    private String content;
    private Long draftUserId;
    private Long auditUserId;
    private LocalDateTime issueTime;
    private Integer status;
}
