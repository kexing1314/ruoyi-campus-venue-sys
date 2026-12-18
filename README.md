# 基于若依框架的校园场地申报系统

代码只能写在子模块-ruoyi-manage里面

浏览器用谷歌风格截图

## 一、项目简介

基于 RuoYi-Vue 3.9.2 开发的校园场地申报系统：申请人浏览场地、按时段提交场地使用申报，管理员审批通过或驳回。围绕 4 张业务表实现「场地分类 → 场地信息 → 场地申报 → 审批记录」的完整流程。

- 后端：Spring Boot + MyBatis + MySQL 8.0 + Redis（若依 3.9.2 多模块）
- 前端：Vue 3 + Vite + Element Plus + ECharts（`ruoyi-ui`）
- 业务代码全部位于 `ruoyi-manage` 子模块：
  - Java：`ruoyi-manage/src/main/java/com/ruoyi/manage/{controller,domain,mapper,service}`
  - Mapper XML：`ruoyi-manage/src/main/resources/mapper/manage/`
  - SQL 脚本：`ruoyi-manage/src/main/resources/sql/`

## 二、数据库设计（4 张业务表）

| 表 | 说明 |
|---|---|
| `biz_category` | 场地分类（体育场馆、报告厅、多媒体教室、会议室、室外场地） |
| `biz_venue` | 场地信息（编号、名称、分类、楼栋位置、容纳人数、开放时间、负责人、状态） |
| `biz_apply` | 场地申报单（申报人、场地、使用日期与起止时间、活动信息、状态、审批结果） |
| `biz_approval` | 审批记录（一条申报多条：提交 / 通过 / 驳回 / 撤回，只增不改） |

关键规则：

- 申报状态机：`0 待审批` →（通过）`1 已通过` /（驳回）`2 已驳回` /（撤回）`3 已撤销`，后三者为终态、不可回退；被驳回后重新申请会生成新单号。
- 时段冲突判定（左闭右开）：`start_time < 结束时间 and end_time > 开始时间`，`status in ('0','1')` 才算占用，配合索引 `idx_venue_date(venue_id, use_date, status)`。
- 用户、院系、角色、通知公告复用若依自带 `sys_*` 表。

## 三、启动步骤

### 1. 环境

- JDK 17+、Maven 3.9+、Node.js 18+、MySQL 8.0、Redis

### 2. 初始化数据库（库名 `ry-vue`）

按顺序执行（Windows 下 mysql 客户端需加 `--default-character-set=utf8mb4`，否则中文乱码）：

```bash
mysql --default-character-set=utf8mb4 -u root -p ry-vue < sql/ry_20261117.sql                       # 若依基础表与初始数据
mysql --default-character-set=utf8mb4 -u root -p ry-vue < ruoyi-manage/src/main/resources/sql/venue.sql   # 4 张业务表 + 演示数据
mysql --default-character-set=utf8mb4 -u root -p ry-vue < ruoyi-manage/src/main/resources/sql/dict.sql    # 4 个业务字典
mysql --default-character-set=utf8mb4 -u root -p ry-vue < ruoyi-manage/src/main/resources/sql/menu.sql    # 场地管理菜单与按钮权限
mysql --default-character-set=utf8mb4 -u root -p ry-vue < ruoyi-manage/src/main/resources/sql/role.sql    # 申请人角色与测试账号
mysql --default-character-set=utf8mb4 -u root -p ry-vue < ruoyi-manage/src/main/resources/sql/notice.sql  # 场地使用须知公告
```

> `cleanup.sql` 只用于清理历史遗留表/菜单，全新库不需要执行。

数据源配置在 `ruoyi-admin/src/main/resources/application-druid.yml`（默认 `localhost:3306/ry-vue`，root/123456）；Redis 在 `application.yml`（默认 `localhost:6379`）。

### 3. 启动 Redis

```bash
D:\install\Redis-x64-3.2.100\redis-server.exe redis.windows.conf
```

### 4. 启动后端

IDEA 运行 `ruoyi-admin` 模块的 `com.ruoyi.RuoYiApplication`，或：

```bash
mvn -DskipTests package
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

后端端口 8080。

### 5. 启动前端

```bash
cd ruoyi-ui
npm install
npm run dev
```

浏览器访问 `http://localhost`（Vite 端口 80）。

## 四、账号

| 账号 | 密码 | 角色 | 可见菜单 |
|---|---|---|---|
| `admin` | `admin123` | 超级管理员（root） | 全部菜单；负责审批与基础数据维护 |
| `applicant` | `123456` | 申请人 | 场地管理 → 场地信息（只读）、我的申报 |

> 登录验证码已关闭（`sys.account.captchaEnabled=false`），可在「系统管理 → 参数设置」重新开启。

## 五、功能清单

### 申请人（applicant）

- **首页概览**：我的待审批 / 已通过 / 已驳回 / 已撤销统计卡、我的最近申报、状态占比环形图、场地使用须知
- **场地信息（只读）**：查看场地列表；「占用日历」按月查看某场地每天占用条数，点日期看当天占用明细
- **我的申报**：新增申报（选场地 + 日期后显示 30 分钟时段格子，可约/已占/已过期一目了然，点选起止格自动填时间）、查看详情与审批时间轴、撤回待审批申报、已驳回一键「重新申请」
- **冲突提示**：提交时若时段冲突，返回「建议改约 HH:mm-HH:mm / …」

### 管理员（admin）

- **场地分类 / 场地信息**：增删改查、导出
- **场地申报**：查看全部申报，对待审批的单进行「审批」（通过 / 驳回 + 审批意见，驳回必填），通过前二次校验时段冲突，审批留痕写入 `biz_approval`
- **审批记录**：查看全部审批流水
- **首页概览**：全局统计 + 场地使用率 Top5 柱状图
- 系统管理 / 系统监控 / 系统工具（若依自带）

## 六、演示流程（申请人视角）

1. 登录 `applicant / 123456`，首页看到「我的」统计与场地使用须知
2. 场地信息 → 点「占用日历」查看某场地某月占用情况
3. 我的申报 → 新增申报 → 选场地、日期 → 在时段格子中点选起止格 → 填活动信息 → 提交（自动生成单号、状态为待审批）
4. 同一场地同一时段再次提交 → 被拦截并给出建议空闲时段
5. 待审批的单可「撤回」；查看「详情」可见审批时间轴
6. 换 `admin` 登录 → 场地申报 → 审批（通过/驳回）；被驳回的单在申请人侧可「重新申请」，生成新单号

## 七、开发约定

- 后端代码只写在 `ruoyi-manage` 子模块；类头注释统一 `@author 王英强`，风格对齐若依代码生成器
- 手写前端对齐生成器写法：`<script setup name="Xxx">`、`proxy.useDict`、`reactive + toRefs`、`el-form` 查询 + `right-toolbar` + `pagination`、接口封装在 `@/api/manage/*.js`
- Git 提交：`<type>(<scope>): <短摘要>`（如 `feat(manage): 场地占用日历`）
