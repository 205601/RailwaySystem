package com.railway.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.railway.common.core.domain.BaseEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("railway_user")
public class RailwayUser extends BaseEntity {
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;
    private String username;
    private String password;
    private String nickname;
    private Long deptId;
    private String email;
    private String phone;
    private Integer gender;
    private String avatar;
    private Integer status;
    private LocalDateTime lastLoginTime;
}
