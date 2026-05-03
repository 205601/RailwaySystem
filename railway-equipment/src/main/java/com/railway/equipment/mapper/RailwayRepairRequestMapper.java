package com.railway.equipment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.equipment.domain.RailwayRepairRequest;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RailwayRepairRequestMapper extends BaseMapper<RailwayRepairRequest> {
    @Select("select r.request_id as requestId, r.request_no as requestNo, r.equip_id as equipId, "
            + "e.equip_no as equipNo, e.name as equipName, r.report_user_id as reportUserId, "
            + "u.username as reportUsername, r.fault_desc as faultDesc, r.urgency, r.report_time as reportTime, "
            + "r.status "
            + "from railway_repair_request r "
            + "left join railway_equipment e on e.equip_id = r.equip_id "
            + "left join railway_user u on u.user_id = r.report_user_id "
            + "where (#{status} is null or r.status = #{status}) "
            + "order by r.report_time desc, r.request_id desc")
    List<Map<String, Object>> requestList(@Param("status") Integer status);
}
