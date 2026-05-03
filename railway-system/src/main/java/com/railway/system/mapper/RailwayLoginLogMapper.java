package com.railway.system.mapper;

import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RailwayLoginLogMapper {
    @Insert("insert into railway_login_log(username, ip, status, message, login_time) values(#{username}, #{ip}, #{status}, #{message}, #{loginTime})")
    int insertLog(@Param("username") String username,
                  @Param("ip") String ip,
                  @Param("status") Integer status,
                  @Param("message") String message,
                  @Param("loginTime") LocalDateTime loginTime);
}
