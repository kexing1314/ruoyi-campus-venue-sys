-- ============================================================================
-- 校园场地申报系统 —— 通知公告演示数据（把若依自带的 3 条 2018 公告换成场地须知）
-- 执行：mysql --default-character-set=utf8mb4 -u root -p ry-vue < notice.sql
-- ============================================================================

update sys_notice
   set notice_title = '校园场地使用须知',
       notice_type = '1',
       notice_content = '<p>1. 申报人须提前一天提交场地使用申报，经管理员审批通过后方可使用场地。</p><p>2. 使用期间请爱护场地设施，活动结束后请清理现场、关闭电源。</p><p>3. 如需取消，请在审批前撤回申报；已通过的申报请联系场地管理员处理。</p>',
       update_by = 'admin',
       update_time = sysdate()
 where notice_id = 1;

update sys_notice
   set notice_title = '关于场地申报审批时间的说明',
       notice_type = '1',
       notice_content = '<p>场地管理员每天 9:00-11:30、14:30-17:30 集中审批当日及次日的场地申报，请合理安排提交时间。</p>',
       update_by = 'admin',
       update_time = sysdate()
 where notice_id = 2;

update sys_notice
   set notice_title = '关于体育场馆开放时间调整的通知',
       notice_type = '2',
       notice_content = '<p>体育馆1号篮球场、羽毛球场A区开放时间调整为每日 08:00-22:00，请按开放时段预约使用。</p>',
       update_by = 'admin',
       update_time = sysdate()
 where notice_id = 3;
