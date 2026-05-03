package com.railway.safety.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.safety.domain.RailwayHiddenDanger;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RailwayHiddenDangerMapper extends BaseMapper<RailwayHiddenDanger> {
    @Insert("insert into railway_hidden_danger(danger_no, source_type, equip_id, finder_id, find_time, location, description, level, status, "
            + "create_by, create_time, update_by, update_time, remark) "
            + "values(#{dangerNo}, #{sourceType}, #{equipId}, #{finderId}, #{findTime}, #{location}, #{description}, #{level}, #{status}, "
            + "#{createBy}, #{createTime}, #{updateBy}, #{updateTime}, #{remark})")
    int insertWithDangerNo(RailwayHiddenDanger danger);
}
