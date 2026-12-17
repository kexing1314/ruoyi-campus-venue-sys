-- ============================================================================
-- 校园场地申报系统 —— 业务表（基于 RuoYi-Vue 3.9.2 / MySQL 8.0）
-- 命名约定：
--   1. 一律 biz_ 前缀，前缀之后只用单个单词，不再出现下划线；
--      biz_venue / biz_category / biz_apply / biz_approval
--   2. 代码生成器「表前缀」填 biz_ ，生成的类名即 Venue / Category / Apply / Approval；
--   3. 审计字段齐全，实体可直接 extends BaseEntity；
--   4. 用户、院系、角色、通知公告复用 sys_user/sys_dept/sys_role/sys_notice，不重复建表。
-- 版本说明（2026-12-17）：按页面精简结果删除无用列
--   biz_category.category_code；biz_venue.slot_minutes/fee/facilities/image/order_num；biz_apply.attachment
-- 执行顺序：分类 -> 场地 -> 申报 -> 审批记录
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1、场地分类表（体育场馆 / 报告厅 / 多媒体教室 ……）
-- ----------------------------------------------------------------------------
drop table if exists biz_category;
create table biz_category (
  category_id   bigint       not null auto_increment    comment '分类ID',
  category_name varchar(50)  not null                   comment '分类名称',
  order_num     int          default 0                  comment '显示顺序',
  status        char(1)      default '0'                comment '状态（0正常 1停用）',
  del_flag      char(1)      default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by     varchar(64)  default ''                 comment '创建者',
  create_time   datetime                                comment '创建时间',
  update_by     varchar(64)  default ''                 comment '更新者',
  update_time   datetime                                comment '更新时间',
  remark        varchar(500) default null               comment '备注',
  primary key (category_id),
  unique key uk_category_name (category_name)
) engine=innodb auto_increment=100 default charset=utf8mb4 comment='场地分类表';

insert into biz_category (category_id, category_name, order_num, status, create_by, create_time, remark) values
(1, '体育场馆',   1, '0', 'admin', sysdate(), '篮球场、羽毛球场、田径场'),
(2, '报告厅',     2, '0', 'admin', sysdate(), '学术报告厅、多功能厅'),
(3, '多媒体教室', 3, '0', 'admin', sysdate(), '教学楼多媒体教室'),
(4, '会议室',     4, '0', 'admin', sysdate(), '行政楼会议室'),
(5, '室外场地',   5, '0', 'admin', sysdate(), '广场、草坪等');


-- ----------------------------------------------------------------------------
-- 2、场地信息表
-- ----------------------------------------------------------------------------
drop table if exists biz_venue;
create table biz_venue (
  venue_id     bigint        not null auto_increment    comment '场地ID',
  venue_code   varchar(30)   not null                   comment '场地编号',
  venue_name   varchar(100)  not null                   comment '场地名称',
  category_id  bigint        not null                   comment '场地分类ID',
  building     varchar(50)   default ''                 comment '所在楼栋',
  location     varchar(100)  default ''                 comment '具体位置',
  capacity     int           default 0                  comment '容纳人数',
  open_time    time          default '08:00:00'         comment '每日开放开始时间',
  close_time   time          default '22:00:00'         comment '每日开放结束时间',
  manager      varchar(30)   default ''                 comment '场地负责人',
  phone        varchar(20)   default ''                 comment '负责人电话',
  status       char(1)       default '0'                comment '状态（0可预约 1维护中 2停用）',
  del_flag     char(1)       default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by    varchar(64)   default ''                 comment '创建者',
  create_time  datetime                                 comment '创建时间',
  update_by    varchar(64)   default ''                 comment '更新者',
  update_time  datetime                                 comment '更新时间',
  remark       varchar(500)  default null               comment '备注',
  primary key (venue_id),
  unique key uk_venue_code (venue_code),
  key idx_category_id (category_id),
  key idx_status (status)
) engine=innodb auto_increment=100 default charset=utf8mb4 comment='场地信息表';

insert into biz_venue (venue_code, venue_name, category_id, building, location, capacity, open_time, close_time, manager, phone, status, create_by, create_time, remark) values
('SC-001',   '体育馆1号篮球场',   1, '体育馆',   '一层东侧',  60,  '08:00:00', '22:00:00', '张伟', '13800000001', '0', 'admin', sysdate(), null),
('SC-002',   '羽毛球场A区',       1, '体育馆',   '二层',      16,  '08:00:00', '22:00:00', '张伟', '13800000001', '0', 'admin', sysdate(), null),
('HALL-001', '学术报告厅',        2, '图书馆',   '负一层',   300,  '08:30:00', '21:00:00', '李娜', '13800000002', '0', 'admin', sysdate(), null),
('CLS-302',  'A教302多媒体教室',  3, 'A教学楼',  '三层302',   80,  '08:00:00', '21:30:00', '王强', '13800000003', '0', 'admin', sysdate(), null),
('MEET-201', '行政楼第二会议室',  4, '行政楼',   '二层201',   20,  '09:00:00', '18:00:00', '赵敏', '13800000004', '0', 'admin', sysdate(), null),
('OUT-001',  '中心广场',          5, '中心广场', '图书馆前', 500,  '07:00:00', '22:00:00', '刘洋', '13800000005', '0', 'admin', sysdate(), null);


