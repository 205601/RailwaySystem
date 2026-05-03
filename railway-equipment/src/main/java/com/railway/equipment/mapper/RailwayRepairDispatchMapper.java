package com.railway.equipment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.equipment.domain.RailwayRepairDispatch;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Select;

public interface RailwayRepairDispatchMapper extends BaseMapper<RailwayRepairDispatch> {
    @Select("select d.dispatch_id as dispatchId, d.request_id as requestId, r.request_no as requestNo, "
            + "e.equip_no as equipNo, e.name as equipName, d.dispatcher_id as dispatcherId, "
            + "du.username as dispatcherName, d.repair_user_id as repairUserId, ru.username as repairUserName, "
            + "d.expect_finish_time as expectFinishTime, d.dispatch_time as dispatchTime, d.status "
            + "from railway_repair_dispatch d "
            + "left join railway_repair_request r on r.request_id = d.request_id "
            + "left join railway_equipment e on e.equip_id = r.equip_id "
            + "left join railway_user du on du.user_id = d.dispatcher_id "
            + "left join railway_user ru on ru.user_id = d.repair_user_id "
            + "order by d.dispatch_time desc, d.dispatch_id desc")
    List<Map<String, Object>> dispatchList();
}
