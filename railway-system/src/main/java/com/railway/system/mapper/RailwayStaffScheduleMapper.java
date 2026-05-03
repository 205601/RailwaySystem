package com.railway.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.system.domain.RailwayStaffSchedule;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RailwayStaffScheduleMapper extends BaseMapper<RailwayStaffSchedule> {
    @Select("select s.schedule_id as scheduleId, s.user_id as userId, u.username, u.nickname, "
            + "s.dept_id as deptId, d.dept_name as deptName, s.shift_date as shiftDate, "
            + "s.shift_type as shiftType, s.status "
            + "from railway_staff_schedule s "
            + "left join railway_user u on u.user_id = s.user_id "
            + "left join railway_department d on d.dept_id = s.dept_id "
            + "where (#{deptId} is null or s.dept_id = #{deptId}) "
            + "and (#{shiftDate} is null or s.shift_date = #{shiftDate}) "
            + "order by s.shift_date desc, s.dept_id, s.shift_type")
    List<Map<String, Object>> scheduleList(@Param("deptId") Long deptId, @Param("shiftDate") String shiftDate);
}
