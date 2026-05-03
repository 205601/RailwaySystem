package com.railway.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.railway.system.domain.RailwayNotice;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RailwayNoticeMapper extends BaseMapper<RailwayNotice> {
    @Select("select n.notice_id as noticeId, n.title, n.content, n.level, n.publish_scope as publishScope, "
            + "n.publisher_id as publisherId, u.username as publisherName, n.publish_time as publishTime, n.status "
            + "from railway_notice n "
            + "left join railway_user u on u.user_id = n.publisher_id "
            + "where (#{status} is null or n.status = #{status}) "
            + "order by n.status asc, n.publish_time desc, n.notice_id desc")
    List<Map<String, Object>> noticeList(@Param("status") Integer status);
}
