package com.railway.safety.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RailwayOperationLogMapper {
    @Insert("insert into railway_operation_log(title, business_type, method, request_method, oper_name, oper_url, oper_ip, status, oper_time, cost_time, create_by) "
            + "values(#{title}, #{businessType}, #{method}, #{requestMethod}, #{operName}, #{operUrl}, #{operIp}, #{status}, now(), #{costTime}, #{createBy})")
    int insertLog(@Param("title") String title, @Param("businessType") Integer businessType, @Param("method") String method,
                  @Param("requestMethod") String requestMethod, @Param("operName") String operName, @Param("operUrl") String operUrl,
                  @Param("operIp") String operIp, @Param("status") Integer status, @Param("costTime") Long costTime,
                  @Param("createBy") String createBy);
}
