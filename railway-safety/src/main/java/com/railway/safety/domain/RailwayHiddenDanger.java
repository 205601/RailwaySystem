package com.railway.safety.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_hidden_danger")
public class RailwayHiddenDanger extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long dangerId;
    private String dangerNo;
    private Integer sourceType;
    private Long equipId;
    private Long finderId;
    private LocalDateTime findTime;
    private String location;
    private String description;
    private Integer level;
    private Long dutyDeptId;
    private Long dutyPersonId;
    private LocalDate deadline;
    private String rectifyMeasure;
    private LocalDateTime rectifyFeedbackTime;
    private Long acceptUserId;
    private LocalDateTime acceptTime;
    private String acceptOpinion;
    private Integer status;
}
