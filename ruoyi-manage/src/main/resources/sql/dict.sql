-- ============================================================================
-- 校园场地申报系统 —— 字典数据
-- 说明：不是建表，是往若依自带的 sys_dict_type / sys_dict_data 插数据
-- 执行：mysql --default-character-set=utf8mb4 -u root -p ry-vue < dict.sql
-- 可重复执行（先按 dict_type 删除再插入）
-- ============================================================================

delete from sys_dict_data where dict_type in
 ('biz_activity_type', 'biz_apply_status', 'biz_approval_result', 'biz_venue_status');
delete from sys_dict_type where dict_type in
 ('biz_activity_type', 'biz_apply_status', 'biz_approval_result', 'biz_venue_status');

-- ----------------------------------------------------------------------------
-- 字典类型
-- ----------------------------------------------------------------------------
insert into sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark) values
('场地活动类型', 'biz_activity_type',   '0', 'admin', sysdate(), '场地申报的活动类型'),
('申报单状态',   'biz_apply_status',    '0', 'admin', sysdate(), '场地申报单流转状态'),
('审批处理结果', 'biz_approval_result', '0', 'admin', sysdate(), '审批记录表中的处理结果'),
('场地可用状态', 'biz_venue_status',    '0', 'admin', sysdate(), '场地自身是否可预约');

-- ----------------------------------------------------------------------------
-- 字典数据（list_class 决定前端标签颜色：primary/info/success/warning/danger）
-- ----------------------------------------------------------------------------
insert into sys_dict_data (dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time) values
(1, '教学活动', '0', 'biz_activity_type',   '', 'primary', 'Y', '0', 'admin', sysdate()),
(2, '社团活动', '1', 'biz_activity_type',   '', 'success', 'N', '0', 'admin', sysdate()),
(3, '会议讲座', '2', 'biz_activity_type',   '', 'info',    'N', '0', 'admin', sysdate()),
(4, '文体赛事', '3', 'biz_activity_type',   '', 'warning', 'N', '0', 'admin', sysdate()),
(5, '其他',     '4', 'biz_activity_type',   '', 'info',    'N', '0', 'admin', sysdate()),

(1, '待审批',   '0', 'biz_apply_status',    '', 'warning', 'Y', '0', 'admin', sysdate()),
(2, '已通过',   '1', 'biz_apply_status',    '', 'success', 'N', '0', 'admin', sysdate()),
(3, '已驳回',   '2', 'biz_apply_status',    '', 'danger',  'N', '0', 'admin', sysdate()),
(4, '已撤销',   '3', 'biz_apply_status',    '', 'info',    'N', '0', 'admin', sysdate()),

(1, '通过',     '0', 'biz_approval_result', '', 'success', 'N', '0', 'admin', sysdate()),
(2, '驳回',     '1', 'biz_approval_result', '', 'danger',  'N', '0', 'admin', sysdate()),
(3, '撤销',     '2', 'biz_approval_result', '', 'info',    'N', '0', 'admin', sysdate()),
(4, '提交',     '3', 'biz_approval_result', '', 'primary', 'N', '0', 'admin', sysdate()),

(1, '可预约',   '0', 'biz_venue_status',    '', 'success', 'Y', '0', 'admin', sysdate()),
(2, '维护中',   '1', 'biz_venue_status',    '', 'warning', 'N', '0', 'admin', sysdate()),
(3, '停用',     '2', 'biz_venue_status',    '', 'danger',  'N', '0', 'admin', sysdate());
