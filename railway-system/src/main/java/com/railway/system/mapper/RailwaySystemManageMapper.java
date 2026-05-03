package com.railway.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface RailwaySystemManageMapper {
    @Select("select role_id as roleId, role_name as roleName, role_code as roleCode, data_scope as dataScope, status from railway_role order by role_id")
    List<Map<String, Object>> roleList();

    @Insert("insert into railway_role(role_name, role_code, data_scope, status, create_by) "
            + "values(#{roleName}, #{roleCode}, #{dataScope}, #{status}, #{createBy})")
    int insertRole(@Param("roleName") String roleName, @Param("roleCode") String roleCode, @Param("dataScope") Integer dataScope,
                   @Param("status") Integer status, @Param("createBy") String createBy);

    @Update("update railway_role set role_name = #{roleName}, role_code = #{roleCode}, data_scope = #{dataScope}, status = #{status}, update_by = #{updateBy} where role_id = #{roleId}")
    int updateRole(@Param("roleId") Long roleId, @Param("roleName") String roleName, @Param("roleCode") String roleCode,
                   @Param("dataScope") Integer dataScope, @Param("status") Integer status, @Param("updateBy") String updateBy);

    @Update("update railway_role set status = #{status}, update_by = #{updateBy} where role_id = #{roleId}")
    int updateRoleStatus(@Param("roleId") Long roleId, @Param("status") Integer status, @Param("updateBy") String updateBy);

    @Delete("delete from railway_role where role_id = #{roleId}")
    int deleteRole(@Param("roleId") Long roleId);

    @Select("select count(1) from railway_user_role where role_id = #{roleId}")
    long countRoleUsers(@Param("roleId") Long roleId);

    @Select("select count(1) from railway_role where role_code = #{roleCode} and role_id <> ifnull(#{excludeRoleId}, -1)")
    long countRoleCodeDuplicate(@Param("roleCode") String roleCode, @Param("excludeRoleId") Long excludeRoleId);

    @Select("select dept_id as deptId, dept_name as deptName, parent_id as parentId, order_num as orderNum, leader, phone, email, status from railway_department order by parent_id, order_num, dept_id")
    List<Map<String, Object>> deptTree();

    @Insert("insert into railway_department(dept_name, parent_id, order_num, leader, phone, email, status, create_by) "
            + "values(#{deptName}, #{parentId}, #{orderNum}, #{leader}, #{phone}, #{email}, #{status}, #{createBy})")
    int insertDept(@Param("deptName") String deptName, @Param("parentId") Long parentId, @Param("orderNum") Integer orderNum,
                   @Param("leader") String leader, @Param("phone") String phone, @Param("email") String email,
                   @Param("status") Integer status, @Param("createBy") String createBy);

    @Update("update railway_department set dept_name = #{deptName}, parent_id = #{parentId}, order_num = #{orderNum}, leader = #{leader}, phone = #{phone}, email = #{email}, status = #{status}, update_by = #{updateBy} where dept_id = #{deptId}")
    int updateDept(@Param("deptId") Long deptId, @Param("deptName") String deptName, @Param("parentId") Long parentId,
                   @Param("orderNum") Integer orderNum, @Param("leader") String leader, @Param("phone") String phone,
                   @Param("email") String email, @Param("status") Integer status, @Param("updateBy") String updateBy);

    @Update("update railway_department set status = #{status}, update_by = #{updateBy} where dept_id = #{deptId}")
    int updateDeptStatus(@Param("deptId") Long deptId, @Param("status") Integer status, @Param("updateBy") String updateBy);

    @Delete("delete from railway_department where dept_id = #{deptId}")
    int deleteDept(@Param("deptId") Long deptId);

    @Select("select count(1) from railway_department where parent_id = #{deptId}")
    long countChildDept(@Param("deptId") Long deptId);

    @Select("select count(1) from railway_user where dept_id = #{deptId}")
    long countDeptUsers(@Param("deptId") Long deptId);

    @Select("select log_id as logId, username, ip, login_location as loginLocation, browser, os, status, message, login_time as loginTime from railway_login_log order by log_id desc limit 100")
    List<Map<String, Object>> loginLogs();

    @Select("select log_id as logId, title, business_type as businessType, method, oper_name as operName, oper_ip as operIp, status, oper_time as operTime, cost_time as costTime from railway_operation_log order by log_id desc limit 100")
    List<Map<String, Object>> operationLogs();

    @Select("select id, user_id as userId, username, ip, browser, os, login_time as loginTime, expire_time as expireTime from railway_online_user order by id desc limit 100")
    List<Map<String, Object>> onlineUsers();

    @Select("select cpu_usage as cpuUsage, memory_usage as memoryUsage, disk_usage as diskUsage, jvm_usage as jvmUsage, sample_time as sampleTime from railway_monitor_metric order by metric_id desc limit 1")
    Map<String, Object> latestMetric();

    @Select("select param_id as paramId, param_name as paramName, param_key as paramKey, param_value as paramValue, builtin, status from railway_system_param order by param_id")
    List<Map<String, Object>> paramList();

    @Select(
            "select 'railway_department' as tableName, count(1) as rowCount from railway_department " +
            "union all select 'railway_role' as tableName, count(1) as rowCount from railway_role " +
            "union all select 'railway_user' as tableName, count(1) as rowCount from railway_user " +
            "union all select 'railway_user_role' as tableName, count(1) as rowCount from railway_user_role " +
            "union all select 'railway_equipment' as tableName, count(1) as rowCount from railway_equipment " +
            "union all select 'railway_spare_part' as tableName, count(1) as rowCount from railway_spare_part " +
            "union all select 'railway_spare_io_record' as tableName, count(1) as rowCount from railway_spare_io_record " +
            "union all select 'railway_hidden_danger' as tableName, count(1) as rowCount from railway_hidden_danger " +
            "union all select 'railway_dispatch_order' as tableName, count(1) as rowCount from railway_dispatch_order " +
            "union all select 'railway_train_log' as tableName, count(1) as rowCount from railway_train_log " +
            "union all select 'railway_repair_request' as tableName, count(1) as rowCount from railway_repair_request " +
            "union all select 'railway_inspection_plan' as tableName, count(1) as rowCount from railway_inspection_plan " +
            "union all select 'railway_inspection_task' as tableName, count(1) as rowCount from railway_inspection_task " +
            "union all select 'railway_training_plan' as tableName, count(1) as rowCount from railway_training_plan " +
            "union all select 'railway_training_score' as tableName, count(1) as rowCount from railway_training_score")
    List<Map<String, Object>> databaseStats();

    @Delete("delete from railway_login_log")
    int cleanLoginLogs();

    @Delete("delete from railway_operation_log")
    int cleanOperationLogs();

    @Delete("delete from railway_online_user where id = #{id}")
    int kickOnlineUser(Long id);
}
