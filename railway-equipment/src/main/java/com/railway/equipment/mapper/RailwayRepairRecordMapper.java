package com.railway.equipment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.equipment.domain.RailwayRepairRecord;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Select;

public interface RailwayRepairRecordMapper extends BaseMapper<RailwayRepairRecord> {
    @Select("select r.record_id as recordId, r.request_id as requestId, rq.request_no as requestNo, "
            + "e.equip_no as equipNo, e.name as equipName, r.repair_user_id as repairUserId, "
            + "u.username as repairUserName, r.process_desc as processDesc, r.replace_parts as replaceParts, "
            + "r.result, r.repair_time as repairTime, r.status "
            + "from railway_repair_record r "
            + "left join railway_repair_request rq on rq.request_id = r.request_id "
            + "left join railway_equipment e on e.equip_id = rq.equip_id "
            + "left join railway_user u on u.user_id = r.repair_user_id "
            + "order by r.repair_time desc, r.record_id desc")
    List<Map<String, Object>> recordList();
}
