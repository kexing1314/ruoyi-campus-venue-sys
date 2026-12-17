-- ============================================================================
-- 校园场地申报系统 —— 环境清理脚本
-- 用途：清除本项目数据库（ry-vue）中与「校园场地申报」无关的残留
-- 备份：.workbuddy/backup/ry-vue_20261214_before_clean.sql（执行前已全库导出）
-- 执行：mysql -u root -p ry-vue < cleanup.sql
-- 说明：只删「别的课程设计残留」和「失效菜单」，不动 sys_ 系统表结构
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1、其他项目遗留的业务表（图书 / 购物车 / 课程 / 商铺）
--    这 5 张表与本项目无关，且对应源码已删除
-- ----------------------------------------------------------------------------
drop table if exists tb_book;
drop table if exists tb_carts;
drop table if exists tb_category;
drop table if exists tb_course;
drop table if exists tb_shops;

-- ----------------------------------------------------------------------------
-- 2、图书管理菜单（含 12 条按钮权限）—— 页面组件 system/book/index 已不存在，
--    保留会导致点击菜单 404
-- ----------------------------------------------------------------------------
delete from sys_role_menu where menu_id between 2000 and 2012;
delete from sys_menu where menu_id between 2000 and 2012;

-- ----------------------------------------------------------------------------
-- 3、代码生成器中指向已删表的残留记录
-- ----------------------------------------------------------------------------
delete from gen_table_column
 where table_id in (select table_id from (select table_id from gen_table where table_name like 'tb\_%') t);
delete from gen_table where table_name like 'tb\_%';

-- ----------------------------------------------------------------------------
-- 4、侧边栏「若依官网」外链菜单（课程设计不需要）
-- ----------------------------------------------------------------------------
delete from sys_role_menu where menu_id = 4;
delete from sys_menu where menu_id = 4;
