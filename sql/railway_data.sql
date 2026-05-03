SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM `railway_user_role` WHERE `user_id` IN (1,2,3,4,5,6,7,8,9,10,11,12);
DELETE FROM `railway_role_permission` WHERE `role_id` IN (1,2,3,4,5,6,7,8,9,10);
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
DELETE FROM `railway_equipment_scrap` WHERE `create_by` IN ('admin','engineer01','vehicle01');
DELETE FROM `railway_training_signin` WHERE `create_by` IN ('admin');
DELETE FROM `railway_training_score` WHERE `create_by` IN ('admin');
DELETE FROM `railway_training_plan` WHERE `create_by` IN ('admin');
DELETE FROM `railway_shift_log` WHERE `create_by` IN ('admin','dispatcher01','engineer01','safety01');
DELETE FROM `railway_staff_schedule` WHERE `create_by` IN ('admin');
DELETE FROM `railway_notice` WHERE `create_by` IN ('admin','dispatcher01');
DELETE FROM `railway_report_export` WHERE `create_by` IN ('admin','system');
DELETE FROM `railway_spare_part` WHERE `part_no` IN ('SP-AXLE-001','SP-SIGNAL-002','SP-CABLE-003');
DELETE FROM `railway_equipment` WHERE `equip_no` IN ('LOC-2023001','LOC-2023002','SIG-BJ-001','SIG-BJ-002');
DELETE FROM `railway_train_log` WHERE `train_no` IN ('G101','G102','G201');
DELETE FROM `railway_repair_request` WHERE `request_no` IN ('REP-20260320-001','REP-20260321-002','REP-20260322-003','REP-20260322-004');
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

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 部门数据 (railway_department)
-- ----------------------------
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
('DISP-20240321-001', '关于北京南站限速运行的通知', 1, '由于大风天气,京沪高铁北京南至廊坊段限速200km/h运行。', 2, 1, 'dispatcher01'),
('DISP-20240321-002', '临时加开G101次列车的调度命令', 2, '因客流激增,加开北京南至上海虹桥G101次列车，请各部门做好准备。', 2, 1, 'dispatcher01');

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
('REP-20260321-002', 4, 3, '轨道电路波动告警频繁。', 1, '2026-03-21 11:15:00', 1, 'engineer01'),
('REP-20260322-003', (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='LOC-2023001' LIMIT 1), 8, '转向架异响，需要现场检查。', 2, '2026-03-22 09:20:00', 1, 'passenger01'),
('REP-20260322-004', (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), 9, '道岔动作反馈信号异常。', 3, '2026-03-22 09:50:00', 2, 'vehicle01');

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
((SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-002' LIMIT 1), 3, '2026-03-21 16:00:00', '设备老化且维修成本过高，申请报废。', 2, 1, '2026-03-21 17:00:00', 'engineer01'),
((SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='LOC-2023002' LIMIT 1), 9, '2026-03-22 10:10:00', '车体振动加剧且维修成本偏高。', 1, NULL, NULL, 'vehicle01'),
((SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), 3, '2026-03-22 11:00:00', '设备核心部件损坏，建议更新。', 3, 1, '2026-03-22 12:20:00', 'engineer01');

INSERT INTO `railway_inspection_plan_item` (`plan_id`, `equip_id`, `check_item`, `standard`, `sort`, `create_by`) VALUES
(1, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), '道岔动作测试', '动作时间≤3秒，无卡阻', 1, 'admin'),
(1, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-002' LIMIT 1), '轨道电路电压检测', '电压稳定在标准范围', 2, 'admin'),
(2, (SELECT `equip_id` FROM `railway_equipment` WHERE `equip_no`='SIG-BJ-001' LIMIT 1), '外观与紧固件检查', '无松动、无裂纹', 1, 'admin');

INSERT INTO `railway_inspection_item_result` (`task_id`, `item_id`, `result`, `abnormal_desc`, `danger_id`, `create_by`) VALUES
((SELECT `task_id` FROM `railway_inspection_task` WHERE `task_no`='TASK-20260320-001' LIMIT 1), (SELECT `item_id` FROM `railway_inspection_plan_item` WHERE `check_item`='道岔动作测试' LIMIT 1), 2, '道岔动作偏慢，已上报隐患。', (SELECT `danger_id` FROM `railway_hidden_danger` WHERE `danger_no`='SAFE-20240321-01' LIMIT 1), 'safety01'),
((SELECT `task_id` FROM `railway_inspection_task` WHERE `task_no`='TASK-20260320-001' LIMIT 1), (SELECT `item_id` FROM `railway_inspection_plan_item` WHERE `check_item`='轨道电路电压检测' LIMIT 1), 1, NULL, NULL, 'safety01');

INSERT INTO `railway_repair_dispatch` (`request_id`, `dispatcher_id`, `repair_user_id`, `expect_finish_time`, `dispatch_time`, `status`, `create_by`) VALUES
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260320-001' LIMIT 1), 2, 3, '2026-03-21 18:00:00', '2026-03-20 10:30:00', 2, 'dispatcher01'),
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260321-002' LIMIT 1), 2, 9, '2026-03-22 12:00:00', '2026-03-21 11:30:00', 1, 'dispatcher01'),
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260322-003' LIMIT 1), 2, 3, '2026-03-22 18:00:00', '2026-03-22 10:00:00', 1, 'dispatcher01'),
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260322-004' LIMIT 1), 2, 9, '2026-03-23 12:00:00', '2026-03-22 11:10:00', 1, 'dispatcher01');

INSERT INTO `railway_repair_record` (`request_id`, `repair_user_id`, `process_desc`, `replace_parts`, `result`, `repair_time`, `status`, `create_by`) VALUES
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260320-001' LIMIT 1), 3, '完成转辙机润滑与机构调整。', 'SP-SIGNAL-002*1', '设备恢复正常', '2026-03-21 16:20:00', 2, 'engineer01'),
((SELECT `request_id` FROM `railway_repair_request` WHERE `request_no`='REP-20260322-004' LIMIT 1), 9, '完成初检并更换磨损部件。', 'SP-AXLE-001*1', '设备运行平稳', '2026-03-22 17:40:00', 1, 'vehicle01');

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

INSERT INTO `railway_report_export` (`report_name`, `report_type`, `file_type`, `file_path`, `operator_id`, `export_time`, `status`, `create_by`) VALUES
('设备故障趋势报表', 'dashboard', 'xlsx', '/exports/2026/03/equipment_fault_trend.xlsx', 1, '2026-03-21 19:00:00', 1, 'system'),
('隐患整改闭环报表', 'safety', 'pdf', '/exports/2026/03/hidden_danger_closed_loop.pdf', 12, '2026-03-21 19:20:00', 1, 'system');

INSERT INTO `railway_staff_schedule` (`user_id`, `dept_id`, `shift_date`, `shift_type`, `status`, `create_by`) VALUES
(2, 4, '2026-03-24', 1, 1, 'admin'),
(3, 5, '2026-03-24', 2, 1, 'admin'),
(4, 2, '2026-03-24', 3, 1, 'admin'),
(2, 4, '2026-03-25', 2, 1, 'admin'),
(3, 5, '2026-03-25', 3, 1, 'admin'),
(4, 2, '2026-03-25', 4, 1, 'admin');

INSERT INTO `railway_shift_log` (`schedule_id`, `user_id`, `handover_user_id`, `shift_content`, `abnormal_status`, `log_time`, `create_by`) VALUES
((SELECT `schedule_id` FROM `railway_staff_schedule` WHERE `user_id`=2 AND `shift_date`='2026-03-24' LIMIT 1), 2, 11, '今日早班调度一切正常，已交接明日注意事项。', 1, '2026-03-24 16:00:00', 'dispatcher01'),
((SELECT `schedule_id` FROM `railway_staff_schedule` WHERE `user_id`=3 AND `shift_date`='2026-03-24' LIMIT 1), 3, 9, '今日中班完成两台设备检修，均正常。', 1, '2026-03-24 23:50:00', 'engineer01');

INSERT INTO `railway_notice` (`title`, `content`, `level`, `publish_scope`, `publisher_id`, `publish_time`, `status`, `create_by`) VALUES
('节前设备巡检通知', '请各站段于本周五18:00前完成重点设备巡检并提交记录。', 2, '全员', 1, '2026-03-23 09:30:00', 2, 'admin'),
('调度演练安排', '本周三14:00开展应急调度演练，调度中心及车辆段相关人员准时参加。', 3, '调度中心', 2, '2026-03-23 10:00:00', 2, 'dispatcher01');

SET FOREIGN_KEY_CHECKS = 1;
