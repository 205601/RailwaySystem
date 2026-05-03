package com.railway.report.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReportStatisticsMapper {
    @Select("select count(1) from railway_equipment")
    Long countEquipmentTotal();

    @Select("select count(1) from railway_equipment where status = 2")
    Long countFaultEquipment();

    @Select("select count(1) from railway_hidden_danger where status in (1,2,3)")
    Long countDangerPending();

    @Select("select count(1) from railway_user where status = 1")
    Long countStaffOnJob();

    @Select("select date_format(create_time, '%m-%d') as day, count(1) as value from railway_repair_request where create_time >= date_sub(now(), interval 6 day) group by date_format(create_time, '%m-%d') order by day")
    List<Map<String, Object>> repairTrend();

    @Select("select date_format(snapshot_date, '%m-%d') as day, equipment_fault as value from railway_dashboard_metric_snapshot order by snapshot_date desc limit 7")
    List<Map<String, Object>> faultTrendFromSnapshot();

    @Select("select case level when 1 then '一般' when 2 then '较大' when 3 then '重大' else '其他' end as name, count(1) as value from railway_hidden_danger group by level")
    List<Map<String, Object>> dangerLevelStat();

    @Select("select count(1) from railway_train_log where run_date = curdate()")
    Long countTodayTrainLogs();

    @Select("select count(1) from railway_repair_request where status in (1,2)")
    Long countPendingRepairs();

    @Select("select count(1) from railway_inspection_task where status in (1,2) and task_date < curdate()")
    Long countOverdueInspections();

    @Select("select count(1) from railway_spare_part where status = 1 and stock <= warning_threshold")
    Long countLowStockParts();

    @Select("select count(1) from railway_dispatch_order where status = 0")
    Long countDraftOrders();

    @Select("select danger_no as code, description as title, level, status, find_time as eventTime, '隐患' as source from railway_hidden_danger where status in (1,2,3) order by find_time desc limit 8")
    List<Map<String, Object>> riskAlerts();

    @Select("select part_no as code, concat(name, ' 库存低于阈值(', stock, '/', warning_threshold, ')') as title, 2 as level, 1 as status, ifnull(update_time, create_time) as eventTime, '备件' as source from railway_spare_part where status = 1 and stock <= warning_threshold order by ifnull(update_time, create_time) desc limit 6")
    List<Map<String, Object>> lowStockRiskAlerts();

    @Select("select request_no as code, fault_desc as title, urgency as level, status, report_time as eventTime, '报修' as source from railway_repair_request where status in (1,2) order by report_time desc limit 6")
    List<Map<String, Object>> pendingRepairRiskAlerts();

    @Select("select order_no as code, concat(title, '（待下达）') as title, 3 as level, status, create_time as eventTime, '调度' as source from railway_dispatch_order where status = 0 order by create_time desc limit 6")
    List<Map<String, Object>> draftOrderRiskAlerts();

    @Select("select training_finish_rate from railway_dashboard_metric_snapshot order by snapshot_date desc limit 1")
    Double latestTrainingFinishRate();
}
