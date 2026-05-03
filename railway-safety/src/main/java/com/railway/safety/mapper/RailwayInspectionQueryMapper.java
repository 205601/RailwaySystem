package com.railway.safety.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RailwayInspectionQueryMapper {
    @Select("select p.plan_id as planId, p.plan_name as planName, p.cycle_type as cycleType, p.cycle_value as cycleValue, p.route, p.start_date as startDate, p.end_date as endDate, "
            + "p.status, ifnull(t.taskCount, 0) as taskCount, ifnull(i.itemCount, 0) as itemCount "
            + "from railway_inspection_plan p "
            + "left join (select plan_id, count(1) as taskCount from railway_inspection_task group by plan_id) t on t.plan_id = p.plan_id "
            + "left join (select plan_id, count(1) as itemCount from railway_inspection_plan_item group by plan_id) i on i.plan_id = p.plan_id "
            + "order by p.plan_id desc")
    List<Map<String, Object>> planList();

    @Select("select t.task_id as taskId, t.task_no as taskNo, t.plan_id as planId, p.plan_name as planName, t.executor_id as executorId, t.task_date as taskDate, "
            + "t.start_time as startTime, t.end_time as endTime, t.status, t.abnormal_count as abnormalCount "
            + "from railway_inspection_task t "
            + "left join railway_inspection_plan p on p.plan_id = t.plan_id "
            + "where (#{executorId} is null or t.executor_id = #{executorId}) "
            + "and (#{status} is null or t.status = #{status}) "
            + "order by t.task_date desc, t.task_id desc")
    List<Map<String, Object>> taskList(@Param("executorId") Long executorId, @Param("status") Integer status);

    @Select("select i.item_id as itemId, i.plan_id as planId, i.equip_id as equipId, e.equip_no as equipNo, e.name as equipName, e.status as equipStatus, "
            + "i.check_item as checkItem, i.standard, i.sort "
            + "from railway_inspection_plan_item i "
            + "left join railway_equipment e on e.equip_id = i.equip_id "
            + "where i.plan_id = #{planId} order by i.sort asc, i.item_id asc")
    List<Map<String, Object>> planItems(@Param("planId") Long planId);

    @Select("select t.task_id as taskId, t.task_no as taskNo, t.task_date as taskDate, t.status as taskStatus, p.plan_name as planName, "
            + "i.item_id as itemId, i.check_item as checkItem, i.equip_id as equipId, e.equip_no as equipNo, e.name as equipName, "
            + "r.result, r.abnormal_desc as abnormalDesc, r.photo_url as photoUrl, r.danger_id as dangerId, r.create_time as resultTime "
            + "from railway_inspection_task t "
            + "left join railway_inspection_plan p on p.plan_id = t.plan_id "
            + "left join railway_inspection_plan_item i on i.plan_id = p.plan_id "
            + "left join railway_equipment e on e.equip_id = i.equip_id "
            + "left join railway_inspection_item_result r on r.task_id = t.task_id and r.item_id = i.item_id "
            + "where (#{equipId} is null or i.equip_id = #{equipId}) "
            + "and (#{startDate} is null or t.task_date >= #{startDate}) "
            + "and (#{endDate} is null or t.task_date <= #{endDate}) "
            + "and t.status = 3 "
            + "order by t.task_date desc, t.task_id desc, i.sort asc")
    List<Map<String, Object>> historyList(@Param("equipId") Long equipId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("select count(1) from railway_inspection_task where plan_id = #{planId} and task_date = #{taskDate}")
    Long countTaskByPlanDate(@Param("planId") Long planId, @Param("taskDate") LocalDate taskDate);

    @Select("select count(1) from railway_inspection_plan_item where plan_id = #{planId}")
    Long countPlanItems(@Param("planId") Long planId);

    @Select("select count(1) from railway_inspection_task where plan_id = #{planId} and task_date < #{taskDate} and status in (1, 2)")
    Long countUnfinishedTaskBeforeDate(@Param("planId") Long planId, @Param("taskDate") LocalDate taskDate);

    @Select("select t.executor_id from railway_inspection_task t where t.plan_id = #{planId} and t.executor_id is not null order by t.task_date desc, t.task_id desc limit 1")
    Long latestExecutorByPlan(@Param("planId") Long planId);

    @Select("select count(1) from railway_inspection_plan_item i left join railway_equipment e on e.equip_id = i.equip_id "
            + "where i.plan_id = #{planId} and i.equip_id is not null and ifnull(e.status, 1) <> 1")
    Long countNonNormalEquipment(@Param("planId") Long planId);
}
