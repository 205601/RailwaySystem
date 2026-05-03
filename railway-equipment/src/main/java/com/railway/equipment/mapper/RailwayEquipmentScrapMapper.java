package com.railway.equipment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.equipment.domain.RailwayEquipmentScrap;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Select;

public interface RailwayEquipmentScrapMapper extends BaseMapper<RailwayEquipmentScrap> {
    @Select("select s.scrap_id as scrapId, s.equip_id as equipId, e.equip_no as equipNo, e.name as equipName, "
            + "s.apply_user_id as applyUserId, au.username as applyUserName, s.apply_time as applyTime, "
            + "s.reason, s.status, s.approve_user_id as approveUserId, ap.username as approveUserName, "
            + "s.approve_time as approveTime "
            + "from railway_equipment_scrap s "
            + "left join railway_equipment e on e.equip_id = s.equip_id "
            + "left join railway_user au on au.user_id = s.apply_user_id "
            + "left join railway_user ap on ap.user_id = s.approve_user_id "
            + "order by s.apply_time desc, s.scrap_id desc")
    List<Map<String, Object>> scrapList();
}
