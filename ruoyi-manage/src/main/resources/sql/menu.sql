-- ============================================================================
-- 校园场地申报系统 —— 菜单与按钮权限
-- 说明：往若依自带的 sys_menu 插数据，权限标识与生成的 Controller 保持一致
--       （manage:category / venue / apply / approval : list|query|add|edit|remove|export）
-- 执行：mysql --default-character-set=utf8mb4 -u root -p ry-vue < menu.sql
-- 可重复执行（先删 2000-2024 再插入）
-- 注意：admin 不依赖 sys_role_menu 即可看到全部菜单；普通角色需在「角色管理」勾选
-- ============================================================================

delete from sys_role_menu where menu_id between 2000 and 2026;
delete from sys_menu where menu_id between 2000 and 2026;

-- ----------------------------------------------------------------------------
-- 一级目录
-- ----------------------------------------------------------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(2000, '场地管理', 0, 5, 'venue', null, '', 1, 0, 'M', '0', '0', '', 'tree-table', 'admin', sysdate(), '校园场地申报系统业务菜单');

-- ----------------------------------------------------------------------------
-- 页面菜单（C）
-- ----------------------------------------------------------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(2001, '场地分类', 2000, 1, 'category', 'manage/category/index', '', 1, 0, 'C', '0', '0', 'manage:category:list', 'tree',  'admin', sysdate(), ''),
(2007, '场地信息', 2000, 2, 'info',    'manage/venue/index',    '', 1, 0, 'C', '0', '0', 'manage:venue:list',    'build', 'admin', sysdate(), ''),
(2013, '场地申报', 2000, 3, 'apply',    'manage/apply/index',    '', 1, 0, 'C', '0', '0', 'manage:apply:list',    'form',  'admin', sysdate(), ''),
(2019, '审批记录', 2000, 4, 'approval', 'manage/approval/index', '', 1, 0, 'C', '0', '0', 'manage:approval:list', 'edit',  'admin', sysdate(), ''),
(2025, '我的申报', 2000, 5, 'myapply',  'manage/myapply/index',  '', 1, 0, 'C', '0', '0', 'manage:apply:list',    'form',  'admin', sysdate(), '');

-- ----------------------------------------------------------------------------
-- 按钮权限（F）
-- ----------------------------------------------------------------------------
insert into sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, remark) values
(2002, '分类查询', 2001, 1, '', '', '', 1, 0, 'F', '0', '0', 'manage:category:query',  '#', 'admin', sysdate(), ''),
(2003, '分类新增', 2001, 2, '', '', '', 1, 0, 'F', '0', '0', 'manage:category:add',    '#', 'admin', sysdate(), ''),
(2004, '分类修改', 2001, 3, '', '', '', 1, 0, 'F', '0', '0', 'manage:category:edit',   '#', 'admin', sysdate(), ''),
(2005, '分类删除', 2001, 4, '', '', '', 1, 0, 'F', '0', '0', 'manage:category:remove', '#', 'admin', sysdate(), ''),
(2006, '分类导出', 2001, 5, '', '', '', 1, 0, 'F', '0', '0', 'manage:category:export', '#', 'admin', sysdate(), ''),

(2008, '场地查询', 2007, 1, '', '', '', 1, 0, 'F', '0', '0', 'manage:venue:query',  '#', 'admin', sysdate(), ''),
(2009, '场地新增', 2007, 2, '', '', '', 1, 0, 'F', '0', '0', 'manage:venue:add',    '#', 'admin', sysdate(), ''),
(2010, '场地修改', 2007, 3, '', '', '', 1, 0, 'F', '0', '0', 'manage:venue:edit',   '#', 'admin', sysdate(), ''),
(2011, '场地删除', 2007, 4, '', '', '', 1, 0, 'F', '0', '0', 'manage:venue:remove', '#', 'admin', sysdate(), ''),
(2012, '场地导出', 2007, 5, '', '', '', 1, 0, 'F', '0', '0', 'manage:venue:export', '#', 'admin', sysdate(), ''),

(2014, '申报查询', 2013, 1, '', '', '', 1, 0, 'F', '0', '0', 'manage:apply:query',  '#', 'admin', sysdate(), ''),
(2015, '申报新增', 2013, 2, '', '', '', 1, 0, 'F', '0', '0', 'manage:apply:add',    '#', 'admin', sysdate(), ''),
(2016, '申报修改', 2013, 3, '', '', '', 1, 0, 'F', '0', '0', 'manage:apply:edit',   '#', 'admin', sysdate(), ''),
(2017, '申报删除', 2013, 4, '', '', '', 1, 0, 'F', '0', '0', 'manage:apply:remove', '#', 'admin', sysdate(), ''),
(2018, '申报导出', 2013, 5, '', '', '', 1, 0, 'F', '0', '0', 'manage:apply:export', '#', 'admin', sysdate(), ''),

(2020, '审批查询', 2019, 1, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:query',  '#', 'admin', sysdate(), ''),
(2021, '审批新增', 2019, 2, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:add',    '#', 'admin', sysdate(), ''),
(2022, '审批修改', 2019, 3, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:edit',   '#', 'admin', sysdate(), ''),
(2023, '审批删除', 2019, 4, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:remove', '#', 'admin', sysdate(), ''),
(2024, '审批导出', 2019, 5, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:export', '#', 'admin', sysdate(), ''),

(2026, '查看审批记录', 2025, 1, '', '', '', 1, 0, 'F', '0', '0', 'manage:approval:list', '#', 'admin', sysdate(), '我的申报详情里查看审批时间轴');