-- ----------------------------------------------------------------------------
-- 3、场地申报单表（主表：一次申请 = 一个场地 + 一个日期 + 一个时间段）
-- ----------------------------------------------------------------------------
drop table if exists biz_apply;
create table biz_apply (
  apply_id       bigint       not null auto_increment    comment '申报ID',
  apply_no       varchar(32)  not null                   comment '申报单号',
  venue_id       bigint       not null                   comment '场地ID',
  user_id        bigint       not null                   comment '申报人用户ID',
  dept_id        bigint       default null               comment '申报人院系ID',
  applicant_name varchar(30)  default ''                 comment '申报人姓名',
  contact_phone  varchar(20)  default ''                 comment '联系电话',
  activity_name  varchar(100) not null                   comment '活动名称',
  activity_type  char(1)      default '0'                comment '活动类型（字典 biz_activity_type：0教学 1社团 2会议讲座 3文体赛事 4其他）',
  use_date       date         not null                   comment '使用日期',
  start_time     time         not null                   comment '开始时间',
  end_time       time         not null                   comment '结束时间',
  expect_num     int          default 0                  comment '预计参与人数',
  reason         varchar(500) default ''                 comment '申请事由',
  status         char(1)      default '0'                comment '状态（0待审批 1已通过 2已驳回 3已撤销）',
  approve_by     varchar(64)  default ''                 comment '审批人账号',
  approve_name   varchar(30)  default ''                 comment '审批人姓名',
  approve_time   datetime                                comment '审批时间',
  approve_remark varchar(500) default ''                 comment '审批意见',
  del_flag       char(1)      default '0'                comment '删除标志（0代表存在 2代表删除）',
  create_by      varchar(64)  default ''                 comment '创建者',
  create_time    datetime                                comment '创建时间',
  update_by      varchar(64)  default ''                 comment '更新者',
  update_time    datetime                                comment '更新时间',
  remark         varchar(500) default null               comment '备注',
  primary key (apply_id),
  unique key uk_apply_no (apply_no),
  key idx_venue_date (venue_id, use_date, status),
  key idx_user_id (user_id),
  key idx_dept_id (dept_id),
  key idx_status (status)
) engine=innodb auto_increment=100 default charset=utf8mb4 comment='场地申报单表';

-- 【状态机】单向流转，终态不可回退，不要写出「驳回 -> 待审批」的逆向更新：
--   0 待审批 --审批通过--> 1 已通过（终态）
--   0 待审批 --审批驳回--> 2 已驳回（终态，不可编辑）
--   0 待审批 --申请人撤回--> 3 已撤销（终态，仅本人可操作）
--   「重新申请」= 插入一条全新申报单（新 apply_no），旧单永久保留为已驳回，
--    两张单之间不建关联字段，靠申请人 + 活动名称 + 使用日期人工对应。
--   已通过的单如需取消，另走「取消申请」流程（可加 status=4 已取消），不要回退到待审批。

-- 时间冲突校验（新增申报、审批通过前必查；status 只算 0待审批 和 1已通过）：
-- select count(1) from biz_apply
--  where venue_id = #{venueId} and use_date = #{useDate} and del_flag = '0'
--    and status in ('0','1')
--    and start_time < #{endTime} and end_time > #{startTime};
-- 重叠判定用「左闭右开」比较，不要用 between，
-- 否则 08:00-10:00 与 10:00-12:00 这种首尾相接的时段会被误判冲突。


-- ----------------------------------------------------------------------------
-- 4、审批记录表（一条申报可多条记录，来源是「审批节点多」和「动作多」，
--    例如：提交 + 院系审批 + 场地管理员审批 + 通过 = 4 条。
--    注意：驳回后重新申请是一张新单，记录挂在新单的 apply_id 上，不追加到旧单。
--    本表只允许 insert，禁止 update / delete，否则审计链断裂。）
-- ----------------------------------------------------------------------------
drop table if exists biz_approval;
create table biz_approval (
  approval_id  bigint       not null auto_increment    comment '审批记录ID',
  apply_id     bigint       not null                   comment '申报ID',
  node_name    varchar(50)  default ''                 comment '审批节点（如 场地管理员审批 / 院系审批）',
  result       char(1)      default '0'                comment '处理结果（0通过 1驳回 2撤销 3提交）',
  opinion      varchar(500) default ''                 comment '审批意见',
  approve_by   varchar(64)  default ''                 comment '操作人账号',
  approve_name varchar(30)  default ''                 comment '操作人姓名',
  approve_time datetime                                comment '操作时间',
  primary key (approval_id),
  key idx_apply_id (apply_id)
) engine=innodb auto_increment=100 default charset=utf8mb4 comment='场地申报审批记录表';
