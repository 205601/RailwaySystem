package com.railway.system.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AuthRegisterMapper {
    @Select("select count(1) from railway_department where dept_id = #{deptId} and status = 1")
    long countDept(Long deptId);

    @Select("select count(1) from railway_role where role_id = #{roleId} and status = 1")
    long countRole(Long roleId);

    @Select("select dept_id as deptId, dept_name as deptName from railway_department where status = 1 order by parent_id, order_num, dept_id")
    List<Map<String, Object>> deptOptions();

    @Select("select role_id as roleId, role_name as roleName from railway_role where status = 1 order by role_id")
    List<Map<String, Object>> roleOptions();
}
