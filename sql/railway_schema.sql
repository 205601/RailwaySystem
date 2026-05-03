SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `railway_shift_log`;
DROP TABLE IF EXISTS `railway_staff_schedule`;
DROP TABLE IF EXISTS `railway_notice`;
DROP TABLE IF EXISTS `railway_report_export`;
DROP TABLE IF EXISTS `railway_dashboard_metric_snapshot`;
DROP TABLE IF EXISTS `railway_training_score`;
DROP TABLE IF EXISTS `railway_training_signin`;
DROP TABLE IF EXISTS `railway_training_plan`;
DROP TABLE IF EXISTS `railway_train_log`;
DROP TABLE IF EXISTS `railway_dispatch_feedback`;
DROP TABLE IF EXISTS `railway_dispatch_order`;
DROP TABLE IF EXISTS `railway_spare_io_record`;
DROP TABLE IF EXISTS `railway_spare_part`;
DROP TABLE IF EXISTS `railway_repair_acceptance`;
DROP TABLE IF EXISTS `railway_repair_record`;
DROP TABLE IF EXISTS `railway_repair_dispatch`;
DROP TABLE IF EXISTS `railway_repair_request`;
DROP TABLE IF EXISTS `railway_inspection_item_result`;
DROP TABLE IF EXISTS `railway_inspection_task`;
DROP TABLE IF EXISTS `railway_inspection_plan_item`;
DROP TABLE IF EXISTS `railway_inspection_plan`;
DROP TABLE IF EXISTS `railway_hidden_danger`;
DROP TABLE IF EXISTS `railway_equipment_scrap`;
DROP TABLE IF EXISTS `railway_equipment`;
DROP TABLE IF EXISTS `railway_dict_data`;
DROP TABLE IF EXISTS `railway_dict_type`;
DROP TABLE IF EXISTS `railway_system_param`;
DROP TABLE IF EXISTS `railway_monitor_metric`;
DROP TABLE IF EXISTS `railway_online_user`;
DROP TABLE IF EXISTS `railway_operation_log`;
DROP TABLE IF EXISTS `railway_login_log`;
DROP TABLE IF EXISTS `railway_role_permission`;
DROP TABLE IF EXISTS `railway_user_role`;
DROP TABLE IF EXISTS `railway_permission`;
DROP TABLE IF EXISTS `railway_role`;
DROP TABLE IF EXISTS `railway_user`;
DROP TABLE IF EXISTS `railway_department`;

CREATE TABLE `railway_department` (
  `dept_id` bigint NOT NULL AUTO_INCREMENT,
  `dept_name` varchar(100) NOT NULL,
  `parent_id` bigint DEFAULT 0,
  `order_num` int DEFAULT 0,
  `leader` varchar(64) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

CREATE TABLE `railway_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `nickname` varchar(50) DEFAULT NULL,
  `dept_id` bigint DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `gender` tinyint DEFAULT 0,
  `avatar` varchar(255) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `last_login_time` datetime DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_user_dept` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE `railway_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `role_name` varchar(50) NOT NULL,
  `role_code` varchar(50) NOT NULL,
  `data_scope` tinyint DEFAULT 1,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE `railway_permission` (
  `permission_id` bigint NOT NULL AUTO_INCREMENT,
  `permission_name` varchar(100) NOT NULL,
  `permission_code` varchar(100) NOT NULL,
  `type` tinyint NOT NULL,
  `parent_id` bigint DEFAULT 0,
  `path` varchar(200) DEFAULT NULL,
  `component` varchar(200) DEFAULT NULL,
  `icon` varchar(100) DEFAULT NULL,
  `visible` tinyint DEFAULT 1,
  `sort` int DEFAULT 0,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`permission_id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

CREATE TABLE `railway_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

CREATE TABLE `railway_role_permission` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `permission_id` bigint NOT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联';

CREATE TABLE `railway_login_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `login_location` varchar(255) DEFAULT NULL,
  `browser` varchar(100) DEFAULT NULL,
  `os` varchar(100) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `message` varchar(255) DEFAULT NULL,
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`log_id`),
  KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志';

CREATE TABLE `railway_operation_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(100) DEFAULT NULL,
  `business_type` tinyint DEFAULT 0,
  `method` varchar(200) DEFAULT NULL,
  `request_method` varchar(10) DEFAULT NULL,
  `operator_type` tinyint DEFAULT 0,
  `oper_name` varchar(64) DEFAULT NULL,
  `dept_name` varchar(100) DEFAULT NULL,
  `oper_url` varchar(255) DEFAULT NULL,
  `oper_ip` varchar(64) DEFAULT NULL,
  `oper_location` varchar(255) DEFAULT NULL,
  `oper_param` text,
  `json_result` text,
  `status` tinyint DEFAULT 1,
  `error_msg` text,
  `oper_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `cost_time` bigint DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

CREATE TABLE `railway_online_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `token` varchar(512) NOT NULL,
  `user_id` bigint NOT NULL,
  `username` varchar(50) NOT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `browser` varchar(100) DEFAULT NULL,
  `os` varchar(100) DEFAULT NULL,
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `expire_time` datetime DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_online_token` (`token`(191))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在线用户';

