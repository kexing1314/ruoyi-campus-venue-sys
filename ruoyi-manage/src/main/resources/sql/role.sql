-- ============================================================================
-- 校园场地申报系统 —— 申请人角色与测试账号
-- 前置：menu.sql 已执行（2007/2008/2014/2015/2017/2025/2026 菜单存在）
-- 执行：mysql --default-character-set=utf8mb4 -u root -p ry-vue < role.sql
-- 说明：角色 applicant（申请人）：场地信息只读 + 我的申报（含详情里的审批时间轴）
--       测试账号 applicant / 123456
-- ============================================================================

delete from sys_user_role where user_id in (select user_id from (select user_id from sys_user where user_name = 'applicant') t);
delete from sys_role_menu where role_id in (select role_id from (select role_id from sys_role where role_key = 'applicant') t);
delete from sys_user where user_name = 'applicant';
delete from sys_role where role_key = 'applicant';

-- 角色：data_scope = 5（仅本人数据权限）
insert into sys_role (role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_by, create_time, remark)
values ('申请人', 'applicant', 2, '5', 1, 1, '0', '0', 'admin', sysdate(), '申请人：场地信息只读 + 我的申报');

-- 测试账号 applicant / 123456
insert into sys_user (dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password, status, del_flag, create_by, create_time, remark)
values (103, 'applicant', '申请人', '00', '', '', '0', '', '$2a$10$4n2vdpdPGw.1fcjN9164xOYQ62xSzZ6Q4ExE5dVLpbZS2SC97dueC', '0', '0', 'admin', sysdate(), '测试账号，密码 123456');

-- 绑定用户-角色
insert into sys_user_role (user_id, role_id)
select u.user_id, r.role_id from sys_user u, sys_role r where u.user_name = 'applicant' and r.role_key = 'applicant';

-- 角色菜单：场地管理目录(2000) + 场地信息(只读：2007 列表 + 2008 查询) + 我的申报(2025 + 2026 审批记录查看 + 2014/2015/2017 查询/新增/撤回)
insert into sys_role_menu (role_id, menu_id)
select r.role_id, m.menu_id
  from sys_role r
  join sys_menu m on m.menu_id in (2000, 2007, 2008, 2025, 2026, 2014, 2015, 2017)
 where r.role_key = 'applicant';
