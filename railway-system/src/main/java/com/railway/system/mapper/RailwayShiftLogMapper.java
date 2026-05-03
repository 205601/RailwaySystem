package com.railway.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.system.domain.RailwayShiftLog;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RailwayShiftLogMapper extends BaseMapper<RailwayShiftLog> {
    @Select("select l.log_id as logId, l.schedule_id as scheduleId, s.shift_date as shiftDate, s.shift_type as shiftType, "
            + "l.user_id as userId, u1.username as userName, u1.nickname as userNickname, "
            + "l.handover_user_id as handoverUserId, u2.username as handoverUserName, u2.nickname as handoverUserNickname, "
            + "l.shift_content as shiftContent, l.abnormal_status as abnormalStatus, l.log_time as logTime "
            + "from railway_shift_log l "
            + "left join railway_staff_schedule s on s.schedule_id = l.schedule_id "
            + "left join railway_user u1 on u1.user_id = l.user_id "
            + "left join railway_user u2 on u2.user_id = l.handover_user_id "
            + "where (#{userId} is null or l.user_id = #{userId}) "
            + "order by l.log_time desc, l.log_id desc")
    List<Map<String, Object>> logList(@Param("userId") Long userId);
}