CREATE TABLE `railway_monitor_metric` (
  `metric_id` bigint NOT NULL AUTO_INCREMENT,
  `cpu_usage` decimal(5,2) DEFAULT NULL,
  `memory_usage` decimal(5,2) DEFAULT NULL,
  `disk_usage` decimal(5,2) DEFAULT NULL,
  `jvm_usage` decimal(5,2) DEFAULT NULL,
  `sample_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`metric_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统性能监控';

CREATE TABLE `railway_system_param` (
  `param_id` bigint NOT NULL AUTO_INCREMENT,
  `param_name` varchar(100) NOT NULL,
  `param_key` varchar(100) NOT NULL,
  `param_value` varchar(500) DEFAULT NULL,
  `builtin` tinyint DEFAULT 0,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`param_id`),
  UNIQUE KEY `uk_param_key` (`param_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数';

CREATE TABLE `railway_dict_type` (
  `dict_id` bigint NOT NULL AUTO_INCREMENT,
  `dict_name` varchar(100) NOT NULL,
  `dict_type` varchar(100) NOT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`dict_id`),
  UNIQUE KEY `uk_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典类型';

CREATE TABLE `railway_dict_data` (
  `data_id` bigint NOT NULL AUTO_INCREMENT,
  `dict_type` varchar(100) NOT NULL,
  `label` varchar(100) NOT NULL,
  `value` varchar(100) NOT NULL,
  `sort` int DEFAULT 0,
  `status` tinyint DEFAULT 1,
  `css_class` varchar(100) DEFAULT NULL,
  `list_class` varchar(100) DEFAULT NULL,
  `is_default` tinyint DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`data_id`),
  KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字典数据';

CREATE TABLE `railway_equipment` (
  `equip_id` bigint NOT NULL AUTO_INCREMENT,
  `equip_no` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` varchar(50) DEFAULT NULL,
  `model` varchar(50) DEFAULT NULL,
  `manufacturer` varchar(100) DEFAULT NULL,
  `purchase_date` date DEFAULT NULL,
  `dept_id` bigint DEFAULT NULL,
  `location` varchar(200) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`equip_id`),
  UNIQUE KEY `uk_equip_no` (`equip_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备台账';

CREATE TABLE `railway_equipment_scrap` (
  `scrap_id` bigint NOT NULL AUTO_INCREMENT,
  `equip_id` bigint NOT NULL,
  `apply_user_id` bigint NOT NULL,
  `apply_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `reason` varchar(500) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `approve_user_id` bigint DEFAULT NULL,
  `approve_time` datetime DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`scrap_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备报废';

CREATE TABLE `railway_hidden_danger` (
  `danger_id` bigint NOT NULL AUTO_INCREMENT,
  `danger_no` varchar(50) NOT NULL,
  `source_type` tinyint DEFAULT 1,
  `equip_id` bigint DEFAULT NULL,
  `finder_id` bigint NOT NULL,
  `find_time` datetime NOT NULL,
  `location` varchar(200) NOT NULL,
  `description` text NOT NULL,
  `level` tinyint NOT NULL,
  `duty_dept_id` bigint DEFAULT NULL,
  `duty_person_id` bigint DEFAULT NULL,
  `deadline` date DEFAULT NULL,
  `rectify_measure` text,
  `rectify_feedback_time` datetime DEFAULT NULL,
  `accept_user_id` bigint DEFAULT NULL,
  `accept_time` datetime DEFAULT NULL,
  `accept_opinion` varchar(500) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`danger_id`),
  UNIQUE KEY `uk_danger_no` (`danger_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='隐患管理';

CREATE TABLE `railway_inspection_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_name` varchar(100) NOT NULL,
  `cycle_type` tinyint NOT NULL,
  `cycle_value` int NOT NULL,
  `route` varchar(200) DEFAULT NULL,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检计划';

CREATE TABLE `railway_inspection_plan_item` (
  `item_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_id` bigint NOT NULL,
  `equip_id` bigint DEFAULT NULL,
  `check_item` varchar(200) NOT NULL,
  `standard` varchar(200) DEFAULT NULL,
  `sort` int DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`item_id`),
  KEY `idx_plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检计划项';

CREATE TABLE `railway_inspection_task` (
  `task_id` bigint NOT NULL AUTO_INCREMENT,
  `task_no` varchar(50) NOT NULL,
  `plan_id` bigint NOT NULL,
  `executor_id` bigint DEFAULT NULL,
  `task_date` date NOT NULL,
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `abnormal_count` int DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`task_id`),
  UNIQUE KEY `uk_task_no` (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检任务';

CREATE TABLE `railway_inspection_item_result` (
  `result_id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `item_id` bigint NOT NULL,
  `result` tinyint NOT NULL,
  `abnormal_desc` varchar(500) DEFAULT NULL,
  `photo_url` varchar(255) DEFAULT NULL,
  `danger_id` bigint DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`result_id`),
  KEY `idx_task_result` (`task_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='巡检结果';

CREATE TABLE `railway_repair_request` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `request_no` varchar(50) NOT NULL,
  `equip_id` bigint NOT NULL,
  `report_user_id` bigint NOT NULL,
  `fault_desc` varchar(500) NOT NULL,
  `urgency` tinyint DEFAULT 1,
  `report_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`request_id`),
  UNIQUE KEY `uk_request_no` (`request_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修申请';

CREATE TABLE `railway_repair_dispatch` (
  `dispatch_id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `dispatcher_id` bigint NOT NULL,
  `repair_user_id` bigint NOT NULL,
  `expect_finish_time` datetime DEFAULT NULL,
  `dispatch_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`dispatch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修派工';

CREATE TABLE `railway_repair_record` (
  `record_id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `repair_user_id` bigint NOT NULL,
  `process_desc` text,
  `replace_parts` varchar(500) DEFAULT NULL,
  `result` varchar(500) DEFAULT NULL,
  `repair_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`record_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修执行记录';

CREATE TABLE `railway_repair_acceptance` (
  `accept_id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `accept_user_id` bigint NOT NULL,
  `accept_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `accept_result` tinyint NOT NULL,
  `accept_opinion` varchar(500) DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`accept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修验收';

CREATE TABLE `railway_spare_part` (
  `part_id` bigint NOT NULL AUTO_INCREMENT,
  `part_no` varchar(50) NOT NULL,
  `name` varchar(100) NOT NULL,
  `model` varchar(100) DEFAULT NULL,
  `stock` int DEFAULT 0,
  `warning_threshold` int DEFAULT 0,
  `unit` varchar(20) DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`part_id`),
  UNIQUE KEY `uk_part_no` (`part_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备件信息';

CREATE TABLE `railway_spare_io_record` (
  `io_id` bigint NOT NULL AUTO_INCREMENT,
  `part_id` bigint NOT NULL,
  `io_type` tinyint NOT NULL,
  `quantity` int NOT NULL,
  `operator_id` bigint NOT NULL,
  `io_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `biz_no` varchar(50) DEFAULT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`io_id`),
  KEY `idx_part_io` (`part_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='备件出入库';

CREATE TABLE `railway_dispatch_order` (
  `order_id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) NOT NULL,
  `title` varchar(200) NOT NULL,
  `type` tinyint NOT NULL,
  `content` longtext NOT NULL,
  `draft_user_id` bigint NOT NULL,
  `audit_user_id` bigint DEFAULT NULL,
  `issue_time` datetime DEFAULT NULL,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`order_id`),
  UNIQUE KEY `uk_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度命令';

CREATE TABLE `railway_dispatch_feedback` (
  `feedback_id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL,
  `receiver_id` bigint NOT NULL,
  `feedback_content` text,
  `feedback_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`feedback_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调度执行反馈';

CREATE TABLE `railway_train_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `train_no` varchar(50) NOT NULL,
  `station_name` varchar(100) NOT NULL,
  `arrive_time` datetime DEFAULT NULL,
  `depart_time` datetime DEFAULT NULL,
  `track_no` varchar(30) DEFAULT NULL,
  `operator_id` bigint NOT NULL,
  `run_date` date NOT NULL,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`log_id`),
  KEY `idx_train_date` (`train_no`,`run_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='行车日志';

CREATE TABLE `railway_training_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT,
  `topic` varchar(200) NOT NULL,
  `training_time` datetime NOT NULL,
  `location` varchar(200) DEFAULT NULL,
  `lecturer` varchar(100) DEFAULT NULL,
  `content` text,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训计划';

CREATE TABLE `railway_training_signin` (
  `signin_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `signin_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`signin_id`),
  UNIQUE KEY `uk_plan_user` (`plan_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训签到';

CREATE TABLE `railway_training_score` (
  `score_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `score` decimal(5,2) DEFAULT 0,
  `qualified` tinyint DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`score_id`),
  UNIQUE KEY `uk_plan_score_user` (`plan_id`,`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='培训成绩';

CREATE TABLE `railway_dashboard_metric_snapshot` (
  `snapshot_id` bigint NOT NULL AUTO_INCREMENT,
  `snapshot_date` date NOT NULL,
  `equipment_total` int DEFAULT 0,
  `equipment_fault` int DEFAULT 0,
  `danger_pending` int DEFAULT 0,
  `staff_on_job` int DEFAULT 0,
  `repair_pending` int DEFAULT 0,
  `training_finish_rate` decimal(5,2) DEFAULT 0,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`snapshot_id`),
  UNIQUE KEY `uk_snapshot_date` (`snapshot_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='综合看板快照';

CREATE TABLE `railway_staff_schedule` (
  `schedule_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `dept_id` bigint NOT NULL,
  `shift_date` date NOT NULL,
  `shift_type` tinyint NOT NULL COMMENT '1:早班 2:中班 3:晚班 4:休息',
  `status` tinyint DEFAULT 1 COMMENT '1:正常 2:请假 3:换班',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`schedule_id`),
  UNIQUE KEY `uk_user_date` (`user_id`, `shift_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='人员排班表';

CREATE TABLE `railway_shift_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `schedule_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `handover_user_id` bigint DEFAULT NULL,
  `shift_content` text NOT NULL,
  `abnormal_status` tinyint DEFAULT 1 COMMENT '1:无异常 2:有异常',
  `log_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='值班交接日志表';

CREATE TABLE `railway_notice` (
  `notice_id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) NOT NULL,
  `content` text NOT NULL,
  `level` tinyint DEFAULT 2,
  `publish_scope` varchar(50) DEFAULT '全员',
  `publisher_id` bigint DEFAULT NULL,
  `publish_time` datetime DEFAULT NULL,
  `status` tinyint DEFAULT 2 COMMENT '1:草稿 2:已发布 3:已下线',
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`notice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告表';

CREATE TABLE `railway_report_export` (
  `export_id` bigint NOT NULL AUTO_INCREMENT,
  `report_name` varchar(100) NOT NULL,
  `report_type` varchar(50) NOT NULL,
  `file_type` varchar(20) NOT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `operator_id` bigint DEFAULT NULL,
  `export_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint DEFAULT 1,
  `create_by` varchar(64) DEFAULT '',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_by` varchar(64) DEFAULT '',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`export_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报表导出记录';

-- ----------------------------
-- 部门数据 (railway_department)
-- ----------------------------
DELETE FROM `railway_user_role` WHERE `user_id` IN (1,2,3,4,5,6,7,8,9,10,11,12);
DELETE FROM `railway_role_permission` WHERE `role_id` IN (1,2,3,4,5,6,7,8,9,10) OR `permission_id` IN (1,2,3,4,5,6);
DELETE FROM `railway_permission` WHERE `permission_id` IN (1,2,3,4,5,6);
DELETE FROM `railway_dispatch_order` WHERE `order_no` IN ('DISP-20240321-001','DISP-20240321-002');
DELETE FROM `railway_hidden_danger` WHERE `danger_no` IN ('SAFE-20240321-01','SAFE-20240321-02');
DELETE FROM `railway_spare_io_record` WHERE `biz_no` IN ('IN-20260315-001','OUT-20260318-002','IN-20260316-001','OUT-20260319-004','OUT-20260321-010','IN-20260321-011','CANCEL-201-202603211400');
DELETE FROM `railway_dispatch_feedback` WHERE `create_by` IN ('dispatcher01','admin','seed');
DELETE FROM `railway_repair_acceptance` WHERE `create_by` IN ('safety01','admin');
DELETE FROM `railway_repair_record` WHERE `create_by` IN ('engineer01','vehicle01');
DELETE FROM `railway_repair_dispatch` WHERE `create_by` IN ('dispatcher01','admin');
DELETE FROM `railway_inspection_item_result` WHERE `create_by` IN ('safety01','admin');
DELETE FROM `railway_inspection_plan_item` WHERE `create_by` IN ('admin');
DELETE FROM `railway_equipment_scrap` WHERE `create_by` IN ('admin','engineer01');
DELETE FROM `railway_training_signin` WHERE `create_by` IN ('admin');
DELETE FROM `railway_training_score` WHERE `create_by` IN ('admin');
DELETE FROM `railway_training_plan` WHERE `create_by` IN ('admin');
DELETE FROM `railway_notice` WHERE `create_by` IN ('admin','dispatcher01');
DELETE FROM `railway_report_export` WHERE `create_by` IN ('admin','system');
DELETE FROM `railway_spare_part` WHERE `part_no` IN ('SP-AXLE-001','SP-SIGNAL-002','SP-CABLE-003');
DELETE FROM `railway_equipment` WHERE `equip_no` IN ('LOC-2023001','LOC-2023002','SIG-BJ-001','SIG-BJ-002');
DELETE FROM `railway_train_log` WHERE `train_no` IN ('G101','G102','G201');
DELETE FROM `railway_repair_request` WHERE `request_no` IN ('REP-20260320-001','REP-20260321-002');
DELETE FROM `railway_inspection_task` WHERE `task_no` IN ('TASK-20260320-001','TASK-20260321-002','TASK-20260318-003');
DELETE FROM `railway_inspection_plan` WHERE `plan_id` IN (1,2);
DELETE FROM `railway_dashboard_metric_snapshot` WHERE `snapshot_date` IN ('2026-03-19','2026-03-20','2026-03-21');
DELETE FROM `railway_online_user` WHERE `token` IN ('token_admin_demo_20260321','token_dispatcher_demo_20260321');
DELETE FROM `railway_operation_log` WHERE `title` IN ('新增调度命令','隐患整改反馈','备件出库');
DELETE FROM `railway_login_log` WHERE `username` IN ('admin','dispatcher01','guest','new_operator','new_engineer');
DELETE FROM `railway_system_param` WHERE `param_key` IN ('sys.user.init.password','dispatch.order.prefix','safety.danger.default.deadline');
DELETE FROM `railway_dict_data` WHERE `dict_type` IN ('sys_equip_status','sys_dispatch_type');
DELETE FROM `railway_dict_type` WHERE `dict_type` IN ('sys_equip_status','sys_dispatch_type');
DELETE FROM `railway_user` WHERE `user_id` IN (1,2,3,4,5,6,7,8,9,10,11,12);
DELETE FROM `railway_role` WHERE `role_id` IN (1,2,3,4,5,6,7,8,9,10);
DELETE FROM `railway_department` WHERE `dept_id` IN (1,2,3,4,5,6,7,8,9,10,11,12,13,14,15);

INSERT INTO `railway_department` (`dept_id`, `dept_name`, `parent_id`, `order_num`, `leader`, `phone`, `email`, `status`, `create_by`) VALUES 
(1, '中国铁路总公司', 0, 1, '张总', '010-12345678', 'china_rail@example.com', 1, 'admin'),
(2, '北京铁路局', 1, 1, '李局', '010-87654321', 'bj_rail@example.com', 1, 'admin'),
(3, '上海铁路局', 1, 2, '王局', '021-11112222', 'sh_rail@example.com', 1, 'admin'),
(4, '北京南站', 2, 1, '赵站长', '010-55556666', 'bj_south@example.com', 1, 'admin'),
(5, '工务段', 2, 2, '刘主任', '010-33334444', 'maintenance@example.com', 1, 'admin'),
(6, '电务段', 2, 3, '孙主任', '010-22223333', 'signal@example.com', 1, 'admin');

-- ----------------------------
-- 用户数据 (railway_user)
-- 密码均为 admin123 (bcrypt hash: $2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY)
-- 这里简化使用明文或占位，实际环境应使用加密
-- ----------------------------
INSERT INTO `railway_user` (`user_id`, `username`, `password`, `nickname`, `dept_id`, `email`, `phone`, `gender`, `status`, `create_by`) VALUES 
(1, 'admin', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '系统管理员', 1, 'admin@example.com', '13800138000', 1, 1, 'admin'),
(2, 'dispatcher01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '北京南调度员', 4, 'disp01@example.com', '13800138001', 1, 1, 'admin'),
(3, 'engineer01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '工务段技师', 5, 'eng01@example.com', '13800138002', 1, 1, 'admin'),
(4, 'safety01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '安质部巡检员', 2, 'safe01@example.com', '13800138003', 1, 1, 'admin');

-- ----------------------------
-- 角色数据 (railway_role)
-- ----------------------------
INSERT INTO `railway_role` (`role_id`, `role_name`, `role_code`, `data_scope`, `status`, `create_by`) VALUES 
(1, '超级管理员', 'admin', 1, 1, 'admin'),
(2, '调度员', 'dispatcher', 2, 1, 'admin'),
(3, '技术人员', 'technician', 3, 1, 'admin'),
(4, '安全员', 'safety_officer', 3, 1, 'admin');

-- ----------------------------
-- 用户角色关联 (railway_user_role)
-- ----------------------------
INSERT INTO `railway_user_role` (`user_id`, `role_id`) VALUES 
(1, 1),
(2, 2),
(3, 3),
(4, 4);

-- ----------------------------
-- 权限数据 (railway_permission)
-- ----------------------------
INSERT INTO `railway_permission` (`permission_id`, `permission_name`, `permission_code`, `type`, `parent_id`, `path`, `component`, `status`, `create_by`) VALUES 
(1, '系统管理', 'system:manage', 1, 0, '/system', 'Layout', 1, 'admin'),
(2, '用户管理', 'system:user:list', 2, 1, 'user', 'system/user/index', 1, 'admin'),
(3, '角色管理', 'system:role:list', 2, 1, 'role', 'system/role/index', 1, 'admin'),
(4, '设备管理', 'equipment:manage', 1, 0, '/equipment', 'Layout', 1, 'admin'),
(5, '调度命令', 'dispatch:order:list', 1, 0, '/dispatch', 'Layout', 1, 'admin'),
(6, '安全巡检', 'safety:check:list', 1, 0, '/safety', 'Layout', 1, 'admin');

-- ----------------------------
-- 设备台账数据 (railway_equipment)
-- ----------------------------
INSERT INTO `railway_equipment` (`equip_no`, `name`, `type`, `model`, `manufacturer`, `purchase_date`, `dept_id`, `location`, `status`, `create_by`) VALUES 
('LOC-2023001', '复兴号CR400AF', '动车组', 'CR400AF-001', '中车四方', '2023-01-15', 4, '北京南动车所', 1, 'admin'),
('LOC-2023002', '和谐号CRH380B', '动车组', 'CRH380B-123', '中车长客', '2022-05-20', 4, '北京南动车所', 1, 'admin'),
('SIG-BJ-001', '道岔转换设备', '电务设备', 'S700K', '中国电通', '2021-11-10', 6, '北京南站1号道岔', 1, 'admin'),
('SIG-BJ-002', '轨道电路单元', '电务设备', 'ZPW-2000A', '中国电通', '2022-03-05', 6, '北京南站上行进站', 1, 'admin');

-- ----------------------------
-- 调度命令数据 (railway_dispatch_order)
-- ----------------------------
INSERT INTO `railway_dispatch_order` (`order_no`, `title`, `type`, `content`, `draft_user_id`, `status`, `create_by`) VALUES 
('DISP-20240321-001', '关于北京南站限速运行的通知', 1, '由于大风天气，京沪高铁北京南至廊坊段限速200km/h运行。', 2, 1, 'dispatcher01'),
('DISP-20240321-002', '临时加开G101次列车的调度命令', 2, '因客流激增，加开北京南至上海虹桥G101次列车，请各部门做好准备。', 2, 1, 'dispatcher01');

-- ----------------------------
-- 隐患数据 (railway_hidden_danger)
-- ----------------------------
INSERT INTO `railway_hidden_danger` (`danger_no`, `source_type`, `equip_id`, `finder_id`, `find_time`, `location`, `description`, `level`, `status`, `create_by`) VALUES 
('SAFE-20240321-01', 1, 3, 4, '2024-03-21 09:00:00', '北京南站1号道岔', '道岔转辙机声音异常，可能存在机械磨损。', 2, 1, 'safety01'),
('SAFE-20240321-02', 2, NULL, 4, '2024-03-21 10:30:00', '北京南站站台', '3号站台盲道地砖松动，影响旅客安全。', 1, 1, 'safety01');

-- ----------------------------
-- 字典数据 (railway_dict_type & railway_dict_data)
-- ----------------------------
INSERT INTO `railway_dict_type` (`dict_name`, `dict_type`, `status`, `create_by`) VALUES 
('设备状态', 'sys_equip_status', 1, 'admin'),
('调度命令类型', 'sys_dispatch_type', 1, 'admin');

INSERT INTO `railway_dict_data` (`dict_type`, `label`, `value`, `sort`, `status`, `create_by`) VALUES 
('sys_equip_status', '正常', '1', 1, 1, 'admin'),
('sys_equip_status', '故障', '2', 2, 1, 'admin'),
('sys_equip_status', '维修中', '3', 3, 1, 'admin'),
('sys_equip_status', '报废', '4', 4, 1, 'admin'),
('sys_dispatch_type', '限速命令', '1', 1, 1, 'admin'),
('sys_dispatch_type', '行车变更', '2', 2, 1, 'admin'),
('sys_dispatch_type', '施工命令', '3', 3, 1, 'admin');

INSERT INTO `railway_system_param` (`param_name`, `param_key`, `param_value`, `builtin`, `status`, `create_by`) VALUES
('默认密码', 'sys.user.init.password', '123456', 1, 1, 'admin'),
('调度命令编号前缀', 'dispatch.order.prefix', 'DISP', 0, 1, 'admin'),
('隐患整改默认天数', 'safety.danger.default.deadline', '7', 0, 1, 'admin');

INSERT INTO `railway_spare_part` (`part_no`, `name`, `model`, `stock`, `warning_threshold`, `unit`, `status`, `create_by`) VALUES
('SP-AXLE-001', '轮对轴承', 'AX-6208', 32, 10, '套', 1, 'admin'),
('SP-SIGNAL-002', '信号继电器', 'XHJ-12', 18, 5, '个', 1, 'admin'),
('SP-CABLE-003', '轨道电缆', 'ZD-50M', 50, 12, '卷', 1, 'admin');

INSERT INTO `railway_spare_io_record` (`part_id`, `io_type`, `quantity`, `operator_id`, `io_time`, `biz_no`, `create_by`) VALUES
(1, 1, 20, 1, '2026-03-15 10:00:00', 'IN-20260315-001', 'admin'),
(1, 2, 8, 3, '2026-03-18 14:20:00', 'OUT-20260318-002', 'engineer01'),
(2, 1, 10, 1, '2026-03-16 09:40:00', 'IN-20260316-001', 'admin'),
(3, 2, 6, 3, '2026-03-19 16:30:00', 'OUT-20260319-004', 'engineer01');

INSERT INTO `railway_train_log` (`train_no`, `station_name`, `arrive_time`, `depart_time`, `track_no`, `operator_id`, `run_date`, `create_by`) VALUES
('G101', '北京南站', '2026-03-20 08:00:00', '2026-03-20 08:08:00', '6', 2, '2026-03-20', 'dispatcher01'),
('G102', '北京南站', '2026-03-20 09:15:00', '2026-03-20 09:22:00', '4', 2, '2026-03-20', 'dispatcher01'),
('G201', '北京南站', '2026-03-21 10:05:00', '2026-03-21 10:12:00', '9', 2, '2026-03-21', 'dispatcher01');

INSERT INTO `railway_repair_request` (`request_no`, `equip_id`, `report_user_id`, `fault_desc`, `urgency`, `report_time`, `status`, `create_by`) VALUES
('REP-20260320-001', 3, 4, '道岔转换响应变慢，偶发卡滞。', 2, '2026-03-20 10:00:00', 2, 'safety01'),
('REP-20260321-002', 4, 3, '轨道电路波动告警频繁。', 1, '2026-03-21 11:15:00', 1, 'engineer01');

INSERT INTO `railway_login_log` (`username`, `ip`, `browser`, `os`, `status`, `message`, `login_time`, `create_by`) VALUES
('admin', '127.0.0.1', 'Chrome', 'Windows 11', 1, '登录成功', '2026-03-21 08:00:00', 'system'),
('dispatcher01', '127.0.0.1', 'Edge', 'Windows 11', 1, '登录成功', '2026-03-21 08:10:00', 'system'),
('guest', '127.0.0.1', 'Chrome', 'Windows 11', 0, '用户名或密码错误', '2026-03-21 08:20:00', 'system');

INSERT INTO `railway_operation_log` (`title`, `business_type`, `method`, `request_method`, `oper_name`, `oper_url`, `oper_ip`, `status`, `oper_time`, `cost_time`, `create_by`) VALUES
('新增调度命令', 1, 'DispatchController.create', 'POST', 'dispatcher01', '/api/dispatch/order/create', '127.0.0.1', 1, '2026-03-21 09:00:00', 22, 'system'),
('隐患整改反馈', 2, 'SafetyController.feedbackDanger', 'POST', 'safety01', '/api/safety/danger/1/feedback', '127.0.0.1', 1, '2026-03-21 09:30:00', 35, 'system'),
('备件出库', 2, 'EquipmentController.spareIo', 'POST', 'engineer01', '/api/equipment/spare/io', '127.0.0.1', 1, '2026-03-21 10:10:00', 18, 'system');

INSERT INTO `railway_online_user` (`token`, `user_id`, `username`, `ip`, `browser`, `os`, `login_time`, `expire_time`, `create_by`) VALUES
('token_admin_demo_20260321', 1, 'admin', '127.0.0.1', 'Chrome', 'Windows 11', '2026-03-21 08:00:00', '2026-03-21 20:00:00', 'system'),
('token_dispatcher_demo_20260321', 2, 'dispatcher01', '127.0.0.1', 'Edge', 'Windows 11', '2026-03-21 08:10:00', '2026-03-21 20:10:00', 'system');

INSERT INTO `railway_monitor_metric` (`cpu_usage`, `memory_usage`, `disk_usage`, `jvm_usage`, `sample_time`, `create_by`) VALUES
(22.50, 61.30, 47.20, 58.90, '2026-03-21 09:00:00', 'system'),
(35.10, 65.00, 47.80, 62.10, '2026-03-21 10:00:00', 'system'),
(29.40, 63.50, 48.10, 60.20, '2026-03-21 11:00:00', 'system');

INSERT INTO `railway_user` (`user_id`, `username`, `password`, `nickname`, `dept_id`, `email`, `phone`, `gender`, `status`, `create_by`) VALUES
(5, 'new_operator', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '新注册调度员', 4, 'new_operator@example.com', '13800138005', 1, 1, 'register'),
(6, 'new_engineer', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '新注册检修员', 5, 'new_engineer@example.com', '13800138006', 1, 1, 'register');

INSERT INTO `railway_user_role` (`user_id`, `role_id`, `create_by`) VALUES
(5, 2, 'register'),
(6, 3, 'register');

INSERT INTO `railway_spare_io_record` (`part_id`, `io_type`, `quantity`, `operator_id`, `io_time`, `biz_no`, `create_by`) VALUES
(2, 2, 14, 6, '2026-03-21 12:30:00', 'OUT-20260321-010', 'new_engineer'),
(2, 1, 2, 1, '2026-03-21 13:10:00', 'IN-20260321-011', 'admin'),
(2, 1, 14, 1, '2026-03-21 14:00:00', 'CANCEL-201-202603211400', 'admin');

UPDATE `railway_spare_part` SET `stock` = 4 WHERE `part_no` = 'SP-SIGNAL-002';

INSERT INTO `railway_login_log` (`username`, `ip`, `browser`, `os`, `status`, `message`, `login_time`, `create_by`) VALUES
('new_operator', '127.0.0.1', 'Chrome', 'Windows 11', 1, '注册后首次登录成功', '2026-03-21 15:00:00', 'system'),
('new_engineer', '127.0.0.1', 'Edge', 'Windows 11', 1, '注册后首次登录成功', '2026-03-21 15:10:00', 'system');

INSERT INTO `railway_department` (`dept_id`, `dept_name`, `parent_id`, `order_num`, `leader`, `phone`, `email`, `status`, `create_by`) VALUES
(7, '天津铁路局', 1, 3, '陈局', '022-33336666', 'tj_rail@example.com', 1, 'seed'),
(8, '广州铁路局', 1, 4, '何局', '020-88889999', 'gz_rail@example.com', 1, 'seed'),
(9, '北京西站', 2, 4, '许站长', '010-77778888', 'bj_west@example.com', 1, 'seed'),
(10, '客运段', 2, 5, '邓主任', '010-66667777', 'passenger@example.com', 1, 'seed'),
(11, '车辆段', 2, 6, '曹主任', '010-55557777', 'vehicle@example.com', 1, 'seed'),
(12, '通信段', 2, 7, '严主任', '010-44445555', 'comms@example.com', 1, 'seed'),
(13, '天津南站', 7, 1, '韩站长', '022-22334455', 'tj_south@example.com', 1, 'seed'),
(14, '广州南站', 8, 1, '朱站长', '020-33445566', 'gz_south@example.com', 1, 'seed'),
(15, '应急指挥中心', 1, 5, '周主任', '010-91919191', 'emergency@example.com', 1, 'seed');

INSERT INTO `railway_role` (`role_id`, `role_name`, `role_code`, `data_scope`, `status`, `create_by`) VALUES
(5, '客运值班员', 'passenger_duty', 3, 1, 'seed'),
(6, '车辆检修员', 'vehicle_maintainer', 3, 1, 'seed'),
(7, '通信维护员', 'comms_engineer', 3, 1, 'seed'),
(8, '站长', 'station_master', 2, 1, 'seed'),
(9, '应急调度员', 'emergency_dispatcher', 2, 1, 'seed'),
(10, '报表审计员', 'report_auditor', 1, 1, 'seed');

INSERT INTO `railway_user` (`user_id`, `username`, `password`, `nickname`, `dept_id`, `email`, `phone`, `gender`, `status`, `create_by`) VALUES
(7, 'stationmaster01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '北京西站站长', 9, 'stationmaster01@example.com', '13800138007', 1, 1, 'seed'),
(8, 'passenger01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '客运值班员', 10, 'passenger01@example.com', '13800138008', 2, 1, 'seed'),
(9, 'vehicle01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '车辆检修员', 11, 'vehicle01@example.com', '13800138009', 1, 1, 'seed'),
(10, 'comms01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '通信维护员', 12, 'comms01@example.com', '13800138010', 1, 1, 'seed'),
(11, 'emergency01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '应急调度员', 15, 'emergency01@example.com', '13800138011', 1, 1, 'seed'),
(12, 'auditor01', '$2a$10$7JB720yubVSZvUIV7kqbe.v.Vp3N7L4pE.C8uK9r6uYmP0yK9r6uY', '报表审计员', 1, 'auditor01@example.com', '13800138012', 2, 1, 'seed');

INSERT INTO `railway_user_role` (`user_id`, `role_id`, `create_by`) VALUES
(7, 8, 'seed'),
(8, 5, 'seed'),
(9, 6, 'seed'),
(10, 7, 'seed'),
(11, 9, 'seed'),
(12, 10, 'seed');

INSERT INTO `railway_role_permission` (`role_id`, `permission_id`, `create_by`) VALUES
(1, 1, 'admin'),
(1, 2, 'admin'),
(1, 3, 'admin'),
(1, 4, 'admin'),
(1, 5, 'admin'),
(1, 6, 'admin'),
(2, 5, 'admin'),
(3, 4, 'admin'),
(4, 6, 'admin'),
(8, 5, 'seed'),
(9, 5, 'seed'),
(10, 1, 'seed');

INSERT INTO `railway_inspection_plan` (`plan_id`, `plan_name`, `cycle_type`, `cycle_value`, `route`, `start_date`, `end_date`, `status`, `create_by`) VALUES
(1, '北京南站重点设备日巡检', 1, 1, '北京南站-动车所-信号楼', '2026-03-01', '2026-12-31', 1, 'admin'),
(2, '道岔与轨道电路周检计划', 2, 1, '北京南站1-8号道岔区域', '2026-03-01', '2026-12-31', 1, 'admin');

INSERT INTO `railway_inspection_task` (`task_no`, `plan_id`, `executor_id`, `task_date`, `start_time`, `end_time`, `status`, `abnormal_count`, `create_by`) VALUES
('TASK-20260320-001', 1, 4, '2026-03-20', '2026-03-20 08:00:00', '2026-03-20 09:20:00', 3, 1, 'safety01'),
('TASK-20260321-002', 1, 4, '2026-03-21', '2026-03-21 08:10:00', NULL, 2, 2, 'safety01'),
('TASK-20260318-003', 2, 4, '2026-03-18', NULL, NULL, 1, 0, 'safety01');

INSERT INTO `railway_dashboard_metric_snapshot` (`snapshot_date`, `equipment_total`, `equipment_fault`, `danger_pending`, `staff_on_job`, `repair_pending`, `training_finish_rate`, `create_by`) VALUES
('2026-03-19', 4, 1, 2, 10, 1, 82.50, 'system'),
('2026-03-20', 4, 1, 2, 10, 2, 84.00, 'system'),
('2026-03-21', 4, 1, 3, 12, 2, 86.00, 'system');

INSERT INTO `railway_equipment_scrap` (`equip_id`, `apply_user_id`, `apply_time`, `reason`, `status`, `approve_user_id`, `approve_time`, `create_by`) VALUES
((SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-002' LIMIT 1), 3, '2026-03-21 16:00:00', '设备老化且维修成本过高，申请报废。', 2, 1, '2026-03-21 17:00:00', 'engineer01');

INSERT INTO `railway_inspection_plan_item` (`plan_id`, `equip_id`, `check_item`, `standard`, `sort`, `create_by`) VALUES
(1, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), '道岔动作测试', '动作时间≤3秒，无卡阻', 1, 'admin'),
(1, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-002' LIMIT 1), '轨道电路电压检测', '电压稳定在标准范围', 2, 'admin'),
(2, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), '外观与紧固件检查', '无松动、无裂纹', 1, 'admin');

INSERT INTO `railway_inspection_item_result` (`task_id`, `item_id`, `result`, `abnormal_desc`, `danger_id`, `create_by`) VALUES
((SELECT `task_id` FROM `railway_inspection_task` WHERE `task_no`='TASK-20260320-001' LIMIT 1), (SELECT `item_id` FROM `railway_inspection_plan_item` WHERE `check_item`='道岔动作测试' LIMIT 1), 2, '道岔动作偏慢，已上报隐患。', (SELECT `danger_id` FROM `railway_hidden_danger` WHERE `danger_no`='SAFE-20240321-01' LIMIT 1), 'safety01'),
((SELECT `task_id` FROM `railway_inspection_task` WHERE `task_no`='TASK-20260320-001' LIMIT 1), (SELECT `item_id` FROM `railway_inspection_plan_item` WHERE `check_item`='轨道电路电压检测' LIMIT 1), 1, NULL, NULL, 'safety01');

INSERT INTO `railway_repair_dispatch` (`request_id`, `dispatcher_id`, `repair_user_id`, `expect_finish_time`, `dispatch_time`, `status`, `create_by`) VALUES
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260320-001' LIMIT 1), 2, 3, '2026-03-21 18:00:00', '2026-03-20 10:30:00', 2, 'dispatcher01'),
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260321-002' LIMIT 1), 2, 9, '2026-03-22 12:00:00', '2026-03-21 11:30:00', 1, 'dispatcher01');

INSERT INTO `railway_repair_record` (`request_id`, `repair_user_id`, `process_desc`, `replace_parts`, `result`, `repair_time`, `status`, `create_by`) VALUES
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260320-001' LIMIT 1), 3, '完成转辙机润滑与机构调整。', 'SP-SIGNAL-002*1', '设备恢复正常', '2026-03-21 16:20:00', 2, 'engineer01');

INSERT INTO `railway_repair_acceptance` (`request_id`, `accept_user_id`, `accept_time`, `accept_result`, `accept_opinion`, `create_by`) VALUES
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260320-001' LIMIT 1), 4, '2026-03-21 18:10:00', 1, '整改到位，验收通过', 'safety01');

INSERT INTO `railway_dispatch_feedback` (`order_id`, `receiver_id`, `feedback_content`, `feedback_time`, `status`, `create_by`) VALUES
((SELECT `order_id` FROM `railway_dispatch_order` WHERE `order_no`='DISP-20240321-001' LIMIT 1), 3, '已完成限速公告下发并执行。', '2026-03-21 09:40:00', 1, 'engineer01'),
((SELECT `order_id` FROM `railway_dispatch_order` WHERE `order_no`='DISP-20240321-002' LIMIT 1), 8, '客运组织调整完成，已落实站台引导。', '2026-03-21 10:00:00', 1, 'passenger01');

INSERT INTO `railway_training_plan` (`topic`, `training_time`, `location`, `lecturer`, `content`, `status`, `create_by`) VALUES
('调度命令执行规范培训', '2026-03-25 14:00:00', '北京南站培训室A', '李局', '调度命令接收、执行、反馈全流程规范。', 1, 'admin'),
('隐患闭环管理实操培训', '2026-03-27 09:30:00', '安质部会议室', '孙主任', '隐患登记、整改、验收与归档实操。', 1, 'admin');

INSERT INTO `railway_training_signin` (`plan_id`, `user_id`, `signin_time`, `create_by`) VALUES
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='调度命令执行规范培训' LIMIT 1), 2, '2026-03-25 13:55:00', 'admin'),
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='调度命令执行规范培训' LIMIT 1), 8, '2026-03-25 13:58:00', 'admin'),
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='隐患闭环管理实操培训' LIMIT 1), 4, '2026-03-27 09:25:00', 'admin');

INSERT INTO `railway_training_score` (`plan_id`, `user_id`, `score`, `qualified`, `create_by`) VALUES
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='调度命令执行规范培训' LIMIT 1), 2, 92.50, 1, 'admin'),
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='调度命令执行规范培训' LIMIT 1), 8, 88.00, 1, 'admin'),
((SELECT `plan_id` FROM `railway_training_plan` WHERE `topic`='隐患闭环管理实操培训' LIMIT 1), 4, 95.00, 1, 'admin');

INSERT INTO `railway_notice` (`title`, `content`, `level`, `publish_scope`, `publisher_id`, `publish_time`, `status`, `create_by`) VALUES
('节前设备巡检通知', '请各站段于本周五18:00前完成重点设备巡检并提交记录。', 2, '全员', 1, '2026-03-23 09:30:00', 2, 'admin'),
('调度演练安排', '本周三14:00开展应急调度演练，调度中心及车辆段相关人员准时参加。', 3, '调度中心', 2, '2026-03-23 10:00:00', 2, 'dispatcher01');

INSERT INTO `railway_report_export` (`report_name`, `report_type`, `file_type`, `file_path`, `operator_id`, `export_time`, `status`, `create_by`) VALUES
('设备故障趋势报表', 'dashboard', 'xlsx', '/exports/2026/03/equipment_fault_trend.xlsx', 1, '2026-03-21 19:00:00', 1, 'system'),
('隐患整改闭环报表', 'safety', 'pdf', '/exports/2026/03/hidden_danger_closed_loop.pdf', 12, '2026-03-21 19:20:00', 1, 'system');

SET FOREIGN_KEY_CHECKS = 1;
